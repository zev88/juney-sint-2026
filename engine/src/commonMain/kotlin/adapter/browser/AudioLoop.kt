@file:OptIn(ExperimentalWasmJsInterop::class)

package com.github.zev88.juneygift.engine.adapter.browser

class AudioLoop(address: String) : Loop {
    private val audio = Audio(address).apply { loop = true }

    override val isPaused get() = audio.paused

    override fun play() {
        val _ = audio.play().catch { null }
    }

    override fun pause() = audio.pause()
}
