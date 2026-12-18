package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.MarkView
import com.github.zev88.juneygift.engine.application.FRAME
import com.github.zev88.juneygift.engine.application.FULL_STEP
import com.github.zev88.juneygift.engine.application.NotebookMemory
import com.github.zev88.juneygift.engine.application.RecordingPlayer
import com.github.zev88.juneygift.engine.application.backstageWith
import com.github.zev88.juneygift.engine.application.blueprintOf
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.sessionIn
import com.github.zev88.juneygift.engine.spi.*
import kotlin.test.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class VisitTest {
    private val stranger = NpcBlueprint("Stranger", CellCoordinate(5, 2), Facing.Down, "stranger.png", "A poem for you", NpcRoutine.StandingStill)
    private val scene = Scene.from(
        blueprintOf(
            widthInTiles = 7,
            heightInTiles = 5,
            npcs = listOf(stranger),
            inspectables = listOf(InspectableBlueprint("pinball", setOf(CellCoordinate(0, 0), CellCoordinate(1, 0)), "A pinball")),
            exits = listOf(ExitBlueprint("door", setOf(CellCoordinate(6, 4)), "here", "start")),
            visits = listOf(
                VisitBlueprint(
                    cells = setOf(CellCoordinate(2, 2)),
                    visitor = "Stranger",
                    letter = "Roses\nare red\n\nViolets\nare blue",
                    event = "puzzle",
                    farewell = "Look under the pinball",
                    leaveBy = "door",
                    reveals = "pinball",
                    hint = "Look under it!",
                ),
            ),
        ),
    )
    private val memory = NotebookMemory()
    private val music = RecordingPlayer()
    private val session = sessionIn(scene, Player(CellPosition(1, 2), Direction.Right), backstageWith(memory, music))
    private val heard = mutableListOf<String>()
    private var afterwards: () -> Unit = {}

    init {
        session.tell { event, then ->
            heard += event
            afterwards = then
        }
    }

    @Test
    fun theVisitorNoticesJuneyWhenSheArrives() {
        stepRight()

        assertTrue(session.view().npcs.single().isAlerted)
    }

    @Test
    fun theMusicStopsWhenTheVisitorNoticesJuney() {
        wait(FRAME)
        assertEquals("inside", music.playing)

        stepRight()

        assertNull(music.playing)
    }

    @Test
    fun theMusicComesBackOnceTheVisitorIsGone() {
        hearTheFarewell()
        assertNull(music.playing)

        wait(3.seconds)

        assertEquals("inside", music.playing)
    }

    @Test
    fun theVisitorWalksUpToJuneyAndSaysThePoem() {
        stepRight()
        wait(2.seconds)

        val visitor = session.view().npcs.single()
        assertEquals(3f to 2f, visitor.column to visitor.row)
        assertEquals(Facing.Left, visitor.facing)
        assertEquals(Facing.Right, session.view().player.facing)
        assertNotNull(session.view().dialog)
    }

    @Test
    fun afterThePoemTheStoryGoesOn() {
        listenToThePoem()

        assertEquals(listOf("puzzle"), heard)
        assertNull(session.view().dialog)
    }

    @Test
    fun afterTalkingTheVisitorHandsOverTheLetter() {
        stepRight()
        wait(3.seconds)
        tap(Button.Action)
        wait(1.seconds)

        assertNull(session.view().dialog)
        assertEquals(listOf("Roses", "are red", "", "Violets", "are blue"), session.view().letter?.lines)
        assertTrue(heard.isEmpty())
    }

    @Test
    fun whenTheStoryIsDoneTheVisitorTellsWhereTheGiftIs() {
        listenToThePoem()

        afterwards()
        wait(2.seconds)

        assertEquals("Stranger: Look\nunder the pinball", session.view().dialog?.page)
        assertEquals(3f, session.view().npcs.single().column)
    }

    @Test
    fun afterSayingGoodbyeTheVisitorLeavesByTheDoor() {
        hearTheFarewell()
        wait(3.seconds)

        assertTrue(session.view().npcs.isEmpty())
    }

    @Test
    fun nothingIsMarkedWhileTheVisitorIsStillThere() {
        hearTheFarewell()

        assertTrue(session.view().marks.isEmpty())
    }

    @Test
    fun onceTheVisitorIsGoneAnArrowMarksTheGift() {
        hearTheFarewell()
        wait(3.seconds)

        assertEquals(listOf(MarkView(column = 1f, row = 0f)), session.view().marks)
    }

    @Test
    fun theVisitIsRememberedAsFinishedOnceTheVisitorIsGone() {
        hearTheFarewell()
        assertEquals(emptySet(), memory.progress?.finished.orEmpty())

        wait(3.seconds)

        assertEquals(setOf("puzzle"), memory.progress?.finished)
    }

    @Test
    fun onceTheVisitorIsGoneTheGiftTellsWhereItIs() {
        hearTheFarewell()
        wait(3.seconds)
        step(Button.Up)
        step(Button.Up)
        wait(1.seconds)
        tap(Button.Left)
        wait(FRAME * 2)
        assertEquals(Triple(2f, 0f, Facing.Left), session.view().player.let { Triple(it.column, it.row, it.facing) })
        tap(Button.Action)
        wait(2.seconds)
        assertEquals("A pinball", session.view().dialog?.page)

        tap(Button.Action)
        wait(2.seconds)

        assertEquals("Look under it!", session.view().dialog?.page)
    }

    @Test
    fun juneyCannotWalkAwayDuringTheVisit() {
        stepRight()
        session.press(Button.Left)
        wait(1.seconds)

        assertEquals(2f, session.view().player.column)
    }

    @Test
    fun juneyIsFreeAgainWhileTheVisitorLeaves() {
        hearTheFarewell()
        session.press(Button.Down)
        wait(1.seconds)

        assertEquals(Facing.Down, session.view().player.facing)
    }

    private fun listenToThePoem() {
        stepRight()
        wait(2.seconds)
        repeat(4) {
            tap(Button.Action)
            wait(1.seconds)
        }
    }

    private fun hearTheFarewell() {
        listenToThePoem()
        afterwards()
        wait(2.seconds)
        tap(Button.Action)
    }

    private fun stepRight() {
        step(Button.Right)
    }

    private fun step(direction: Button) {
        session.press(direction)
        wait(FULL_STEP - FRAME * 2)
        session.release(direction)
        wait(FRAME * 4)
    }

    private fun tap(button: Button) {
        session.press(button)
        session.release(button)
    }

    private fun wait(duration: Duration) {
        var elapsed = Duration.ZERO
        while (elapsed < duration) {
            session.advance(FRAME)
            elapsed += FRAME
        }
    }
}
