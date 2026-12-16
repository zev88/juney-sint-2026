package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class NpcTest {
    private val baker = NpcBlueprint("baker", CellCoordinate(2, 1), Facing.Up, "files/sprites/baker.png", "Fresh bread!")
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
    fun talkingToAnNpcShowsWhatItSays() {
        val session = sessionIn(scene, Player(CellPosition(1, 1), Direction.Right))

        session.tap(Button.Action)

        assertEquals("Fresh bread!", session.view().dialog?.page)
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
    fun anNpcFarAwayIsUnreachable() {
        val walledIn = sceneOf(
            blockedCells = setOf(CellCoordinate(3, 0), CellCoordinate(3, 1), CellCoordinate(3, 2), CellCoordinate(4, 1)),
            npcs = listOf(baker.copy(cell = CellCoordinate(4, 0))),
        )

        val area = walledIn.explore(from = CellPosition(1, 1))

        assertEquals(listOf("baker"), walledIn.inspectablesOutside(listOf(area)).map(Inspectable::name))
    }

    private fun GameSession.tap(button: Button) {
        press(button)
        release(button)
    }
}
