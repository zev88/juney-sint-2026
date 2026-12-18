package com.github.zev88.juneygift.engine.spi

import arrow.core.Either
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.TitleTexts

interface PhrasebookSource {
    suspend fun load(language: Language): Either<SceneProblem, Phrasebook>
}

class Phrasebook(val title: TitleTexts, val puzzle: PuzzleTexts, val lines: Map<String, String>)

class PuzzleTexts(val instructions: String)
