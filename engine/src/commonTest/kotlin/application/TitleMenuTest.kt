package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class TitleMenuTest {
    private val english = TitleTexts("Juney's", "Sinterklaas", "2026", "Start", "Start over", "Continue", Switch("Music: on", "Music: off"), "Instructions", "Language: English", "A gift game.")
    private val dutch = TitleTexts("Juney's", "Sinterklaas", "2026", "Start", "Opnieuw starten", "Verder", Switch("Muziek: aan", "Muziek: uit"), "Instructies", "Taal: Nederlands", "Een cadeauspel.")
    private val changes = mutableListOf<Settings>()
    private val menu = TitleMenu(mapOf(Language.English to english, Language.Dutch to dutch), Settings(Language.English, music = true), changes::add)
    private var starts = 0
    private var resumes = 0

    init {
        menu.showTitle { starts++ }
    }

    @Test
    fun startsOnStart() {
        assertEquals(listOf("Start", "Music: on", "Instructions", "Language: English"), menu.view().options)
        assertEquals(0, menu.view().selected)
    }

    @Test
    fun choosingStartStartsTheGameWithTheSettings() {
        tap(Button.Action)

        assertEquals(1, starts)
        assertEquals(Settings(Language.English, music = true), menu.view().settings)
    }

    @Test
    fun theCursorWrapsAround() {
        tap(Button.Up)

        assertEquals(3, menu.view().selected)
    }

    @Test
    fun everyChangedSettingIsPassedOn() {
        tap(Button.Down)
        tap(Button.Action)
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Right)

        assertEquals(listOf(Settings(Language.English, music = false), Settings(Language.Dutch, music = false)), changes)
    }

    @Test
    fun aSavedGameOffersToContinueBeforeStartingOver() {
        var continues = 0
        menu.showSavedTitle(onContinue = { continues++ }, onStart = { starts++ })

        assertEquals(listOf("Continue", "Start over", "Music: on", "Instructions", "Language: English"), menu.view().options)
        tap(Button.Action)
        assertEquals(1 to 0, continues to starts)
    }

    @Test
    fun startingOverIsOneStepDownWhenThereIsASavedGame() {
        var continues = 0
        menu.showSavedTitle(onContinue = { continues++ }, onStart = { starts++ })

        tap(Button.Down)
        tap(Button.Action)

        assertEquals(0 to 1, continues to starts)
    }

    @Test
    fun choosingMusicTurnsItOff() {
        tap(Button.Down)
        tap(Button.Action)

        assertEquals("Music: off", menu.view().options[1])
        assertFalse(menu.view().settings.music)
    }

    @Test
    fun choosingTheLanguageTranslatesTheMenu() {
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Right)

        assertEquals(Language.Dutch, menu.view().settings.language)
        assertEquals(listOf("Start", "Muziek: aan", "Instructies", "Taal: Nederlands"), menu.view().options)
    }

    @Test
    fun instructionsShowTheExplanationUntilItIsRead() {
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Action)
        assertEquals("A gift game.", menu.view().dialog?.page)

        tap(Button.Down)
        tap(Button.Action)
        tap(Button.Action)

        assertNull(menu.view().dialog)
        assertEquals(2, menu.view().selected)
    }

    @Test
    fun backClosesTheExplanationRightAway() {
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Action)

        tap(Button.Back)

        assertNull(menu.view().dialog)
    }

    @Test
    fun backDoesNothingInTheMenu() {
        tap(Button.Down)
        tap(Button.Back)

        assertEquals(1, menu.view().selected)
        assertEquals(0, starts)
    }

    @Test
    fun theStartButtonStartsTheGame() {
        tap(Button.Down)
        tap(Button.Start)

        assertEquals(1, starts)
    }

    @Test
    fun pausedItOffersToContinue() {
        tap(Button.Action)

        pause()

        assertEquals("Continue", menu.view().options.first())
    }

    @Test
    fun pausedBackResumesTheGame() {
        tap(Button.Action)
        pause()

        tap(Button.Back)

        assertEquals(1, resumes)
    }

    @Test
    fun pausedCancelResumesTheGame() {
        tap(Button.Action)
        pause()

        tap(Button.Cancel)

        assertEquals(1, resumes)
    }

    @Test
    fun cancelClosesTheExplanation() {
        tap(Button.Down)
        tap(Button.Down)
        tap(Button.Action)

        tap(Button.Cancel)

        assertNull(menu.view().dialog)
    }

    @Test
    fun holdingAButtonMovesOnlyOnce() {
        menu.press(Button.Down)
        menu.press(Button.Down)

        assertEquals(1, menu.view().selected)
    }

    @Test
    fun pausedContinueResumesInsteadOfStartingAgain() {
        tap(Button.Action)
        pause()

        tap(Button.Action)

        assertEquals(1, starts)
        assertEquals(1, resumes)
    }

    private fun pause() = menu.showPause { resumes++ }

    private fun tap(button: Button) {
        menu.press(button)
        menu.release(button)
    }
}
