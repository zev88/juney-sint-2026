package com.github.zev88.juneygift.engine.api

import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class TileAnimationTest {
    private val flame = TileAnimation(
        listOf(AnimationFrame(tile = 0, duration = 100.milliseconds), AnimationFrame(tile = 2, duration = 300.milliseconds)),
    )

    @Test
    fun showsEachFrameForItsDuration() {
        assertEquals(listOf(0, 0, 2, 2), listOf(0, 99, 100, 399).map { flame.tileAt(it.milliseconds) })
    }

    @Test
    fun startsOverAfterTheLastFrame() {
        assertEquals(0, flame.tileAt(450.milliseconds))
    }

    @Test
    fun aTilesetShowsStillTilesAsTheyAre() {
        val tileset = TilesetView("fire.png", columns = 4, animations = mapOf(0 to flame))

        assertEquals(listOf(2, 5), listOf(tileset.tileShownAt(0, 150.milliseconds), tileset.tileShownAt(5, 150.milliseconds)))
    }
}
