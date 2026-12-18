package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.application.blueprintOf
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import com.github.zev88.juneygift.engine.spi.NpcRoutine
import com.github.zev88.juneygift.engine.spi.VisitBlueprint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VisitRehearsalTest {
    private val stranger = NpcBlueprint("Stranger", CellCoordinate(1, 0), Facing.Down, "stranger.png", "Hi", NpcRoutine.StandingStill)
    private val door = ExitBlueprint("door", setOf(CellCoordinate(1, 5)), "here", "start")
    private val pinball = InspectableBlueprint("pinball", setOf(CellCoordinate(0, 0)), "A pinball")
    private val visit = VisitBlueprint(setOf(CellCoordinate(1, 3)), "Stranger", "A poem", "puzzle", "Bye", "door", "pinball", "Look under it")

    @Test
    fun aVisitorWhoCanWalkAroundThePlayerPlaysOut() {
        val room = sceneWith(blockedCells = emptySet())

        assertTrue(room.stuckVisits().isEmpty())
    }

    @Test
    fun aVisitorWhoWouldHaveToWalkThroughThePlayerIsStuck() {
        val corridor = sceneWith(blockedCells = (0..5).flatMap { row -> listOf(CellCoordinate(0, row), CellCoordinate(2, row)) }.toSet())

        assertEquals(listOf("Stranger"), corridor.stuckVisits().map(Visit::visitor))
    }

    @Test
    fun aVisitLeavingByAMissingExitIsStuck() {
        val room = Scene.from(
            blueprintOf(
                widthInTiles = 3,
                heightInTiles = 6,
                inspectables = listOf(pinball),
                npcs = listOf(stranger),
                visits = listOf(visit.copy(leaveBy = "window")),
            ),
        )

        assertEquals(listOf("Stranger"), room.stuckVisits().map(Visit::visitor))
    }

    @Test
    fun aVisitRevealingAMissingObjectIsStuck() {
        val room = Scene.from(
            blueprintOf(widthInTiles = 3, heightInTiles = 6, npcs = listOf(stranger), exits = listOf(door), visits = listOf(visit)),
        )

        assertEquals(listOf("Stranger"), room.stuckVisits().map(Visit::visitor))
    }

    private fun sceneWith(blockedCells: Set<CellCoordinate>) = Scene.from(
        blueprintOf(
            widthInTiles = 3,
            heightInTiles = 6,
            blockedCells = blockedCells,
            inspectables = listOf(pinball),
            npcs = listOf(stranger),
            exits = listOf(door),
            visits = listOf(visit),
        ),
    )
}
