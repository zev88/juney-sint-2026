package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.ensureNotNull
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.*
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
        val map = MapContext(sceneName, cellSize, mapDirectory, width, cellSize / tileSize, GlobalTileIds(tilesets))
        val found = SceneContents()
        layers.forEach { it.placeIn(map, found).bind() }
        SceneBlueprint(
            widthInTiles = width,
            heightInTiles = height,
            tileSize = tileSize,
            cellSize = cellSize,
            tilesets = tilesets.map { it.toBlueprint(sceneName, mapDirectory).bind() },
            layers = found.paintedLayers,
            blockedCells = found.blockedCells,
            spawnPoints = found.spawnPoints,
            inspectables = found.inspectables,
            exits = found.exits,
            npcs = found.npcs,
            events = found.events,
            visits = found.visits,
            music = ensureNotNull(property(MUSIC_PROPERTY)) { SceneProblem.MissingProperty(sceneName, MAP_OBJECT, MUSIC_PROPERTY) },
        )
    }

    private fun cellSize(): Int =
        property(CELL_SIZE_PROPERTY)?.toIntOrNull() ?: tileSize

    private fun property(name: String): String? = properties.firstOrNull { it.name == name }?.text()

    internal companion object {
        const val CELL_SIZE_PROPERTY = "cellSize"
        const val MUSIC_PROPERTY = "music"
        const val MAP_OBJECT = "the map"
    }
}

@Serializable
class TiledTileset(
    @SerialName("firstgid") private val firstGlobalId: Int,
    private val image: String? = null,
    private val columns: Int = 0,
    private val tiles: List<TiledTile> = emptyList(),
) {
    fun toBlueprint(sceneName: String, mapDirectory: ResourcePath): Either<SceneProblem, TilesetBlueprint> = either {
        val imagePath = ensureNotNull(image) { SceneProblem.ExternalTileset(sceneName) }
        val animations = tiles.filter(TiledTile::isAnimated).associate { it.id to it.animationFrames() }
        TilesetBlueprint(mapDirectory.resolve(imagePath).value, columns, animations)
    }

    fun startsAtOrBefore(globalId: Int) = firstGlobalId <= globalId

    fun localIndexOf(globalId: Int) = globalId - firstGlobalId
}

@Serializable
class TiledTile(val id: Int, private val animation: List<TiledAnimationFrame> = emptyList()) {
    fun isAnimated() = animation.isNotEmpty()

    fun animationFrames() = animation.map(TiledAnimationFrame::toBlueprint)
}

@Serializable
class TiledAnimationFrame(@SerialName("tileid") private val tileId: Int, private val duration: Int) {
    fun toBlueprint() = AnimationFrameBlueprint(tileId, duration)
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
    fun placeIn(map: MapContext, found: SceneContents) = TiledLayerKind.of(type, name, visible).place(this, map, found)

    fun tileReferences(globalIds: GlobalTileIds) = data.map(globalIds::referenceOf)

    fun occupiedCells(widthInTiles: Int, tilesPerCell: Int) = data.withIndex()
        .filter { it.value != 0L }
        .map { CellCoordinate(it.index % widthInTiles / tilesPerCell, it.index / widthInTiles / tilesPerCell) }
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

    fun placeIn(map: MapContext, found: SceneContents) = TiledObjectKind.named(kind).place(this, map, found)

    fun toSpawnPoint(map: MapContext): Either<SceneProblem, SpawnPointBlueprint> = either {
        SpawnPointBlueprint(originCell(map.cellSize), facing(map.sceneName).bind())
    }

    fun toNpc(map: MapContext): Either<SceneProblem, NpcBlueprint> = either {
        NpcBlueprint(
            name = name,
            cell = originCell(map.cellSize),
            facing = facing(map.sceneName).bind() ?: Facing.Down,
            spritePath = map.mapDirectory.resolve(requiredProperty(map.sceneName, SPRITE_PROPERTY).bind()).value,
            text = requiredProperty(map.sceneName, TEXT_PROPERTY).bind(),
            routine = routine(),
        )
    }

    private fun routine() = ROUTINES.getValue(property(DANCING_PROPERTY).toBoolean())

    private fun facing(sceneName: String): Either<SceneProblem, Facing?> = either {
        property(FACING_PROPERTY)?.let { facing ->
            ensureNotNull(Facing.entries.firstOrNull { it.name.equals(facing, ignoreCase = true) }) {
                SceneProblem.UnknownFacing(sceneName, name, facing)
            }
        }
    }

    fun toInspectable(map: MapContext): Either<SceneProblem, InspectableBlueprint> = either {
        InspectableBlueprint(name, coveredCells(map.cellSize), requiredProperty(map.sceneName, TEXT_PROPERTY).bind())
    }

    fun toExit(map: MapContext): Either<SceneProblem, ExitBlueprint> = either {
        ExitBlueprint(
            name = name,
            cells = coveredCells(map.cellSize),
            sceneName = requiredProperty(map.sceneName, SCENE_PROPERTY).bind(),
            spawnPoint = requiredProperty(map.sceneName, SPAWN_PROPERTY).bind(),
        )
    }

    fun toEvent(map: MapContext): Either<SceneProblem, EventBlueprint> = either {
        EventBlueprint(coveredCells(map.cellSize), requiredProperty(map.sceneName, EVENT_PROPERTY).bind())
    }

    fun toVisit(map: MapContext): Either<SceneProblem, VisitBlueprint> = either {
        VisitBlueprint(
            cells = coveredCells(map.cellSize),
            visitor = requiredProperty(map.sceneName, VISITOR_PROPERTY).bind(),
            letter = requiredProperty(map.sceneName, LETTER_PROPERTY).bind(),
            event = requiredProperty(map.sceneName, EVENT_PROPERTY).bind(),
            farewell = requiredProperty(map.sceneName, FAREWELL_PROPERTY).bind(),
            leaveBy = requiredProperty(map.sceneName, LEAVE_BY_PROPERTY).bind(),
            reveals = requiredProperty(map.sceneName, REVEALS_PROPERTY).bind(),
            hint = requiredProperty(map.sceneName, HINT_PROPERTY).bind(),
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
        const val SPRITE_PROPERTY = "sprite"
        const val TEXT_PROPERTY = "text"
        const val FACING_PROPERTY = "facing"
        const val DANCING_PROPERTY = "dancing"
        const val SCENE_PROPERTY = "scene"
        const val SPAWN_PROPERTY = "spawn"
        const val EVENT_PROPERTY = "event"
        const val VISITOR_PROPERTY = "visitor"
        const val LETTER_PROPERTY = "letter"
        const val LEAVE_BY_PROPERTY = "leaveBy"
        const val FAREWELL_PROPERTY = "farewell"
        const val REVEALS_PROPERTY = "reveals"
        const val HINT_PROPERTY = "hint"
        val ROUTINES = mapOf(true to NpcRoutine.Dancing, false to NpcRoutine.StandingStill)
    }
}

@Serializable
class TiledProperty(val name: String, private val value: JsonPrimitive) {
    fun text() = value.content
}
