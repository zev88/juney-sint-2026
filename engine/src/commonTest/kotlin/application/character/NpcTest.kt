package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Inspectable
import com.github.zev88.juneygift.engine.application.sceneOf
import com.github.zev88.juneygift.engine.application.session.GameSession
import com.github.zev88.juneygift.engine.application.sessionIn
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import com.github.zev88.juneygift.engine.spi.NpcRoutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class NpcTest {
    private val baker = NpcBlueprint("Bo",CellCoordinate(2, 1), Facing.Up, "files/sprites/baker.png", "Fresh bread!", NpcRoutine.StandingStill)
    private val scene = sceneOf(npcs = listOf(baker))

    @Test
    fun nobodyWalksThroughAnNpc() {
        assertFalse(scene.isWalkable(CellPosition(2, 1)))
    }

    @Test
    fun anNpcStandsInItsPose() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        assertEquals(Facing.Up, session.view().npcs.single().facing)
    }

    @Test
    fun anNpcSaysItsNameBeforeWhatItSays() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)

        assertEquals("Bo: Fresh bread!", session.view().dialog?.page)
    }

    @Test
    fun anNpcTurnsTowardsWhoeverTalksToIt() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)

        assertEquals(Facing.Left, session.view().npcs.single().facing)
    }

    @Test
    fun anNpcGoesBackToItsPoseWhenTheDialogCloses() {
        val session = sessionIn(scene, Player(CellPosition(2, 2), Direction.Up))

        session.tap(Button.Action)
        session.tap(Button.Action)
        session.tap(Button.Action)

        assertNull(session.view().dialog)
        assertEquals(Facing.Up, session.view().npcs.single().facing)
    }

    @Test
    fun aDancingNpcSpinsToTheBeat() {
        val session = sessionIn(sceneOf(npcs = listOf(baker.copy(facing = Facing.Down, routine = NpcRoutine.Dancing))), Player(CellPosition(0, 0), Direction.Down))

        val moves = List(4) {
            session.advance(Dance.BEAT)
            session.view().npcs.single().facing
        }

        assertEquals(listOf(Facing.Left, Facing.Up, Facing.Right, Facing.Down), moves)
    }

    @Test
    fun aDancingNpcStopsToListen() {
        val session = sessionIn(sceneOf(npcs = listOf(baker.copy(routine = NpcRoutine.Dancing))), Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)
        session.advance(Dance.BEAT * 3)

        assertEquals(Facing.Left, session.view().npcs.single().facing)
    }

    @Test
    fun theViewTellsHowLongTheGameHasRun() {
        val session = sessionIn(scene, Player(CellPosition(0, 0), Direction.Down))

        session.advance(Dance.BEAT)
        session.advance(Dance.BEAT)

        assertEquals(Dance.BEAT * 2, session.view().clock)
    }

    @Test
    fun anNpcFarAwayIsUnreachable() {
        val walledIn = sceneOf(
            blockedCells = setOf(CellCoordinate(3, 0), CellCoordinate(3, 1), CellCoordinate(3, 2), CellCoordinate(4, 1)),
            npcs = listOf(baker.copy(cell = CellCoordinate(4, 0))),
        )

        val survey = walledIn.survey()
        val area = survey.explore(from = CellPosition(1, 1))

        assertEquals(listOf("Bo"), survey.inspectablesOutside(listOf(area)).map(Inspectable::name))
    }

    private fun GameSession.tap(button: Button) {
        press(button)
        release(button)
    }
}
