package com.github.zev88.juneygift.engine.adapter.tiled

import kotlin.test.assertEquals
import kotlin.test.Test

class ResourcePathTest {

    @Test
    fun resolvesParentDirectories() {
        val resolved = ResourcePath("files/scenes").resolve("../tilesets/placeholder.png")

        assertEquals("files/tilesets/placeholder.png", resolved.value)
    }

    @Test
    fun ignoresCurrentDirectorySegments() {
        val resolved = ResourcePath("files").resolve("./scenes/street.tmj")

        assertEquals("files/scenes/street.tmj", resolved.value)
    }

    @Test
    fun theDirectoryDropsTheFileName() {
        assertEquals("files/scenes", ResourcePath("files/scenes/street.tmj").directory().value)
    }
}
