package com.github.zev88.juneygift.game.adapter.koin

import arrow.core.getOrElse
import com.github.zev88.juneygift.engine.adapter.i18n.JsonPhrasebookSource
import com.github.zev88.juneygift.engine.adapter.storage.JsonMemory
import com.github.zev88.juneygift.engine.adapter.storage.KeyValueStorage
import com.github.zev88.juneygift.engine.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.engine.api.ConsoleLauncher
import com.github.zev88.juneygift.engine.api.WorldCheck
import com.github.zev88.juneygift.engine.spi.Memory
import com.github.zev88.juneygift.engine.spi.MusicPlayer
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import com.github.zev88.juneygift.engine.spi.SceneSource
import com.github.zev88.juneygift.game.embeddedScenes
import com.github.zev88.juneygift.game.embeddedTexts
import com.github.zev88.juneygift.game.musicFiles
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

class JuneyWorldTest {
    private val koin = koinApplication {
        allowOverride(true)
        modules(
            juneyModule,
            module {
                single<SceneSource> { TiledSceneSource(::readEmbedded) }
                single<PhrasebookSource> { JsonPhrasebookSource(::readEmbedded) }
                single<Memory> { JsonMemory(ForgetfulStorage()) }
                single<MusicPlayer> { SilentPlayer() }
            },
        )
    }.koin

    @Test
    fun theGameStartsWithEveryScene() = runTest {
        koin.get<ConsoleLauncher>().launch().onLeft { fail(it.description) }
    }

    @Test
    fun everyExitInspectableAndSpawnPointCanBeReached() = runTest {
        val problems = koin.get<WorldCheck>().findProblems().getOrElse { fail(it.description) }

        assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "The maps have problems:\n") { "- ${it.description}" })
    }

    @Test
    fun everySceneHasItsMusicFile() = runTest {
        val scenes = koin.get<SceneSource>()
        val wanted = embeddedScenes.keys.associate { path ->
            val scene = path.substringAfterLast('/').removeSuffix(".tmj")
            scene to scenes.load(scene).getOrElse { fail(it.description) }.music
        }
        val missing = wanted.filterValues { it !in musicFiles }

        assertTrue(missing.isEmpty(), missing.entries.joinToString("\n", prefix = "Music not in files/music/:\n") { "- ${it.key}: ${it.value}" })
    }

    private fun readEmbedded(path: String): ByteArray = (embeddedScenes + embeddedTexts).getValue(path).encodeToByteArray()

    private class ForgetfulStorage : KeyValueStorage {
        override fun read(key: String): String? = null
        override fun write(key: String, value: String) = Unit
    }

    private class SilentPlayer : MusicPlayer {
        override fun play(track: String) = Unit
        override fun stop() = Unit
    }
}
