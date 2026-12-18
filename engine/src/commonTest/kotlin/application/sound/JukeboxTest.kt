package com.github.zev88.juneygift.engine.application.sound

import com.github.zev88.juneygift.engine.application.RecordingPlayer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JukeboxTest {
    private val player = RecordingPlayer()
    private val jukebox = Jukebox(player)

    @Test
    fun staysQuietUntilPluggedIn() {
        jukebox.cue("outside")

        assertNull(player.playing)
    }

    @Test
    fun playsTheCuedTrackOncePluggedIn() {
        jukebox.cue("outside")
        jukebox.plugIn()

        assertEquals("outside", player.playing)
    }

    @Test
    fun followsTheScene() {
        jukebox.plugIn()
        jukebox.cue("outside")
        jukebox.cue("inside")

        assertEquals("inside", player.playing)
    }

    @Test
    fun switchingTheMusicOffStopsIt() {
        jukebox.cue("outside")
        jukebox.plugIn()
        jukebox.switch(on = false)

        assertNull(player.playing)
    }

    @Test
    fun aSwitchedOffJukeboxStaysQuietWhenTheSceneChanges() {
        jukebox.switch(on = false)
        jukebox.plugIn()
        jukebox.cue("inside")

        assertNull(player.playing)
    }

    @Test
    fun switchingTheMusicBackOnPlaysTheCurrentTrack() {
        jukebox.cue("inside")
        jukebox.plugIn()
        jukebox.switch(on = false)
        jukebox.switch(on = true)

        assertEquals("inside", player.playing)
    }

    @Test
    fun hushingStopsTheMusicUntilItCarriesOn() {
        jukebox.cue("inside")
        jukebox.plugIn()

        jukebox.hush()
        assertNull(player.playing)

        jukebox.carryOn()
        assertEquals("inside", player.playing)
    }

    @Test
    fun aHushedJukeboxStaysQuietWhenSwitchedOn() {
        jukebox.cue("inside")
        jukebox.plugIn()
        jukebox.hush()
        jukebox.switch(on = true)

        assertNull(player.playing)
    }
}
