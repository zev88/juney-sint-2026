package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.application.*
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import com.github.zev88.juneygift.engine.spi.SpawnPointBlueprint
import kotlin.test.*
import kotlin.time.Duration.Companion.milliseconds

class GameSessionTest {
    private val sign = InspectableBlueprint("sign", setOf(CellCoordinate(2, 1)), "Hello")
    private val scene = sceneOf(inspectables = listOf(sign))

    private val street = Scene.from(
        blueprintOf(exits = listOf(ExitBlueprint("to corridor", setOf(CellCoordinate(2, 1)), "corridor", "entrance"))),
    )
    private val corridor = Scene.from(
        blueprintOf(spawnPoints = mapOf("entrance" to SpawnPointBlueprint(CellCoordinate(3, 4), Facing.Up))),
    )

    @Test
    fun actionOpensTheDialogOfTheFacedObject() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)

        assertEquals("Hello", session.view().dialog?.page)
    }

    @Test
    fun actionDoesNothingWhenFacingNothing() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Left))

        session.tap(Button.Action)

        assertNull(session.view().dialog)
    }

    @Test
    fun backMovesTheDialogOnLikeAction() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.tap(Button.Back)
        session.tap(Button.Back)

        assertNull(session.view().dialog)
    }

    @Test
    fun backDoesNotInspect() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Back)

        assertNull(session.view().dialog)
    }

    @Test
    fun theDialogClosesAfterItsLastPage() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.tap(Button.Action)
        session.tap(Button.Action)

        assertNull(session.view().dialog)
    }

    @Test
    fun thePlayerCannotMoveWhileADialogIsOpen() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.press(Button.Down)
        session.advance(500.milliseconds)

        assertEquals(1f, session.view().player.row)
    }

    @Test
    fun aQuickTapStillMovesThePlayerOneTile() {
        val session = sessionIn(sceneOf(), Player(CellPosition(1, 1), Direction.Down))

        session.tap(Button.Down)
        session.advance(FRAME)
        session.advance(FULL_STEP)

        assertEquals(2f, session.view().player.row)
    }

    @Test
    fun steppingOnAnExitFadesToBlack() {
        val session = sessionIn(street, Player(CellPosition(1, 1), Direction.Right), "corridor" to corridor)

        session.walkOneCell(Button.Right)
        session.advance(100.milliseconds)

        assertTrue(session.view().darkness > 0f)
        assertSame(street.view(), session.view().scene)
    }

    @Test
    fun afterTheFadeThePlayerStandsAtTheEntranceOfTheNextScene() {
        val session = sessionIn(street, Player(CellPosition(1, 1), Direction.Right), "corridor" to corridor)

        session.walkOneCell(Button.Right)
        session.advance(500.milliseconds)

        val view = session.view()
        assertSame(corridor.view(), view.scene)
        assertEquals(Triple(3f, 4f, Facing.Up), Triple(view.player.column, view.player.row, view.player.facing))
        assertEquals(0f, view.darkness)
    }

    private fun GameSession.walkOneCell(direction: Button) {
        press(direction)
        advance(FRAME)
        release(direction)
        advance(FULL_STEP)
    }

    private fun GameSession.tap(button: Button) {
        press(button)
        release(button)
    }
}
