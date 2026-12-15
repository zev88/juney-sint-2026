package com.github.zev88.juneygift.engine.api

import arrow.core.Either

interface GameLauncher {
    suspend fun launch(): Either<SceneProblem, Game>
}
