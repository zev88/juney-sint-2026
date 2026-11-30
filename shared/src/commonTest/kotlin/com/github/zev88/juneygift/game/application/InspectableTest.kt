package com.github.zev88.juneygift.game.application

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InspectableTest {

    @Test
    fun blankLinesSplitTheTextIntoPages() {
        val dialog = Inspectable(setOf(TilePosition(0, 0)), "First page.\n\nSecond page.").openDialog()
        assertEquals("First page.", dialog.view().page)

        dialog.proceed()
        dialog.proceed()
        assertEquals("Second page.", dialog.view().page)
    }

    @Test
    fun coversOnlyItsOwnTiles() {
        val inspectable = Inspectable(setOf(TilePosition(2, 3)), "Sign")

        assertTrue(inspectable.covers(TilePosition(2, 3)))
        assertFalse(inspectable.covers(TilePosition(3, 2)))
    }
}
