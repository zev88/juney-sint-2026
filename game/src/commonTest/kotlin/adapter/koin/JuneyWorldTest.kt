package com.github.zev88.juneygift.game.adapter.koin

import arrow.core.getOrElse
import com.github.zev88.juneygift.engine.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.engine.api.GameLauncher
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.spi.SceneSource
import com.github.zev88.juneygift.game.embeddedScenes
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

class JuneyWorldTest {
    private val koin = koinApplication {
        allowOverride(true)
        modules(juneyModule, module { single<SceneSource> { TiledSceneSource(::readEmbeddedScene) } })
    }.koin

    @Test
    fun theGameStartsWithEveryScene() = runTest {
        koin.get<GameLauncher>().launch().onLeft { fail(it.description) }
    }

    @Test
    fun everyExitInspectableAndSpawnPointCanBeReached() = runTest {
        val problems = koin.get<WorldCheck>().findProblems().getOrElse { fail(it.description) }

        assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "The maps have problems:\n") { "- ${it.description}" })
    }

    private fun readEmbeddedScene(path: String): ByteArray = embeddedScenes.getValue(path).encodeToByteArray()
}
