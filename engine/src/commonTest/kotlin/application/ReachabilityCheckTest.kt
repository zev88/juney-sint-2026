package com.github.zev88.juneygift.engine.application

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.WorldProblem
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.SpawnPointBlueprint
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ReachabilityCheckTest {
    private val start = "start" to SpawnPointBlueprint(CellCoordinate(1, 1))
    private val warp = ExitBlueprint("warp", setOf(CellCoordinate(4, 4)), "street", "start")
    private val sign = InspectableBlueprint("sign", setOf(CellCoordinate(4, 0)), "Hello")

    @Test
    fun aWorldWhereEverythingCanBeReachedHasNoProblems() = runTest {
        val street = blueprintOf(exits = listOf(warp), inspectables = listOf(sign))

        assertEquals(emptyList<WorldProblem>().right(), problemsIn("street" to street))
    }

    @Test
    fun reportsAnExitBehindAWall() = runTest {
        val street = blueprintOf(blockedCells = column(3), exits = listOf(warp))

        assertEquals(listOf(WorldProblem.UnreachableExit("street", "warp")).right(), problemsIn("street" to street))
    }

    @Test
    fun reportsAnInspectableNobodyCanStandInFrontOf() = runTest {
        val walledIn = setOf(CellCoordinate(3, 0), CellCoordinate(4, 1))
        val street = blueprintOf(blockedCells = walledIn, inspectables = listOf(sign))

        assertEquals(listOf(WorldProblem.UnreachableInspectable("street", "sign")).right(), problemsIn("street" to street))
    }

    @Test
    fun reportsASpawnPointInsideAWall() = runTest {
        val street = blueprintOf(
            blockedCells = setOf(CellCoordinate(2, 2)),
            spawnPoints = mapOf(start, "door" to SpawnPointBlueprint(CellCoordinate(2, 2))),
        )

        assertEquals(listOf(WorldProblem.SpawnPointInsideAWall("street", "door")).right(), problemsIn("street" to street))
    }

    @Test
    fun reportsASpawnPointOnAnExit() = runTest {
        val street = blueprintOf(spawnPoints = mapOf(start, "door" to SpawnPointBlueprint(CellCoordinate(4, 4))), exits = listOf(warp))

        assertEquals(listOf(WorldProblem.SpawnPointOnAnExit("street", "door")).right(), problemsIn("street" to street))
    }

    @Test
    fun reportsAnEntranceThatLeavesThePlayerStuck() = runTest {
        val toRoom = ExitBlueprint("to room", setOf(CellCoordinate(4, 4)), "room", "entrance")
        val street = blueprintOf(exits = listOf(toRoom))
        val room = blueprintOf(spawnPoints = mapOf("entrance" to SpawnPointBlueprint(CellCoordinate(1, 1))))

        assertEquals(listOf(WorldProblem.NoWayBack("room", "entrance")).right(), problemsIn("street" to street, "room" to room))
    }

    @Test
    fun followsExitsIntoOtherScenesAndBack() = runTest {
        val toRoom = ExitBlueprint("to room", setOf(CellCoordinate(4, 4)), "room", "entrance")
        val toStreet = ExitBlueprint("to street", setOf(CellCoordinate(0, 0)), "street", "start")
        val street = blueprintOf(exits = listOf(toRoom))
        val room = blueprintOf(
            spawnPoints = mapOf("entrance" to SpawnPointBlueprint(CellCoordinate(1, 1))),
            inspectables = listOf(sign),
            exits = listOf(toStreet),
        )

        assertEquals(emptyList<WorldProblem>().right(), problemsIn("street" to street, "room" to room))
    }

    @Test
    fun reportsAMissingStart() = runTest {
        val check = ReachabilityCheck(sourceOf("street" to blueprintOf().right()), "street", "nowhere")

        assertEquals(SceneProblem.MissingSpawnPoint("street", "nowhere").left(), check.findProblems())
    }

    private suspend fun problemsIn(vararg scenes: Pair<String, SceneBlueprint>): Either<SceneProblem, List<WorldProblem>> {
        val source = sourceOf(*scenes.map { (name, blueprint) -> name to blueprint.right() }.toTypedArray())
        return ReachabilityCheck(source, firstScene = "street", spawnPoint = "start").findProblems()
    }

    private fun column(index: Int) = (0..<5).map { CellCoordinate(index, it) }.toSet()
}
