package com.github.zev88.juneygift.engine.spi

import arrow.core.Either
import com.github.zev88.juneygift.engine.api.SceneProblem

interface SceneSource {
    suspend fun load(sceneName: String): Either<SceneProblem, SceneBlueprint>
}
