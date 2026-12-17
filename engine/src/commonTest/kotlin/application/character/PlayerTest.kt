package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.application.*
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class PlayerTest {
    private val openScene = sceneOf()

    @Test
    fun tappingTheFacedDirectionTakesOneStep() {
        val player = Player(CellPosition(1, 1), Direction.Right)

        player.advance(FRAME, Direction.Right, openScene)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(PlayerView(2f, 1f, Facing.Right, 0), player.view())
    }

    @Test
    fun tappingAnotherDirectionOnlyTurns() {
        val player = Player(CellPosition(1, 1), Direction.Right)

        player.advance(FRAME, Direction.Up, openScene)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(PlayerView(1f, 1f, Facing.Up, 0), player.view())
    }

    @Test
    fun holdingAnotherDirectionTurnsAndThenWalks() {
        val player = Player(CellPosition(1, 1), Direction.Right)

        player.hold(Direction.Up, openScene, 400.milliseconds)

        assertTrue(player.view().row < 1f)
    }

    @Test
    fun keepsWalkingWhileTheDirectionIsHeld() {
        val player = Player(CellPosition(0, 1), Direction.Right)

        player.hold(Direction.Right, openScene, 800.milliseconds)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(4f, player.view().column)
    }

    @Test
    fun staysInPlaceWhenTheNextTileIsBlocked() {
        val scene = sceneOf(blockedCells = setOf(CellCoordinate(2, 1)))
        val player = Player(CellPosition(1, 1), Direction.Right)

        player.hold(Direction.Right, scene, 500.milliseconds)

        assertEquals(1f, player.view().column)
    }

    @Test
    fun cannotWalkOutOfTheScene() {
        val player = Player(CellPosition(0, 0), Direction.Left)

        player.hold(Direction.Left, openScene, 500.milliseconds)

        assertEquals(PlayerView(0f, 0f, Facing.Left, 0), player.view())
    }

    @Test
    fun onAFineGridStepsAreShorterButTheSpeedIsTheSame() {
        val fineGrid = Scene.from(blueprintOf(widthInTiles = 10, heightInTiles = 10).copy(tileSize = 8, cellSize = 8))
        val player = Player(CellPosition(0, 1), Direction.Right)

        player.advance(FRAME, Direction.Right, fineGrid)
        player.advance(FULL_STEP / 2, null, fineGrid)

        assertEquals(1f, player.view().column)
    }

    @Test
    fun consecutiveStepsUseAlternatingStrides() {
        val player = Player(CellPosition(0, 1), Direction.Right)

        player.advance(FRAME, Direction.Right, openScene)
        player.advance(50.milliseconds, Direction.Right, openScene)
        val firstStride = player.view().walkFrame
        player.advance(FULL_STEP, Direction.Right, openScene)
        player.advance(50.milliseconds, Direction.Right, openScene)
        val secondStride = player.view().walkFrame

        assertNotEquals(0, firstStride)
        assertNotEquals(0, secondStride)
        assertNotEquals(firstStride, secondStride)
    }
}
