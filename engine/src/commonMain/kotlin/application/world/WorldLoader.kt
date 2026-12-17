package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.application.scene.Destination
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.spi.SceneSource

class WorldLoader(private val sceneSource: SceneSource) {
    suspend fun loadFrom(firstScene: String): Either<SceneProblem, World> = either {
        val scenes = linkedMapOf<String, Scene>()
        val pending = ArrayDeque(listOf(firstScene))
        while (pending.isNotEmpty()) {
            val sceneName = pending.removeFirst()
            if (sceneName in scenes) continue
            val scene = Scene.from(sceneSource.load(sceneName).bind())
            scenes[sceneName] = scene
            pending.addAll(scene.destinations().map(Destination::sceneName))
        }
        World.connecting(scenes).bind()
    }
}
