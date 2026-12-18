package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.api.Settings
import com.github.zev88.juneygift.engine.application.session.Backstage
import com.github.zev88.juneygift.engine.application.sound.Jukebox
import com.github.zev88.juneygift.engine.application.text.Phrases
import com.github.zev88.juneygift.engine.spi.Memory
import com.github.zev88.juneygift.engine.spi.MusicPlayer

class NotebookMemory(var settings: Settings? = null, var progress: Progress? = null) : Memory {
    override fun recallSettings() = settings

    override fun rememberSettings(settings: Settings) {
        this.settings = settings
    }

    override fun recallProgress() = progress

    override fun rememberProgress(progress: Progress) {
        this.progress = progress
    }
}

class RecordingPlayer : MusicPlayer {
    var playing: String? = null
        private set

    override fun play(track: String) {
        playing = track
    }

    override fun stop() {
        playing = null
    }
}

val SAME_WORDS = Phrases { it }

fun backstageWith(
    memory: Memory = NotebookMemory(),
    player: MusicPlayer = RecordingPlayer(),
    phrases: Phrases = SAME_WORDS,
) = Backstage(phrases, Jukebox(player), memory)
