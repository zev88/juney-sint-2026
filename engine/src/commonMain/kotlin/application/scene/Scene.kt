package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.SceneView
import com.github.zev88.juneygift.engine.application.character.Npc
import com.github.zev88.juneygift.engine.application.sound.Jukebox
import com.github.zev88.juneygift.engine.application.world.Survey
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import kotlin.time.Duration

class Scene(
    private val floor: Floor,
    private val cast: Cast,
    private val landmarks: Landmarks,
    private val view: SceneView,
    private val music: String,
) {
    val cellSize get() = floor.cellSize

    fun isWalkable(position: CellPosition) = floor.canStand(position, cast.occupiedCells())

    fun spawnPoint(name: String): SpawnPoint? = landmarks.spawnPoints[name]

    fun inspectableAt(position: CellPosition): Inspectable? = cast.inspectableOn(floor.feetAt(position))

    fun npcAt(position: CellPosition): Npc? = cast.npcOn(floor.feetAt(position))

    fun npcNamed(name: String): Npc? = cast.named(name)

    fun npcViews() = cast.views()

    fun advance(elapsed: Duration) = cast.advance(elapsed)

    fun markViews() = cast.markViews()

    fun playMusicOn(jukebox: Jukebox) = jukebox.cue(music)

    fun end(visit: Visit) = visit.endIn(cast)

    fun settle(finished: Set<String>) = landmarks.visitsAmong(finished).forEach(::end)

    fun lineKeys(): Set<String> =
        (cast.inspectables.map { it.line.key } + landmarks.visits.flatMap(Visit::lineKeys)).toSet()

    fun exitAt(position: CellPosition): Exit? = landmarks.exitOn(floor.feetAt(position))

    fun eventAt(position: CellPosition): String? = landmarks.eventOn(floor.feetAt(position))

    fun visitAt(position: CellPosition): Visit? = landmarks.visitOn(floor.feetAt(position))

    fun destinations(): List<Destination> = landmarks.exits.map(Exit::destination)

    fun spotsBeside(position: CellPosition) = floor.spotsBeside(position)

    fun routeTo(walker: Npc, goals: Set<CellPosition>, around: CellPosition) = route(walker, around) { it in goals }

    fun routeOut(walker: Npc, exitName: String, around: CellPosition): List<CellPosition> =
        landmarks.exitNamed(exitName)?.let { exit -> route(walker, around) { floor.feetAt(it).any(exit::covers) } } ?: emptyList()

    fun survey() = Survey(this, cast, landmarks)

    fun stuckVisits() = VisitRehearsal(floor, cast, landmarks).stuckVisits()

    fun view() = view

    private fun route(walker: Npc, around: CellPosition, isGoal: (CellPosition) -> Boolean): List<CellPosition> {
        val obstacles = cast.cellsAround(walker) + floor.feetAt(around)
        return Routes.find(walker.cell, { floor.canStand(it, obstacles) }, isGoal)
    }

    companion object {
        fun from(blueprint: SceneBlueprint) = SceneAssembly.assemble(blueprint)
    }
}
