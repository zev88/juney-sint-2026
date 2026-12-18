package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.either
import arrow.core.raise.ensureNotNull
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.application.scene.Destination
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.scene.SpawnPoint

class Entrance(val scene: Scene, val spawnPoint: SpawnPoint)

class World private constructor(private val scenes: Map<String, Scene>) {
    val sceneNames: Set<String> get() = scenes.keys

    fun scene(name: String): Scene = scenes.getValue(name)

    fun sceneNamed(name: String): Scene? = scenes[name]

    fun nameOf(scene: Scene): String = scenes.entries.first { it.value === scene }.key

    fun settle(finished: Set<String>) = scenes.values.forEach { it.settle(finished) }

    fun lineKeys(): Set<String> = scenes.values.flatMap(Scene::lineKeys).toSet()

    fun entranceTo(destination: Destination): Entrance = findEntrance(destination).getOrElse { error(it.description) }

    fun ensureEntranceTo(destination: Destination): Either<SceneProblem, Unit> = findEntrance(destination).map { }

    fun findEntrance(destination: Destination): Either<SceneProblem, Entrance> = either {
        val missing = SceneProblem.MissingSpawnPoint(destination.sceneName, destination.spawnPoint)
        val scene = ensureNotNull(scenes[destination.sceneName]) { missing }
        val spawnPoint = ensureNotNull(scene.spawnPoint(destination.spawnPoint)) { missing }
        Entrance(scene, spawnPoint)
    }

    companion object {
        fun connecting(scenes: Map<String, Scene>): Either<SceneProblem, World> = either {
            val world = World(scenes)
            scenes.values.flatMap { it.destinations() }.distinct().forEach { world.ensureEntranceTo(it).bind() }
            world
        }
    }
}
