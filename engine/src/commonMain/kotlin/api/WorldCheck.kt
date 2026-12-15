package com.github.zev88.juneygift.engine.api

import arrow.core.Either

interface WorldCheck {
    suspend fun findProblems(): Either<SceneProblem, List<WorldProblem>>
}
