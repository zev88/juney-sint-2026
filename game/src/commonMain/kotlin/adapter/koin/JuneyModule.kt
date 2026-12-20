package com.github.zev88.juneygift.game.adapter.koin

import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.browser.BrowserMusicPlayer
import com.github.zev88.juneygift.engine.adapter.browser.AudioLoop
import com.github.zev88.juneygift.engine.adapter.browser.DocumentGestures
import com.github.zev88.juneygift.engine.adapter.browser.BrowserSessionStorage
import com.github.zev88.juneygift.engine.adapter.browser.NavigatorTouchScreen
import com.github.zev88.juneygift.engine.adapter.compose.controls.TouchScreen
import com.github.zev88.juneygift.engine.adapter.i18n.JsonPhrasebookSource
import com.github.zev88.juneygift.engine.adapter.storage.JsonMemory
import com.github.zev88.juneygift.engine.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.ConsoleAssembly
import com.github.zev88.juneygift.engine.application.world.ReachabilityCheck
import com.github.zev88.juneygift.engine.application.world.SceneGameLauncher
import com.github.zev88.juneygift.engine.application.world.TranslationCheck
import com.github.zev88.juneygift.engine.application.world.WorldChecks
import com.github.zev88.juneygift.engine.spi.Memory
import com.github.zev88.juneygift.engine.spi.MusicPlayer
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import com.github.zev88.juneygift.engine.spi.SceneSource
import com.github.zev88.juneygift.game.adapter.compose.JuneyStyle
import juney_sint_2026.game.generated.resources.Res
import org.koin.dsl.module

private const val FIRST_SCENE = "street"
private const val START = "start"

val juneyModule = module {
    single<SceneSource> { TiledSceneSource(::readResource) }
    single<PhrasebookSource> { JsonPhrasebookSource(::readResource) }
    single<Memory> { JsonMemory(BrowserSessionStorage) }
    single<MusicPlayer> { BrowserMusicPlayer({ track -> AudioLoop(Res.getUri("files/music/$track")) }, DocumentGestures) }
    single<ConsoleLauncher> {
        ConsoleAssembly(
            gameLauncher = SceneGameLauncher(get(), firstScene = FIRST_SCENE, spawnPoint = START, initialFacing = Facing.Right),
            phrasebooks = get(),
            memory = get(),
            musicPlayer = get(),
            defaults = Settings(Language.Dutch, music = true),
        )
    }
    single<WorldCheck> {
        WorldChecks(
            listOf(
                ReachabilityCheck(get(), firstScene = FIRST_SCENE, spawnPoint = START),
                TranslationCheck(get(), get(), firstScene = FIRST_SCENE),
            ),
        )
    }
    single { ImageLibrary(::readResource) }
    single<GameStyle> { JuneyStyle.style }
    single<TouchScreen> { NavigatorTouchScreen }
}

private suspend fun readResource(path: String): ByteArray = Res.readBytes(path)
