package com.github.zev88.juneygift.engine.application.sound

import com.github.zev88.juneygift.engine.spi.MusicPlayer

class Jukebox(private val player: MusicPlayer) {
    private var track = SILENCE
    private var wantsMusic = true
    private var hushed = false
    private var speaker: Speaker = Unplugged()
    private val sounds: Map<Boolean, () -> Unit> = mapOf(true to { player.play(track) }, false to player::stop)

    fun cue(track: String) {
        this.track = track
        speaker.sound()
    }

    fun switch(on: Boolean) {
        wantsMusic = on
        speaker.sound()
    }

    fun hush() {
        hushed = true
        speaker.sound()
    }

    fun carryOn() {
        hushed = false
        speaker.sound()
    }

    fun plugIn() = speaker.plugIn()

    private interface Speaker {
        fun sound()
        fun plugIn()
    }

    private inner class Unplugged : Speaker {
        override fun sound() = Unit

        override fun plugIn() {
            speaker = Plugged()
            speaker.sound()
        }
    }

    private inner class Plugged : Speaker {
        override fun sound() = sounds.getValue(wantsMusic && !hushed)()

        override fun plugIn() = Unit
    }

    private companion object {
        const val SILENCE = ""
    }
}
