package com.github.zev88.juneygift.engine.adapter.browser

import com.github.zev88.juneygift.engine.spi.MusicPlayer

class BrowserMusicPlayer(private val loopAt: (String) -> Loop, gestures: Gestures) : MusicPlayer {
    private val loops = mutableMapOf<String, Loop>()
    private var wanted: Loop? = null

    init {
        gestures.onEach { wanted?.takeIf(Loop::isPaused)?.play() }
    }

    override fun play(track: String) {
        loops.filterKeys { it != track }.values.forEach(Loop::pause)
        wanted = loops.getOrPut(track) { loopAt(track) }.also(Loop::play)
    }

    override fun stop() {
        wanted = null
        loops.values.forEach(Loop::pause)
    }
}
