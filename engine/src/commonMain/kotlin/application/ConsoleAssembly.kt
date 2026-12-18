package com.github.zev88.juneygift.engine.application

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.Console
import com.github.zev88.juneygift.engine.api.ConsoleLauncher
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.Settings
import com.github.zev88.juneygift.engine.application.session.Backstage
import com.github.zev88.juneygift.engine.application.sound.Jukebox
import com.github.zev88.juneygift.engine.application.text.Translator
import com.github.zev88.juneygift.engine.application.world.SceneGameLauncher
import com.github.zev88.juneygift.engine.spi.Memory
import com.github.zev88.juneygift.engine.spi.MusicPlayer
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import kotlin.random.Random

class ConsoleAssembly(
    private val gameLauncher: SceneGameLauncher,
    private val phrasebooks: PhrasebookSource,
    private val memory: Memory,
    private val musicPlayer: MusicPlayer,
    private val defaults: Settings,
) : ConsoleLauncher {
    override suspend fun launch(): Either<SceneProblem, Console> = either {
        val settings = memory.recallSettings() ?: defaults
        val translator = Translator(Language.entries.associateWith { phrasebooks.load(it).bind() }, settings.language)
        val jukebox = Jukebox(musicPlayer)
        val preferences = Preferences(translator, jukebox, memory)
        preferences.adopt(settings)
        val game = gameLauncher.launch(Backstage(translator, jukebox, memory)).bind()
        val bookmark = memory.recallProgress()?.let(::SavedBookmark) ?: NoBookmark
        val puzzles = PuzzleBox(Random.Default, translator::puzzleInstructions)
        ConsoleSession(TitleMenu(translator.titles(), settings, preferences::adopt), game, puzzles, bookmark)
    }
}
