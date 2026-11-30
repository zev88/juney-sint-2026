package com.github.zev88.juneygift.game.adapter.tiled

import com.github.zev88.juneygift.game.spi.InspectableBlueprint
import com.github.zev88.juneygift.game.spi.SceneBlueprint
import com.github.zev88.juneygift.game.spi.TileCoordinate
import com.github.zev88.juneygift.game.spi.TilesetBlueprint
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
) {
    fun toBlueprint(mapDirectory: ResourcePath): SceneBlueprint {
        val tileset = tilesets.singleOrNull() ?: error("A scene must use exactly one tileset")
        val objects = layers.flatMap { it.objects }
        return SceneBlueprint(
            widthInTiles = width,
            heightInTiles = height,
            tileSize = tileSize,
            tileset = tileset.toBlueprint(mapDirectory),
            layers = layers.filter { it.isVisualTileLayer() }.map { it.tileIndexes(tileset) },
            blockedTiles = layers.filter { it.isCollisionLayer() }.flatMap { it.occupiedCoordinates(width) }.toSet(),
            spawnPoints = objects.filter { it.isSpawnPoint() }.associate { it.name to it.origin(tileSize) },
            inspectables = objects.filter { it.isInspectable() }.map { it.toInspectable(tileSize) },
        )
    }
}

@Serializable
class TiledTileset(
    @SerialName("firstgid") private val firstGlobalId: Int,
    private val image: String? = null,
    private val columns: Int = 0,
) {
    fun toBlueprint(mapDirectory: ResourcePath): TilesetBlueprint {
        val imagePath = image ?: error("Embed the tileset in the map (Tiled: Map > Embed Tilesets)")
        return TilesetBlueprint(mapDirectory.resolve(imagePath).value, columns)
    }

    fun tileIndexOf(globalId: Long): Int? {
        val id = (globalId and FLIP_FLAGS_MASK).toInt()
        return if (id == EMPTY_TILE) null else id - firstGlobalId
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

    fun tileIndexes(tileset: TiledTileset) = data.map(tileset::tileIndexOf)

    fun occupiedCoordinates(widthInTiles: Int) = data.withIndex()
        .filter { it.value != 0L }
        .map { TileCoordinate(it.index % widthInTiles, it.index / widthInTiles) }

    private companion object {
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

    fun origin(tileSize: Int) = TileCoordinate(floor(x / tileSize).toInt(), floor(y / tileSize).toInt())

    fun toInspectable(tileSize: Int) = InspectableBlueprint(coveredCoordinates(tileSize), property(TEXT_PROPERTY))

    private fun coveredCoordinates(tileSize: Int): Set<TileCoordinate> {
        val first = origin(tileSize)
        val lastColumn = max(first.column, ceil((x + width) / tileSize).toInt() - 1)
        val lastRow = max(first.row, ceil((y + height) / tileSize).toInt() - 1)
        return (first.column..lastColumn).flatMap { column ->
            (first.row..lastRow).map { row -> TileCoordinate(column, row) }
        }.toSet()
    }

    private fun property(propertyName: String): String =
        properties.firstOrNull { it.name == propertyName }?.text()
            ?: error("Object '$name' needs a '$propertyName' property")

    private companion object {
        const val SPAWN_KIND = "spawn"
        const val INSPECT_KIND = "inspect"
        const val TEXT_PROPERTY = "text"
    }
}

@Serializable
class TiledProperty(val name: String, private val value: JsonPrimitive) {
    fun text() = value.content
}
