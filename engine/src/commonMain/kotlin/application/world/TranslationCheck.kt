package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.api.WorldProblem
import com.github.zev88.juneygift.engine.application.text.Translator
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import com.github.zev88.juneygift.engine.spi.SceneSource

class TranslationCheck(
    sceneSource: SceneSource,
    private val phrasebooks: PhrasebookSource,
    private val firstScene: String,
) : WorldCheck {
    private val loader = WorldLoader(sceneSource)

    override suspend fun findProblems(): Either<SceneProblem, List<WorldProblem>> = either {
        val keys = loader.loadFrom(firstScene).bind().lineKeys()
        val translator = Translator(Language.entries.associateWith { phrasebooks.load(it).bind() }, Language.entries.first())
        translator.missingLines(keys).flatMap { (language, missing) -> missing.map { WorldProblem.MissingLine(language, it) } } +
            translator.unusedLines(keys).flatMap { (language, unused) -> unused.map { WorldProblem.UnusedLine(language, it) } }
    }
}
