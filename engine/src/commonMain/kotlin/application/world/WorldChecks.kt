package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.api.WorldProblem

class WorldChecks(private val checks: List<WorldCheck>) : WorldCheck {
    override suspend fun findProblems(): Either<SceneProblem, List<WorldProblem>> = either {
        checks.flatMap { it.findProblems().bind() }
    }
}
