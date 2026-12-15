package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.SceneView
import com.github.zev88.juneygift.engine.api.TileLayerView
import com.github.zev88.juneygift.engine.api.TileView
import com.github.zev88.juneygift.engine.api.TilesetView
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.TileReference
import kotlin.math.max

class Scene private constructor(
    val cellSize: Int,
    private val widthInCells: Int,
    private val heightInCells: Int,
    private val blockedCells: Set<CellPosition>,
    private val spawnPoints: Map<String, SpawnPoint>,
    private val inspectables: List<Inspectable>,
    private val exits: List<Exit>,
    private val view: SceneView,
) {
    private val bodyInCells = max(1, CHARACTER_SIZE / cellSize)
    private val feetInRows = max(1, bodyInCells / 2)

    fun isWalkable(position: CellPosition) =
        cellsAt(position, rows = 0..<bodyInCells).all(::isInside) && feetAt(position).none { it in blockedCells }

    fun spawnPoint(name: String): SpawnPoint? = spawnPoints[name]

    fun inspectableAt(position: CellPosition): Inspectable? =
        inspectables.firstOrNull { inspectable -> feetAt(position).any(inspectable::covers) }

    fun exitAt(position: CellPosition): Destination? = exitCovering(position)?.destination

    fun destinations(): List<Destination> = exits.map(Exit::destination)

    fun view() = view

    fun explore(from: CellPosition): Area {
        val reached = mutableSetOf(from)
        val exitsReached = mutableSetOf<Exit>()
        val pending = ArrayDeque(listOf(from))
        while (pending.isNotEmpty()) {
            val position = pending.removeFirst()
            Direction.entries.map(position::next).filter(::isWalkable).forEach { next ->
                val exit = exitCovering(next)
                when {
                    exit != null -> exitsReached += exit
                    reached.add(next) -> pending.addLast(next)
                }
            }
        }
        val inspected = reached.flatMap { position -> Direction.entries.mapNotNull { inspectableAt(position.next(it)) } }
        return Area(reached, exitsReached, inspected.toSet())
    }

    fun spawnPointsInsideWalls(): List<String> = spawnPoints.filterValues { !isWalkable(it.position) }.keys.toList()

    fun spawnPointsOnExits(): List<String> = spawnPoints.filterValues { exitAt(it.position) != null }.keys.toList()

    fun exitsOutside(areas: Collection<Area>): List<Exit> = exits.filter { exit -> areas.none { exit in it.exits } }

    fun inspectablesOutside(areas: Collection<Area>): List<Inspectable> =
        inspectables.filter { inspectable -> areas.none { inspectable in it.inspectables } }

    private fun exitCovering(position: CellPosition) = exits.firstOrNull { exit -> feetAt(position).any(exit::covers) }

    private fun isInside(cell: CellPosition) = cell.column in 0..<widthInCells && cell.row in 0..<heightInCells

    private fun feetAt(position: CellPosition) = cellsAt(position, rows = bodyInCells - feetInRows..<bodyInCells)

    private fun cellsAt(position: CellPosition, rows: IntRange) = (0..<bodyInCells).flatMap { column ->
        rows.map { row -> CellPosition(position.column + column, position.row + row) }
    }

    companion object {
        const val CHARACTER_SIZE = 16

        fun from(blueprint: SceneBlueprint) = Scene(
            cellSize = blueprint.cellSize,
            widthInCells = blueprint.widthInTiles * blueprint.tileSize / blueprint.cellSize,
            heightInCells = blueprint.heightInTiles * blueprint.tileSize / blueprint.cellSize,
            blockedCells = blueprint.blockedCells.map { it.toPosition() }.toSet(),
            spawnPoints = blueprint.spawnPoints.mapValues { (_, spawnPoint) ->
                SpawnPoint(spawnPoint.cell.toPosition(), spawnPoint.facing?.let(Direction::facing))
            },
            inspectables = blueprint.inspectables.map { inspectable ->
                Inspectable(inspectable.name, inspectable.cells.toPositions(), inspectable.text)
            },
            exits = blueprint.exits.map { exit ->
                Exit(exit.name, exit.cells.toPositions(), Destination(exit.sceneName, exit.spawnPoint))
            },
            view = SceneView(
                widthInTiles = blueprint.widthInTiles,
                heightInTiles = blueprint.heightInTiles,
                tileSize = blueprint.tileSize,
                cellSize = blueprint.cellSize,
                characterSize = CHARACTER_SIZE,
                tilesets = blueprint.tilesets.map { TilesetView(it.imagePath, it.columns) },
                layers = blueprint.layers.map { layer -> TileLayerView(blueprint.widthInTiles, layer.map { it?.toView() }) },
            ),
        )

        private fun CellCoordinate.toPosition() = CellPosition(column, row)

        private fun Set<CellCoordinate>.toPositions() = map { it.toPosition() }.toSet()

        private fun TileReference.toView() = TileView(tileset, tile)
    }
}
