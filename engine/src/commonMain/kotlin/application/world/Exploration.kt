package com.github.zev88.juneygift.engine.application.world

import com.github.zev88.juneygift.engine.api.WorldProblem
import com.github.zev88.juneygift.engine.application.scene.Area
import com.github.zev88.juneygift.engine.application.scene.Destination
import com.github.zev88.juneygift.engine.application.scene.Exit

class Exploration(private val world: World, private val start: Destination) {
    private val areas: Map<Destination, Area> = exploreFromTheStart()

    fun problems(): List<WorldProblem> = world.sceneNames.flatMap(::problemsIn) + entrancesWithNoWayBack()

    private fun exploreFromTheStart(): Map<Destination, Area> {
        val explored = linkedMapOf<Destination, Area>()
        val pending = ArrayDeque(listOf(start))
        while (pending.isNotEmpty()) {
            val destination = pending.removeFirst()
            if (destination in explored) continue
            val entrance = world.entranceTo(destination)
            val area = entrance.scene.survey().explore(from = entrance.spawnPoint.position)
            explored[destination] = area
            pending.addAll(area.exits.map(Exit::destination))
        }
        return explored
    }

    private fun problemsIn(sceneName: String): List<WorldProblem> {
        val scene = world.scene(sceneName)
        val survey = scene.survey()
        val explored = areas.filterKeys { it.sceneName == sceneName }.values
        return survey.spawnPointsInsideWalls().map { WorldProblem.SpawnPointInsideAWall(sceneName, it) } +
            survey.spawnPointsOnExits().map { WorldProblem.SpawnPointOnAnExit(sceneName, it) } +
            survey.exitsOutside(explored).map { WorldProblem.UnreachableExit(sceneName, it.name) } +
            survey.inspectablesOutside(explored).map { WorldProblem.UnreachableInspectable(sceneName, it.name) } +
            scene.stuckVisits().map { WorldProblem.StuckVisit(sceneName, it.visitor) }
    }

    private fun entrancesWithNoWayBack(): List<WorldProblem> {
        val startPosition = world.entranceTo(start).spawnPoint.position
        val returning = areas.filter { (entry, area) -> entry.sceneName == start.sceneName && startPosition in area }
            .keys.toMutableSet()
        do {
            val leadingBack = areas.filter { (entry, area) ->
                entry !in returning && area.exits.any { it.destination in returning }
            }.keys
            returning += leadingBack
        } while (leadingBack.isNotEmpty())
        return areas.keys.filterNot { it in returning }.map { WorldProblem.NoWayBack(it.sceneName, it.spawnPoint) }
    }
}
