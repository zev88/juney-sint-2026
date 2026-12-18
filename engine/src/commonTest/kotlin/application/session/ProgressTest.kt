package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.application.*
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.spi.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class ProgressTest {
    private val memory = NotebookMemory()
    private val music = RecordingPlayer()
    private val stranger = NpcBlueprint("Stranger", CellCoordinate(3, 3), Facing.Down, "stranger.png", "Hi", NpcRoutine.StandingStill)
    private val hall = Scene.from(
        blueprintOf(
            exits = listOf(ExitBlueprint("door", setOf(CellCoordinate(4, 1)), "street", "start")),
            inspectables = listOf(InspectableBlueprint("pinball", setOf(CellCoordinate(0, 4)), "A pinball")),
            npcs = listOf(stranger),
            visits = listOf(VisitBlueprint(setOf(CellCoordinate(2, 4)), "Stranger", "Poem", "puzzle", "Bye", "door", "pinball", "Look under it")),
            music = "inside",
        ),
    )
    private val street = Scene.from(blueprintOf(music = "outside"))
    private val session = sessionIn(hall, Player(CellPosition(2, 1), Direction.Right), backstageWith(memory, music), "street" to street)

    @Test
    fun theSceneMusicStartsWhenThePlayingStarts() {
        assertNull(music.playing)

        wait(FRAME)

        assertEquals("inside", music.playing)
    }

    @Test
    fun everyStepIsRemembered() {
        stepRight()

        assertEquals(Progress("here", 3, 1, Facing.Right, emptySet()), memory.progress)
    }

    @Test
    fun goingThroughADoorChangesTheMusicAndIsRemembered() {
        stepRight()
        stepRight()
        wait(2.seconds)

        assertEquals("outside", music.playing)
        assertEquals("street", memory.progress?.scene)
    }

    @Test
    fun resumingTakesJuneyBackToWhereSheWas() {
        session.resume(Progress("street", 3, 2, Facing.Up, emptySet()))
        wait(FRAME)

        val player = session.view().player
        assertEquals(Triple(3f, 2f, Facing.Up), Triple(player.column, player.row, player.facing))
        assertEquals("outside", music.playing)
    }

    @Test
    fun resumingSkipsTheVisitsAlreadyFinished() {
        session.resume(Progress("here", 1, 1, Facing.Down, setOf("puzzle")))

        assertTrue(session.view().npcs.isEmpty())
        assertEquals(1, session.view().marks.size)
    }

    private fun stepRight() {
        session.press(Button.Right)
        wait(FULL_STEP - FRAME * 2)
        session.release(Button.Right)
        wait(FRAME * 4)
    }

    private fun wait(duration: Duration) {
        var elapsed = Duration.ZERO
        while (elapsed < duration) {
            session.advance(FRAME)
            elapsed += FRAME
        }
    }
}
