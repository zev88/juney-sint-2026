package com.github.zev88.juneygift.game.adapter.tiled

import com.github.zev88.juneygift.game.spi.InspectableBlueprint
import com.github.zev88.juneygift.game.spi.SceneBlueprint
import com.github.zev88.juneygift.game.spi.TileCoordinate
import com.github.zev88.juneygift.game.spi.TilesetBlueprint
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TiledSceneSourceTest {

    @Test
    fun readsTilesCollisionsSpawnPointsAndInspectables() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to EMBEDDED_TILESET_MAP)

        val blueprint = source.load("test")

        assertEquals(
            SceneBlueprint(
                widthInTiles = 3,
                heightInTiles = 2,
                tileSize = 16,
                tileset = TilesetBlueprint("files/tilesets/tiles.png", columns = 8),
                layers = listOf(listOf(0, 1, null, null, null, 2)),
                blockedTiles = setOf(TileCoordinate(2, 0)),
                spawnPoints = mapOf("start" to TileCoordinate(1, 0)),
                inspectables = listOf(InspectableBlueprint(setOf(TileCoordinate(0, 1), TileCoordinate(1, 1)), "Hello")),
            ),
            blueprint,
        )
    }

    @Test
    fun explainsHowToFixAnExternalTileset() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to EXTERNAL_TILESET_MAP)

        val failure = assertFailsWith<IllegalStateException> { source.load("test") }

        assertContains(failure.message.orEmpty(), "Embed the tileset")
    }

    private fun sourceWith(vararg files: Pair<String, String>): TiledSceneSource {
        val contents = files.toMap()
        return TiledSceneSource(readFile = { path -> contents.getValue(path).encodeToByteArray() })
    }

    private companion object {
        const val EMBEDDED_TILESET_MAP = """
            {
              "width": 3, "height": 2, "tilewidth": 16, "tileheight": 16,
              "tilesets": [{ "firstgid": 1, "image": "../tilesets/tiles.png", "columns": 8 }],
              "layers": [
                { "name": "ground", "type": "tilelayer", "data": [1, 2, 0, 0, 0, 2147483651] },
                { "name": "collision", "type": "tilelayer", "data": [0, 0, 16, 0, 0, 0] },
                { "name": "objects", "type": "objectgroup", "objects": [
                  { "name": "start", "type": "spawn", "x": 24, "y": 8, "point": true },
                  { "name": "sign", "class": "inspect", "x": 0, "y": 16, "width": 32, "height": 16,
                    "properties": [{ "name": "text", "type": "string", "value": "Hello" }] }
                ] }
              ]
            }
        """

        const val EXTERNAL_TILESET_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "tilesets": [{ "firstgid": 1, "source": "tiles.tsj" }],
              "layers": []
            }
        """
    }
}
