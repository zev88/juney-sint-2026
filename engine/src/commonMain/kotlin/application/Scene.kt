package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.SceneView
import com.github.zev88.juneygift.engine.api.TileLayerView
import com.github.zev88.juneygift.engine.api.TileView
import com.github.zev88.juneygift.engine.api.TilesetView
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.TileReference

class Scene private constructor(
    val cellSize: Int,
    private val body: Body,
    private val widthInCells: Int,
    private val heightInCells: Int,
    walls: Set<CellPosition>,
    private val spawnPoints: Map<String, SpawnPoint>,
    objects: List<Inspectable>,
    private val npcs: List<Npc>,
    private val exits: List<Exit>,
    private val view: SceneView,
) {
    private val blockedCells = walls + npcs.flatMap { it.inspectable.cells }
    private val inspectables = npcs.map(Npc::inspectable) + objects

    fun isWalkable(position: CellPosition) =
        body.cellsAt(position).all(::isInside) && body.feetAt(position).none { it in blockedCells }

    fun spawnPoint(name: String): SpawnPoint? = spawnPoints[name]

    fun inspectableAt(position: CellPosition): Inspectable? =
        inspectables.firstOrNull { inspectable -> body.feetAt(position).any(inspectable::covers) }

    fun npcAt(position: CellPosition): Npc? =
        npcs.firstOrNull { npc -> body.feetAt(position).any(npc.inspectable::covers) }

    fun npcViews() = npcs.map(Npc::view)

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

    private fun exitCovering(position: CellPosition) = exits.firstOrNull { exit -> body.feetAt(position).any(exit::covers) }

    private fun isInside(cell: CellPosition) = cell.column in 0..<widthInCells && cell.row in 0..<heightInCells

    companion object {
        fun from(blueprint: SceneBlueprint): Scene {
            val body = Body(blueprint.cellSize)
            return Scene(
                cellSize = blueprint.cellSize,
                body = body,
                widthInCells = blueprint.widthInTiles * blueprint.tileSize / blueprint.cellSize,
                heightInCells = blueprint.heightInTiles * blueprint.tileSize / blueprint.cellSize,
                walls = blueprint.blockedCells.map { it.toPosition() }.toSet(),
                spawnPoints = blueprint.spawnPoints.mapValues { (_, spawnPoint) ->
                    SpawnPoint(spawnPoint.cell.toPosition(), spawnPoint.facing?.let(Direction::facing))
                },
                objects = blueprint.inspectables.map { inspectable ->
                    Inspectable(inspectable.name, inspectable.cells.toPositions(), inspectable.text)
                },
                npcs = blueprint.npcs.map { it.toNpc(body) },
                exits = blueprint.exits.map { exit ->
                    Exit(exit.name, exit.cells.toPositions(), Destination(exit.sceneName, exit.spawnPoint))
                },
                view = SceneView(
                    widthInTiles = blueprint.widthInTiles,
                    heightInTiles = blueprint.heightInTiles,
                    tileSize = blueprint.tileSize,
                    cellSize = blueprint.cellSize,
                    characterSize = Body.CHARACTER_SIZE,
                    tilesets = blueprint.tilesets.map { TilesetView(it.imagePath, it.columns) },
                    layers = blueprint.layers.map { layer -> TileLayerView(blueprint.widthInTiles, layer.map { it?.toView() }) },
                    npcSprites = blueprint.npcs.map(NpcBlueprint::spritePath).distinct(),
                ),
            )
        }

        private fun NpcBlueprint.toNpc(body: Body): Npc {
            val position = cell.toPosition()
            return Npc(Inspectable(name, body.feetAt(position), text), position, Direction.facing(facing), spritePath)
        }

        private fun CellCoordinate.toPosition() = CellPosition(column, row)

        private fun Set<CellCoordinate>.toPositions() = map { it.toPosition() }.toSet()

        private fun TileReference.toView() = TileView(tileset, tile)
    }
}
