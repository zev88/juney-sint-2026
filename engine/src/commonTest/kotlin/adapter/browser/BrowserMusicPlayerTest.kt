package com.github.zev88.juneygift.engine.adapter.browser

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BrowserMusicPlayerTest {
    private val browser = StrictBrowser()
    private val player = BrowserMusicPlayer(browser::loopAt, browser)

    @Test
    fun aTrackTheBrowserBlockedStartsWithTheNextTouch() {
        player.play("outside.mp3")
        assertFalse(browser.isPlaying("outside.mp3"))

        browser.touch()

        assertTrue(browser.isPlaying("outside.mp3"))
    }

    @Test
    fun aStoppedTrackStaysSilentAfterATouch() {
        player.play("outside.mp3")
        player.stop()

        browser.touch()

        assertFalse(browser.isPlaying("outside.mp3"))
    }

    @Test
    fun onlyTheLastTrackStartsWithTheTouch() {
        player.play("outside.mp3")
        player.play("inside.mp3")

        browser.touch()

        assertTrue(browser.isPlaying("inside.mp3"))
        assertFalse(browser.isPlaying("outside.mp3"))
    }
}

private class StrictBrowser : Gestures {
    private var touched = false
    private val reactions = mutableListOf<() -> Unit>()
    private val loops = mutableMapOf<String, Loop>()

    fun loopAt(track: String): Loop = BlockedUntilTouched().also { loops[track] = it }

    fun touch() {
        touched = true
        reactions.forEach { it() }
    }

    fun isPlaying(track: String) = loops[track]?.isPaused == false

    override fun onEach(react: () -> Unit) {
        reactions += react
    }

    private inner class BlockedUntilTouched : Loop {
        override var isPaused = true

        override fun play() {
            isPaused = !touched
        }

        override fun pause() {
            isPaused = true
        }
    }
}
