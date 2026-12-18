package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.session.GameSession
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.EventBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ConsoleSessionTest {
    private val texts = TitleTexts("Juney's", "Sinterklaas", "2026", "Start", "Start over", "Continue", Switch("Music: on", "Music: off"), "Instructions", "Language: English", "A gift game.")
    private val title = TitleMenu(mapOf(Language.English to texts), Settings(Language.English, music = true)) {}
    private val sign = InspectableBlueprint("sign", setOf(CellCoordinate(2, 1)), "Hello\n\nGoodbye")
    private val game = sessionIn(sceneOf(inspectables = listOf(sign)), Player(CellPosition(1, 1), Direction.Right))
    private val console = ConsoleSession(title, game, PuzzleBox(Random.Default) { "Solve it." }, NoBookmark)

    @Test
    fun itOpensOnTheTitle() {
        assertIs<TitleShown>(console.view())
    }

    @Test
    fun startingShowsTheGame() {
        tap(Button.Action)

        assertIs<GameShown>(console.view())
    }

    @Test
    fun startPausesTheGameOnTheMenu() {
        tap(Button.Action)

        tap(Button.Start)

        val shown = assertIs<TitleShown>(console.view())
        assertEquals("Continue", shown.title.options.first())
    }

    @Test
    fun continueGoesBackToTheSameGame() {
        tap(Button.Action)
        tap(Button.Action)
        tap(Button.Start)

        tap(Button.Action)

        val shown = assertIs<GameShown>(console.view())
        assertEquals("Hello", shown.game.dialog?.page?.trim())
    }

    @Test
    fun cancelOpensTheMenuWhenNothingIsSaid() {
        tap(Button.Action)

        tap(Button.Cancel)

        assertIs<TitleShown>(console.view())
    }

    @Test
    fun cancelClosesTheDialogInsteadOfPausing() {
        tap(Button.Action)
        tap(Button.Action)

        tap(Button.Cancel)

        val shown = assertIs<GameShown>(console.view())
        assertNull(shown.game.dialog)
    }

    @Test
    fun steppingOnThePuzzleEventOpensThePuzzle() {
        val scene = Scene.from(blueprintOf(events = listOf(EventBlueprint(setOf(CellCoordinate(2, 1)), ConsoleSession.PUZZLE_EVENT))))
        val walker = ConsoleSession(title, sessionIn(scene, Player(CellPosition(1, 1), Direction.Right)), PuzzleBox(Random(1)) { "Solve it." }, NoBookmark)
        walker.press(Button.Action)
        walker.release(Button.Action)

        walker.press(Button.Right)
        repeat(3) { walker.advance(FULL_STEP) }

        assertIs<PuzzleShown>(walker.view())
        assertEquals("Solve it.", (walker.view() as PuzzleShown).puzzle.dialog?.page)
    }

    @Test
    fun anEventHappensOnlyOnce() {
        val scene = Scene.from(blueprintOf(events = listOf(EventBlueprint(setOf(CellCoordinate(2, 1)), "bell"))))
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))
        val heard = mutableListOf<String>()
        session.tell { event, _ -> heard += event }

        walk(session, Button.Right)
        walk(session, Button.Left)
        walk(session, Button.Right)

        assertEquals(listOf("bell"), heard)
    }

    private fun walk(session: GameSession, direction: Button) {
        session.press(direction)
        repeat(3) { session.advance(FULL_STEP) }
        session.release(direction)
        repeat(2) { session.advance(FULL_STEP) }
    }

    private fun tap(button: Button) {
        console.press(button)
        console.release(button)
    }
}
