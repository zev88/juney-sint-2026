@file:OptIn(ExperimentalWasmJsInterop::class)

package com.github.zev88.juneygift.engine.adapter.browser

import com.github.zev88.juneygift.engine.spi.MusicPlayer

class BrowserMusicPlayer(private val addressOf: (String) -> String) : MusicPlayer {
    private val loops = mutableMapOf<String, Audio>()

    override fun play(track: String) {
        loops.filterKeys { it != track }.values.forEach(Audio::pause)
        val _ = loops.getOrPut(track) { Audio(addressOf(track)).apply { loop = true } }.play().catch { null }
    }

    override fun stop() = loops.values.forEach(Audio::pause)
}
