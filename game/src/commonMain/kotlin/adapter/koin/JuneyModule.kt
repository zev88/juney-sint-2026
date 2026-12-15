package com.github.zev88.juneygift.game.adapter.koin

import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.GameLauncher
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.application.ReachabilityCheck
import com.github.zev88.juneygift.engine.application.SceneGameLauncher
import com.github.zev88.juneygift.engine.spi.SceneSource
import com.github.zev88.juneygift.game.adapter.compose.JuneyStyle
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
}

private suspend fun readResource(path: String): ByteArray = Res.readBytes(path)
