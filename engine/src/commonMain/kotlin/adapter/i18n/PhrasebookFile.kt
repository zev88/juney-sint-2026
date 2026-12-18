package com.github.zev88.juneygift.engine.adapter.i18n

import com.github.zev88.juneygift.engine.api.Switch
import com.github.zev88.juneygift.engine.api.TitleTexts
import com.github.zev88.juneygift.engine.spi.Phrasebook
import com.github.zev88.juneygift.engine.spi.PuzzleTexts
import kotlinx.serialization.Serializable

@Serializable
class PhrasebookFile(private val title: TitleFile, private val puzzle: PuzzleFile, private val lines: Map<String, String>) {
    fun toPhrasebook() = Phrasebook(title.toTexts(), puzzle.toTexts(), lines)
}

@Serializable
class PuzzleFile(private val instructions: String) {
    fun toTexts() = PuzzleTexts(instructions)
}

@Serializable
class TitleFile(
    private val title: String,
    private val subtitle: String,
    private val year: String,
    private val start: String,
    private val startOver: String,
    private val resume: String,
    private val musicOn: String,
    private val musicOff: String,
    private val instructions: String,
    private val language: String,
    private val instructionsText: String,
) {
    fun toTexts() = TitleTexts(
        title = title,
        subtitle = subtitle,
        year = year,
        start = start,
        startOver = startOver,
        resume = resume,
        music = Switch(on = musicOn, off = musicOff),
        instructions = instructions,
        language = language,
        instructionsText = instructionsText,
    )
}
