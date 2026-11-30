package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.Button
import com.github.zev88.juneygift.game.spi.InspectableBlueprint
import com.github.zev88.juneygift.game.spi.TileCoordinate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds

class GameSessionTest {
    private val sign = InspectableBlueprint(setOf(TileCoordinate(2, 1)), "Hello")
    private val scene = sceneOf(inspectables = listOf(sign))

    @Test
    fun actionOpensTheDialogOfTheFacedObject() {
        val session = GameSession(scene, Player(TilePosition(1, 1), Direction.Right))

        session.tap(Button.Action)

        assertEquals("Hello", session.view().dialog?.page)
    }

    @Test
    fun actionDoesNothingWhenFacingNothing() {
        val session = GameSession(scene, Player(TilePosition(1, 1), Direction.Left))

        session.tap(Button.Action)

        assertNull(session.view().dialog)
    }

    @Test
    fun theDialogClosesAfterItsLastPage() {
        val session = GameSession(scene, Player(TilePosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.tap(Button.Action)
        session.tap(Button.Action)

        assertNull(session.view().dialog)
    }

    @Test
    fun thePlayerCannotMoveWhileADialogIsOpen() {
        val session = GameSession(scene, Player(TilePosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.press(Button.Down)
        session.advance(500.milliseconds)

        assertEquals(1f, session.view().player.row)
    }

    @Test
    fun aQuickTapStillMovesThePlayerOneTile() {
        val session = GameSession(sceneOf(), Player(TilePosition(1, 1), Direction.Down))

        session.tap(Button.Down)
        session.advance(FRAME)
        session.advance(FULL_STEP)

        assertEquals(2f, session.view().player.row)
    }

    private fun GameSession.tap(button: Button) {
        press(button)
        release(button)
    }
}
