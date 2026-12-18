package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.left
import arrow.core.right
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TiledSceneSourceTest {

    @Test
    fun readsTilesCollisionsSpawnPointsAndInspectables() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to EMBEDDED_TILESET_MAP)

        assertEquals(
            SceneBlueprint(
                widthInTiles = 3,
                heightInTiles = 2,
                tileSize = 16,
                cellSize = 16,
                tilesets = listOf(TilesetBlueprint("files/tilesets/tiles.png", columns = 8, animations = emptyMap())),
                layers = listOf(listOf(TileReference(0, 0), TileReference(0, 1), null, null, null, TileReference(0, 2))),
                blockedCells = setOf(CellCoordinate(2, 0)),
                spawnPoints = mapOf("start" to SpawnPointBlueprint(CellCoordinate(1, 0), facing = null)),
                inspectables = listOf(InspectableBlueprint("sign", setOf(CellCoordinate(0, 1), CellCoordinate(1, 1)), "Hello")),
                exits = emptyList(),
                npcs = emptyList(),
                events = emptyList(),
                visits = emptyList(),
                music = "outside",
            ).right(),
            source.load("test"),
        )
    }

    @Test
    fun eachTileKnowsWhichTilesetItComesFrom() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to TWO_TILESETS_MAP)

        val tiles = source.load("test").map { it.tilesets.map(TilesetBlueprint::imagePath) to it.layers }

        assertEquals(
            (listOf("files/scenes/placeholder.png", "files/scenes/world.png") to
                listOf(listOf(TileReference(0, 0), TileReference(1, 0), TileReference(1, 4)))).right(),
            tiles,
        )
    }

    @Test
    fun groupsSmallTilesIntoMovementCells() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to SMALL_TILES_MAP)

        val cells = source.load("test").map { Triple(it.blockedCells, it.spawnPoints, it.inspectables) }

        assertEquals(
            Triple(
                setOf(CellCoordinate(1, 0)),
                mapOf("start" to SpawnPointBlueprint(CellCoordinate(1, 0), facing = null)),
                listOf(InspectableBlueprint("sign", setOf(CellCoordinate(0, 0)), "Hi")),
            ).right(),
            cells,
        )
    }

    @Test
    fun reportsACellSizeThatIsNotAMultipleOfTheTiles() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to MISALIGNED_CELL_SIZE_MAP)

        assertEquals(SceneProblem.MisalignedCellSize("test", cellSize = 24, tileSize = 16).left(), source.load("test"))
    }

    @Test
    fun reportsAnExternalTileset() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to EXTERNAL_TILESET_MAP)

        assertEquals(SceneProblem.ExternalTileset("test").left(), source.load("test"))
    }

    @Test
    fun readsNpcsWithTheirSpriteNextToTheMap() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to NPC_MAP)

        assertEquals(
            listOf(NpcBlueprint("baker", CellCoordinate(1, 0), Facing.Left, "files/sprites/baker.png", "Fresh bread!", NpcRoutine.StandingStill)).right(),
            source.load("test").map { it.npcs },
        )
    }

    @Test
    fun anNpcFacesDownUnlessToldOtherwise() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to NPC_MAP.replace(""", { "name": "facing", "type": "string", "value": "left" }""", ""))

        assertEquals(listOf(Facing.Down).right(), source.load("test").map { map -> map.npcs.map { it.facing } })
    }

    @Test
    fun readsTileAnimations() = runTest {
        val animated = EMBEDDED_TILESET_MAP.replace(
            """"columns": 8 }""",
            """"columns": 8, "tiles": [{ "id": 3, "animation": [{ "tileid": 3, "duration": 150 }, { "tileid": 4, "duration": 200 }] }] }""",
        )
        val source = sourceWith("files/scenes/test.tmj" to animated)

        assertEquals(
            mapOf(3 to listOf(AnimationFrameBlueprint(3, 150), AnimationFrameBlueprint(4, 200))).right(),
            source.load("test").map { it.tilesets.single().animations },
        )
    }

    @Test
    fun readsWhetherAnNpcIsDancing() = runTest {
        val dancingMap = NPC_MAP.replace(""", { "name": "facing", "type": "string", "value": "left" }""", """, { "name": "dancing", "type": "bool", "value": true }""")
        val source = sourceWith("files/scenes/test.tmj" to dancingMap)

        assertEquals(listOf(NpcRoutine.Dancing).right(), source.load("test").map { map -> map.npcs.map { it.routine } })
    }

    @Test
    fun reportsAnNpcWithoutSprite() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to NPC_MAP.replace("""{ "name": "sprite", "type": "string", "value": "../sprites/baker.png" }, """, ""))

        assertEquals(SceneProblem.MissingProperty("test", objectName = "baker", property = "sprite").left(), source.load("test"))
    }

    @Test
    fun reportsAnInspectableWithoutText() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to SIGN_WITHOUT_TEXT_MAP)

        assertEquals(SceneProblem.MissingProperty("test", objectName = "sign", property = "text").left(), source.load("test"))
    }

    @Test
    fun readsExitsAndTheFacingOfSpawnPoints() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to DOORWAY_MAP)

        val doorway = source.load("test").map { it.spawnPoints to it.exits }

        assertEquals(
            (
                mapOf("entrance" to SpawnPointBlueprint(CellCoordinate(1, 0), Facing.Right)) to
                    listOf(ExitBlueprint("to street", setOf(CellCoordinate(0, 0)), sceneName = "street", spawnPoint = "door"))
                ).right(),
            doorway,
        )
    }

    @Test
    fun reportsAnExitWithoutTargetSpawnPoint() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to DOORWAY_MAP.replace(""""name": "spawn"""", """"name": "target""""))

        assertEquals(SceneProblem.MissingProperty("test", objectName = "to street", property = "spawn").left(), source.load("test"))
    }

    @Test
    fun reportsAnUnknownFacing() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to DOORWAY_MAP.replace(""""value": "right"""", """"value": "sideways""""))

        assertEquals(SceneProblem.UnknownFacing("test", objectName = "entrance", facing = "sideways").left(), source.load("test"))
    }

    @Test
    fun ignoresImageLayersUsedAsTracingReferences() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to TRACING_REFERENCE_MAP)

        assertEquals(listOf(listOf(TileReference(0, 0))).right(), source.load("test").map { it.layers })
    }

    @Test
    fun reportsAMissingMapFile() = runTest {
        val source = sourceWith()

        assertIs<SceneProblem.Unreadable>(source.load("nowhere").leftOrNull())
    }

    @Test
    fun readsTheMusicOfTheMap() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to EMBEDDED_TILESET_MAP)

        assertEquals("outside".right(), source.load("test").map { it.music })
    }

    @Test
    fun reportsAMapWithoutMusic() = runTest {
        val source = sourceWith("files/scenes/test.tmj" to SILENT_MAP)

        assertEquals(SceneProblem.MissingProperty("test", "the map", "music").left(), source.load("test"))
    }

    private fun sourceWith(vararg files: Pair<String, String>): TiledSceneSource {
        val contents = files.toMap()
        return TiledSceneSource(readFile = { path -> contents.getValue(path).encodeToByteArray() })
    }

    private companion object {
        const val EMBEDDED_TILESET_MAP = """
            {
              "width": 3, "height": 2, "tilewidth": 16, "tileheight": 16,
              "properties": [{ "name": "music", "type": "string", "value": "outside" }],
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

        const val TWO_TILESETS_MAP = """
            {
              "width": 3, "height": 1, "tilewidth": 8, "tileheight": 8,
              "properties": [{ "name": "music", "type": "string", "value": "inside" }],
              "tilesets": [
                { "firstgid": 1, "image": "placeholder.png", "columns": 16 },
                { "firstgid": 193, "image": "world.png", "columns": 16 }
              ],
              "layers": [{ "name": "ground", "type": "tilelayer", "data": [1, 193, 197] }]
            }
        """

        const val SMALL_TILES_MAP = """
            {
              "width": 4, "height": 2, "tilewidth": 8, "tileheight": 8,
              "properties": [{ "name": "cellSize", "type": "int", "value": 16 }, { "name": "music", "type": "string", "value": "inside" }],
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 16 }],
              "layers": [
                { "name": "collision", "type": "tilelayer", "data": [0, 0, 0, 1, 0, 0, 0, 0] },
                { "name": "objects", "type": "objectgroup", "objects": [
                  { "name": "start", "type": "spawn", "x": 24, "y": 8, "point": true },
                  { "name": "sign", "type": "inspect", "x": 0, "y": 8, "width": 16, "height": 8,
                    "properties": [{ "name": "text", "type": "string", "value": "Hi" }] }
                ] }
              ]
            }
        """

        const val MISALIGNED_CELL_SIZE_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "properties": [{ "name": "cellSize", "type": "int", "value": 24 }],
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": []
            }
        """

        const val EXTERNAL_TILESET_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "tilesets": [{ "firstgid": 1, "source": "tiles.tsj" }],
              "layers": []
            }
        """

        const val DOORWAY_MAP = """
            {
              "width": 2, "height": 1, "tilewidth": 16, "tileheight": 16,
              "properties": [{ "name": "music", "type": "string", "value": "inside" }],
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": [
                { "name": "objects", "type": "objectgroup", "objects": [
                  { "name": "entrance", "type": "spawn", "x": 24, "y": 8, "point": true,
                    "properties": [{ "name": "facing", "type": "string", "value": "right" }] },
                  { "name": "to street", "type": "exit", "x": 0, "y": 0, "width": 16, "height": 16,
                    "properties": [
                      { "name": "scene", "type": "string", "value": "street" },
                      { "name": "spawn", "type": "string", "value": "door" }
                    ] }
                ] }
              ]
            }
        """

        const val TRACING_REFERENCE_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "properties": [{ "name": "music", "type": "string", "value": "inside" }],
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": [
                { "name": "ground", "type": "tilelayer", "data": [1] },
                { "name": "sketch", "type": "imagelayer", "image": "sketch.png", "opacity": 0.5, "offsetx": 0, "offsety": 0 }
              ]
            }
        """

        const val NPC_MAP = """
            {
              "width": 2, "height": 2, "tilewidth": 16, "tileheight": 16,
              "properties": [{ "name": "music", "type": "string", "value": "inside" }],
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": [
                { "name": "objects", "type": "objectgroup", "objects": [
                  { "name": "baker", "type": "npc", "x": 16, "y": 0, "properties": [
                    { "name": "sprite", "type": "string", "value": "../sprites/baker.png" }, { "name": "text", "type": "string", "value": "Fresh bread!" }, { "name": "facing", "type": "string", "value": "left" }
                  ] }
                ] }
              ]
            }
        """

        const val SIGN_WITHOUT_TEXT_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": [
                { "name": "objects", "type": "objectgroup", "objects": [
                  { "name": "sign", "type": "inspect", "x": 0, "y": 0, "width": 16, "height": 16 }
                ] }
              ]
            }
        """

        const val SILENT_MAP = """
            {
              "width": 1, "height": 1, "tilewidth": 16, "tileheight": 16,
              "tilesets": [{ "firstgid": 1, "image": "tiles.png", "columns": 8 }],
              "layers": []
            }
        """
    }
}
