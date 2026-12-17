package com.github.zev88.juneygift.game.adapter.koin

import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.TitleMenu
import com.github.zev88.juneygift.engine.application.world.ReachabilityCheck
import com.github.zev88.juneygift.engine.application.world.SceneGameLauncher
import com.github.zev88.juneygift.engine.spi.SceneSource
import com.github.zev88.juneygift.game.adapter.compose.JuneyStyle
import com.github.zev88.juneygift.game.adapter.compose.JuneyTitle
import juney_sint_2026.game.generated.resources.Res
import org.koin.dsl.module

private const val FIRST_SCENE = "street"
private const val START = "start"

val juneyModule = module {
    single<SceneSource> { TiledSceneSource(::readResource) }
    single<GameLauncher> {
        SceneGameLauncher(get(), firstScene = FIRST_SCENE, spawnPoint = START, initialFacing = Facing.Right)
    }
    single<WorldCheck> { ReachabilityCheck(get(), firstScene = FIRST_SCENE, spawnPoint = START) }
    single { ImageLibrary(::readResource) }
    single<GameStyle> { JuneyStyle.style }
    factory<TitleScreen> { TitleMenu(JuneyTitle.texts, Settings(Language.English, music = true)) }
}

private suspend fun readResource(path: String): ByteArray = Res.readBytes(path)
