package com.github.zev88.juneygift.engine.application.text

import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.Switch
import com.github.zev88.juneygift.engine.api.TitleTexts
import com.github.zev88.juneygift.engine.spi.Phrasebook
import com.github.zev88.juneygift.engine.spi.PuzzleTexts
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslatorTest {
    private val title = TitleTexts("J", "S", "2026", "Start", "Start over", "Continue", Switch("on", "off"), "Help", "EN", "Help text")
    private val translator = Translator(
        mapOf(
            Language.English to Phrasebook(title, PuzzleTexts("Solve it."), mapOf("sign" to "Hello", "door" to "A door")),
            Language.Dutch to Phrasebook(title.copy(start = "Begin"), PuzzleTexts("Los het op."), mapOf("sign" to "Hallo", "old" to "Oud")),
        ),
        Language.English,
    )

    @Test
    fun givesThePuzzleInstructionsInTheChosenLanguage() {
        translator.speak(Language.Dutch)

        assertEquals("Los het op.", translator.puzzleInstructions())
    }

    @Test
    fun readsTheLineInTheChosenLanguage() {
        translator.speak(Language.Dutch)

        assertEquals("Hallo", translator.line("sign"))
    }

    @Test
    fun aLineWithoutTranslationShowsItsKey() {
        translator.speak(Language.Dutch)

        assertEquals("door", translator.line("door"))
    }

    @Test
    fun knowsTheTitleTextsOfEveryLanguage() {
        assertEquals(mapOf(Language.English to "Start", Language.Dutch to "Begin"), translator.titles().mapValues { it.value.start })
    }

    @Test
    fun findsTheLinesALanguageIsMissing() {
        assertEquals(mapOf(Language.Dutch to setOf("door")), translator.missingLines(setOf("sign", "door")))
    }

    @Test
    fun findsTheLinesNoMapUses() {
        assertEquals(mapOf(Language.Dutch to setOf("old")), translator.unusedLines(setOf("sign", "door")))
    }
}
