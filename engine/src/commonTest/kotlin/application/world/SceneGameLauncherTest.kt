package com.github.zev88.juneygift.engine.application.world

import arrow.core.left
import arrow.core.right
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.application.blueprintOf
import com.github.zev88.juneygift.engine.application.backstageWith
import com.github.zev88.juneygift.engine.application.sourceOf
import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.SpawnPointBlueprint
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SceneGameLauncherTest {
    private val street = blueprintOf(spawnPoints = mapOf("start" to SpawnPointBlueprint(CellCoordinate(2, 3), facing = null)))
    private val toCorridor = ExitBlueprint("to corridor", setOf(CellCoordinate(4, 4)), "corridor", "entrance")
    private val corridor = blueprintOf(spawnPoints = mapOf("entrance" to SpawnPointBlueprint(CellCoordinate(0, 0), facing = null)))

    @Test
    fun startsThePlayerAtTheSpawnPointFacingTheGivenDirection() = runTest {
        val launcher = SceneGameLauncher(sourceOf("street" to street.right()), "street", "start", Facing.Left)

        val player = launcher.launch(backstageWith()).map { it.view().player }

        assertEquals(PlayerView(2f, 3f, Facing.Left, 0).right(), player)
    }

    @Test
    fun aSpawnPointWithItsOwnFacingOverridesTheGivenDirection() = runTest {
        val facingUp = blueprintOf(spawnPoints = mapOf("start" to SpawnPointBlueprint(CellCoordinate(2, 3), Facing.Up)))
        val launcher = SceneGameLauncher(sourceOf("street" to facingUp.right()), "street", "start", Facing.Left)

        val facing = launcher.launch(backstageWith()).map { it.view().player.facing }

        assertEquals(Facing.Up.right(), facing)
    }

    @Test
    fun reportsAMissingSpawnPoint() = runTest {
        val launcher = SceneGameLauncher(sourceOf("street" to street.right()), "street", "door", Facing.Left)

        assertEquals(SceneProblem.MissingSpawnPoint("street", "door").left(), launcher.launch(backstageWith()))
    }

    @Test
    fun passesOnProblemsFromTheSceneSource() = runTest {
        val problem = SceneProblem.ExternalTileset("street")
        val launcher = SceneGameLauncher(sourceOf("street" to problem.left()), "street", "start", Facing.Left)

        assertEquals(problem.left(), launcher.launch(backstageWith()))
    }

    @Test
    fun passesOnProblemsFromScenesBehindExits() = runTest {
        val problem = SceneProblem.ExternalTileset("corridor")
        val source = sourceOf("street" to street.copy(exits = listOf(toCorridor)).right(), "corridor" to problem.left())
        val launcher = SceneGameLauncher(source, "street", "start", Facing.Left)

        assertEquals(problem.left(), launcher.launch(backstageWith()))
    }

    @Test
    fun reportsAnExitToASpawnPointThatDoesNotExist() = runTest {
        val source = sourceOf(
            "street" to street.copy(exits = listOf(toCorridor.copy(spawnPoint = "window"))).right(),
            "corridor" to corridor.right(),
        )
        val launcher = SceneGameLauncher(source, "street", "start", Facing.Left)

        assertEquals(SceneProblem.MissingSpawnPoint("corridor", "window").left(), launcher.launch(backstageWith()))
    }
}
