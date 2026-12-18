package com.github.zev88.juneygift.engine.api

import arrow.core.Either

interface ConsoleLauncher {
    suspend fun launch(): Either<SceneProblem, Console>
}
