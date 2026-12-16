package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.ensureNotNull
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.SpawnPointBlueprint
import com.github.zev88.juneygift.engine.spi.TileReference
import com.github.zev88.juneygift.engine.spi.TilesetBlueprint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

@Serializable
class TiledMap(
    private val width: Int,
    private val height: Int,
    @SerialName("tilewidth") private val tileSize: Int,
    private val tilesets: List<TiledTileset>,
    private val layers: List<TiledLayer>,
    private val properties: List<TiledProperty> = emptyList(),
) {
    fun toBlueprint(sceneName: String, mapDirectory: ResourcePath): Either<SceneProblem, SceneBlueprint> = either {
        val cellSize = cellSize()
        ensure(cellSize % tileSize == 0) { SceneProblem.MisalignedCellSize(sceneName, cellSize, tileSize) }
        val tilesPerCell = cellSize / tileSize
        val globalIds = GlobalTileIds(tilesets)
        val objects = layers.flatMap { it.objects }
        SceneBlueprint(
            widthInTiles = width,
            heightInTiles = height,
            tileSize = tileSize,
            cellSize = cellSize,
            tilesets = tilesets.map { it.toBlueprint(sceneName, mapDirectory).bind() },
            layers = layers.filter { it.isVisualTileLayer() }.map { it.tileReferences(globalIds) },
            blockedCells = layers.filter { it.isCollisionLayer() }.flatMap { it.occupiedCells(width, tilesPerCell) }.toSet(),
            spawnPoints = objects.filter { it.isSpawnPoint() }.associate { it.name to it.toSpawnPoint(sceneName, cellSize).bind() },
            inspectables = objects.filter { it.isInspectable() }.map { it.toInspectable(sceneName, cellSize).bind() },
            exits = objects.filter { it.isExit() }.map { it.toExit(sceneName, cellSize).bind() },
            npcs = objects.filter { it.isNpc() }.map { it.toNpc(sceneName, cellSize, mapDirectory).bind() },
        )
    }

    private fun cellSize(): Int =
        properties.firstOrNull { it.name == CELL_SIZE_PROPERTY }?.text()?.toIntOrNull() ?: tileSize

    internal companion object {
        const val CELL_SIZE_PROPERTY = "cellSize"
    }
}

@Serializable
class TiledTileset(
    @SerialName("firstgid") private val firstGlobalId: Int,
    private val image: String? = null,
    private val columns: Int = 0,
) {
    fun toBlueprint(sceneName: String, mapDirectory: ResourcePath): Either<SceneProblem, TilesetBlueprint> = either {
        val imagePath = ensureNotNull(image) { SceneProblem.ExternalTileset(sceneName) }
        TilesetBlueprint(mapDirectory.resolve(imagePath).value, columns)
    }

    fun startsAtOrBefore(globalId: Int) = firstGlobalId <= globalId

    fun localIndexOf(globalId: Int) = globalId - firstGlobalId
}

class GlobalTileIds(private val tilesets: List<TiledTileset>) {
    fun referenceOf(rawGlobalId: Long): TileReference? {
        val globalId = (rawGlobalId and FLIP_FLAGS_MASK).toInt()
        if (globalId == EMPTY_TILE) return null
        val tileset = tilesets.indexOfLast { it.startsAtOrBefore(globalId) }
        if (tileset < 0) return null
        return TileReference(tileset, tilesets[tileset].localIndexOf(globalId))
    }

    private companion object {
        const val FLIP_FLAGS_MASK = 0x1FFFFFFFL
        const val EMPTY_TILE = 0
    }
}

@Serializable
class TiledLayer(
    private val name: String,
    private val type: String,
    private val visible: Boolean = true,
    private val data: List<Long> = emptyList(),
    val objects: List<TiledObject> = emptyList(),
) {
    fun isCollisionLayer() = type == TILE_LAYER && name.equals(COLLISION_LAYER_NAME, ignoreCase = true)

    fun isVisualTileLayer() = type == TILE_LAYER && visible && !isCollisionLayer()

    fun tileReferences(globalIds: GlobalTileIds) = data.map(globalIds::referenceOf)

    fun occupiedCells(widthInTiles: Int, tilesPerCell: Int) = data.withIndex()
        .filter { it.value != 0L }
        .map { CellCoordinate(it.index % widthInTiles / tilesPerCell, it.index / widthInTiles / tilesPerCell) }

    internal companion object {
        const val TILE_LAYER = "tilelayer"
        const val COLLISION_LAYER_NAME = "collision"
    }
}

@Serializable
class TiledObject(
    val name: String = "",
    private val type: String = "",
    @SerialName("class") private val className: String = "",
    private val x: Double,
    private val y: Double,
    private val width: Double = 0.0,
    private val height: Double = 0.0,
    private val properties: List<TiledProperty> = emptyList(),
) {
    private val kind get() = type.ifEmpty { className }

    fun isSpawnPoint() = kind == SPAWN_KIND

    fun isInspectable() = kind == INSPECT_KIND

    fun isExit() = kind == EXIT_KIND

    fun isNpc() = kind == NPC_KIND

    fun toSpawnPoint(sceneName: String, cellSize: Int): Either<SceneProblem, SpawnPointBlueprint> = either {
        SpawnPointBlueprint(originCell(cellSize), facing(sceneName).bind())
    }

    fun toNpc(sceneName: String, cellSize: Int, mapDirectory: ResourcePath): Either<SceneProblem, NpcBlueprint> = either {
        NpcBlueprint(
            name = name,
            cell = originCell(cellSize),
            facing = facing(sceneName).bind() ?: Facing.Down,
            spritePath = mapDirectory.resolve(requiredProperty(sceneName, SPRITE_PROPERTY).bind()).value,
            text = requiredProperty(sceneName, TEXT_PROPERTY).bind(),
        )
    }

    private fun facing(sceneName: String): Either<SceneProblem, Facing?> = either {
        property(FACING_PROPERTY)?.let { facing ->
            ensureNotNull(Facing.entries.firstOrNull { it.name.equals(facing, ignoreCase = true) }) {
                SceneProblem.UnknownFacing(sceneName, name, facing)
            }
        }
    }

    fun toInspectable(sceneName: String, cellSize: Int): Either<SceneProblem, InspectableBlueprint> = either {
        InspectableBlueprint(name, coveredCells(cellSize), requiredProperty(sceneName, TEXT_PROPERTY).bind())
    }

    fun toExit(sceneName: String, cellSize: Int): Either<SceneProblem, ExitBlueprint> = either {
        ExitBlueprint(
            name = name,
            cells = coveredCells(cellSize),
            sceneName = requiredProperty(sceneName, SCENE_PROPERTY).bind(),
            spawnPoint = requiredProperty(sceneName, SPAWN_PROPERTY).bind(),
        )
    }

    private fun originCell(cellSize: Int) = CellCoordinate(floor(x / cellSize).toInt(), floor(y / cellSize).toInt())

    private fun requiredProperty(sceneName: String, propertyName: String): Either<SceneProblem, String> = either {
        ensureNotNull(property(propertyName)) { SceneProblem.MissingProperty(sceneName, name, propertyName) }
    }

    private fun coveredCells(cellSize: Int): Set<CellCoordinate> {
        val first = originCell(cellSize)
        val lastColumn = max(first.column, ceil((x + width) / cellSize).toInt() - 1)
        val lastRow = max(first.row, ceil((y + height) / cellSize).toInt() - 1)
        return (first.column..lastColumn).flatMap { column ->
            (first.row..lastRow).map { row -> CellCoordinate(column, row) }
        }.toSet()
    }

    private fun property(propertyName: String): String? = properties.firstOrNull { it.name == propertyName }?.text()

    internal companion object {
        const val SPAWN_KIND = "spawn"
        const val INSPECT_KIND = "inspect"
        const val EXIT_KIND = "exit"
        const val NPC_KIND = "npc"
        const val SPRITE_PROPERTY = "sprite"
        const val TEXT_PROPERTY = "text"
        const val FACING_PROPERTY = "facing"
        const val SCENE_PROPERTY = "scene"
        const val SPAWN_PROPERTY = "spawn"
    }
}

@Serializable
class TiledProperty(val name: String, private val value: JsonPrimitive) {
    fun text() = value.content
}
