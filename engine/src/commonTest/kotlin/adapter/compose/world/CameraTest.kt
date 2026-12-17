package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.api.SceneView
import com.github.zev88.juneygift.engine.api.TilesetView
import kotlin.test.Test
import kotlin.test.assertEquals

class CameraTest {

    @Test
    fun theScaleShowsAtLeastAGameBoyScreen() {
        assertEquals(4, Camera.scaleFor(IntSize(800, 600), characterSize = 16))
    }

    @Test
    fun theScaleIsNeverBelowOne() {
        assertEquals(1, Camera.scaleFor(IntSize(100, 100), characterSize = 16))
    }

    @Test
    fun centersASceneSmallerThanTheViewport() {
        val camera = Camera(IntSize(640, 480), sceneOf(2, 2), scale = 4, focus = playerAt(0f, 0f))

        assertEquals(IntOffset(256, 176), camera.tileOnScreen(0, 0))
    }

    @Test
    fun stopsAtTheTopLeftCornerOfTheScene() {
        val camera = Camera(IntSize(640, 576), sceneOf(24, 18), scale = 4, focus = playerAt(0f, 0f))

        assertEquals(IntOffset(0, 0), camera.tileOnScreen(0, 0))
    }

    @Test
    fun stopsAtTheBottomRightCornerOfTheScene() {
        val camera = Camera(IntSize(640, 576), sceneOf(24, 18), scale = 4, focus = playerAt(23f, 17f))

        assertEquals(IntOffset(576, 512), camera.tileOnScreen(23, 17))
    }

    @Test
    fun followsThePlayerInTheMiddleOfTheScene() {
        val camera = Camera(IntSize(640, 576), sceneOf(24, 18), scale = 4, focus = playerAt(12f, 9f))

        assertEquals(IntOffset(288, 256), camera.cellOnScreen(12f, 9f))
    }

    @Test
    fun placesSmallTilesAndMovementCellsOnTheirOwnGrids() {
        val scene = SceneView(48, 36, tileSize = 8, cellSize = 16, characterSize = 16, tilesets = listOf(TilesetView("tiles.png", 16, animations = emptyMap())), layers = emptyList(), npcSprites = emptyList())
        val camera = Camera(IntSize(640, 576), scene, scale = 4, focus = playerAt(0f, 0f))

        assertEquals(IntOffset(32, 0), camera.tileOnScreen(1, 0))
        assertEquals(IntOffset(64, 0), camera.cellOnScreen(1f, 0f))
    }

    @Test
    fun centersTheWholeCharacterOnAFineGrid() {
        val scene = SceneView(48, 36, tileSize = 8, cellSize = 8, characterSize = 16, tilesets = listOf(TilesetView("tiles.png", 16, animations = emptyMap())), layers = emptyList(), npcSprites = emptyList())
        val camera = Camera(IntSize(640, 576), scene, scale = 4, focus = playerAt(24f, 18f))

        assertEquals(IntOffset(288, 256), camera.cellOnScreen(24f, 18f))
    }

    private fun sceneOf(widthInTiles: Int, heightInTiles: Int) =
        SceneView(widthInTiles, heightInTiles, tileSize = 16, cellSize = 16, characterSize = 16, tilesets = listOf(TilesetView("tiles.png", 8, animations = emptyMap())), layers = emptyList(), npcSprites = emptyList())

    private fun playerAt(column: Float, row: Float) = PlayerView(column, row, Facing.Down, walkFrame = 0)
}
