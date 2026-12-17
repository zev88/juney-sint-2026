package com.github.zev88.juneygift.engine.application.world

import com.github.zev88.juneygift.engine.application.scene.*

class Survey(private val scene: Scene, private val cast: Cast, private val landmarks: Landmarks) {
    fun explore(from: CellPosition): Area {
        val reached = mutableSetOf(from)
        val exitsReached = mutableSetOf<Exit>()
        val pending = ArrayDeque(listOf(from))
        while (pending.isNotEmpty()) {
            val position = pending.removeFirst()
            Direction.entries.map(position::next).filter(scene::isWalkable).forEach { next ->
                val exit = scene.exitAt(next)
                when {
                    exit != null -> exitsReached += exit
                    reached.add(next) -> pending.addLast(next)
                }
            }
        }
        val inspected = reached.flatMap { position -> Direction.entries.mapNotNull { scene.inspectableAt(position.next(it)) } }
        return Area(reached, exitsReached, inspected.toSet())
    }

    fun spawnPointsInsideWalls(): List<String> =
        landmarks.spawnPoints.filterValues { !scene.isWalkable(it.position) }.keys.toList()

    fun spawnPointsOnExits(): List<String> =
        landmarks.spawnPoints.filterValues { scene.exitAt(it.position) != null }.keys.toList()

    fun exitsOutside(areas: Collection<Area>): List<Exit> =
        landmarks.exits.filter { exit -> areas.none { exit in it.exits } }

    fun inspectablesOutside(areas: Collection<Area>): List<Inspectable> =
        cast.inspectables.filter { inspectable -> areas.none { inspectable in it.inspectables } }
}
