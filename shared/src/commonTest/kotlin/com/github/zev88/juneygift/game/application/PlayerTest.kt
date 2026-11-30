package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.Facing
import com.github.zev88.juneygift.game.api.PlayerView
import com.github.zev88.juneygift.game.spi.TileCoordinate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class PlayerTest {
    private val openScene = sceneOf()

    @Test
    fun tappingTheFacedDirectionTakesOneStep() {
        val player = Player(TilePosition(1, 1), Direction.Right)

        player.advance(FRAME, Direction.Right, openScene)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(PlayerView(2f, 1f, Facing.Right, 0), player.view())
    }

    @Test
    fun tappingAnotherDirectionOnlyTurns() {
        val player = Player(TilePosition(1, 1), Direction.Right)

        player.advance(FRAME, Direction.Up, openScene)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(PlayerView(1f, 1f, Facing.Up, 0), player.view())
    }

    @Test
    fun holdingAnotherDirectionTurnsAndThenWalks() {
        val player = Player(TilePosition(1, 1), Direction.Right)

        player.hold(Direction.Up, openScene, 400.milliseconds)

        assertTrue(player.view().row < 1f)
    }

    @Test
    fun keepsWalkingWhileTheDirectionIsHeld() {
        val player = Player(TilePosition(0, 1), Direction.Right)

        player.hold(Direction.Right, openScene, 800.milliseconds)
        player.advance(FULL_STEP, null, openScene)

        assertEquals(4f, player.view().column)
    }

    @Test
    fun staysInPlaceWhenTheNextTileIsBlocked() {
        val scene = sceneOf(blockedTiles = setOf(TileCoordinate(2, 1)))
        val player = Player(TilePosition(1, 1), Direction.Right)

        player.hold(Direction.Right, scene, 500.milliseconds)

        assertEquals(1f, player.view().column)
    }

    @Test
    fun cannotWalkOutOfTheScene() {
        val player = Player(TilePosition(0, 0), Direction.Left)

        player.hold(Direction.Left, openScene, 500.milliseconds)

        assertEquals(PlayerView(0f, 0f, Facing.Left, 0), player.view())
    }

    @Test
    fun consecutiveStepsUseAlternatingStrides() {
        val player = Player(TilePosition(0, 1), Direction.Right)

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
