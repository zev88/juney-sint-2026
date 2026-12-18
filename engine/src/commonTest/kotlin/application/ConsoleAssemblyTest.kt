package com.github.zev88.juneygift.engine.application

import arrow.core.right
import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.world.SceneGameLauncher
import com.github.zev88.juneygift.engine.spi.Phrasebook
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import com.github.zev88.juneygift.engine.spi.PuzzleTexts
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ConsoleAssemblyTest {
    private val english = TitleTexts("J", "S", "2026", "Start", "Start over", "Continue", Switch("Music: on", "Music: off"), "Help", "EN", "Help")
    private val dutch = TitleTexts("J", "S", "2026", "Start", "Opnieuw starten", "Verder", Switch("Muziek: aan", "Muziek: uit"), "Hulp", "NL", "Hulp")
    private val phrasebooks = object : PhrasebookSource {
        override suspend fun load(language: Language) =
            Phrasebook(mapOf(Language.English to english, Language.Dutch to dutch).getValue(language), PuzzleTexts("Solve it."), emptyMap()).right()
    }
    private val memory = NotebookMemory()

    @Test
    fun startsInTheDefaultLanguageTheFirstTime() = runTest {
        assertEquals(listOf("Start", "Muziek: aan", "Hulp", "NL"), titleOf(launch()).options)
    }

    @Test
    fun startsInTheLanguageChosenBefore() = runTest {
        memory.settings = Settings(Language.English, music = false)

        assertEquals(listOf("Start", "Music: off", "Help", "EN"), titleOf(launch()).options)
    }

    @Test
    fun offersToContinueASavedGame() = runTest {
        memory.progress = Progress("street", 1, 1, Facing.Down, emptySet())

        assertEquals(listOf("Verder", "Opnieuw starten", "Muziek: aan", "Hulp", "NL"), titleOf(launch()).options)
    }

    @Test
    fun continuingReturnsJuneyToTheSavedPlace() = runTest {
        memory.progress = Progress("street", 3, 3, Facing.Right, emptySet())
        val console = launch()

        tap(console, Button.Action)

        assertEquals(3 to 3, juneyIn(console))
    }

    @Test
    fun startingOverWithTheActionButtonBeginsAtTheStart() = runTest {
        memory.progress = Progress("street", 3, 3, Facing.Right, emptySet())
        val console = launch()

        tap(console, Button.Down)
        tap(console, Button.Action)

        assertEquals(1 to 1, juneyIn(console))
    }

    @Test
    fun startingOverWithTheStartButtonBeginsAtTheStart() = runTest {
        memory.progress = Progress("street", 3, 3, Facing.Right, emptySet())
        val console = launch()

        tap(console, Button.Down)
        tap(console, Button.Start)

        assertEquals(1 to 1, juneyIn(console))
    }

    @Test
    fun theStartButtonContinuesWhenContinueIsSelected() = runTest {
        memory.progress = Progress("street", 3, 3, Facing.Right, emptySet())
        val console = launch()

        tap(console, Button.Start)

        assertEquals(3 to 3, juneyIn(console))
    }

    @Test
    fun theStartButtonBeginsTheFirstChoiceFromTheSettings() = runTest {
        memory.progress = Progress("street", 3, 3, Facing.Right, emptySet())
        val console = launch()

        tap(console, Button.Up)
        tap(console, Button.Start)

        assertEquals(3 to 3, juneyIn(console))
    }

    private suspend fun launch(): Console {
        val launcher = SceneGameLauncher(sourceOf("street" to blueprintOf().right()), "street", "start", Facing.Down)
        val assembly = ConsoleAssembly(launcher, phrasebooks, memory, RecordingPlayer(), Settings(Language.Dutch, music = true))
        return assembly.launch().getOrNull() ?: error("The console did not launch")
    }

    private fun titleOf(console: Console) = assertIs<TitleShown>(console.view()).title

    private fun tap(console: Console, button: Button) {
        console.press(button)
        console.release(button)
    }

    private fun juneyIn(console: Console): Pair<Int, Int> {
        val player = assertIs<GameShown>(console.view()).game.player
        return player.column.toInt() to player.row.toInt()
    }
}
