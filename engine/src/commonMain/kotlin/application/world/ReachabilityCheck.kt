package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.api.WorldProblem
import com.github.zev88.juneygift.engine.application.scene.Destination
import com.github.zev88.juneygift.engine.spi.SceneSource

class ReachabilityCheck(
    sceneSource: SceneSource,
    private val firstScene: String,
    private val spawnPoint: String,
) : WorldCheck {
    private val loader = WorldLoader(sceneSource)

    override suspend fun findProblems(): Either<SceneProblem, List<WorldProblem>> = either {
        val world = loader.loadFrom(firstScene).bind()
        val start = Destination(firstScene, spawnPoint)
        world.ensureEntranceTo(start).bind()
        Exploration(world, start).problems()
    }
}
