package com.github.zev88.juneygift.engine.application.scene

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InspectableTest {

    @Test
    fun blankLinesSplitTheTextIntoPages() {
        val dialog = Inspectable("sign", setOf(CellPosition(0, 0)), "First page.\n\nSecond page.").openDialog()
        assertEquals("First page.", dialog.view().page)

        dialog.proceed {}
        dialog.proceed {}
        assertEquals("Second page.", dialog.view().page)
    }

    @Test
    fun coversOnlyItsOwnTiles() {
        val inspectable = Inspectable("sign", setOf(CellPosition(2, 3)), "Sign")

        assertTrue(inspectable.covers(CellPosition(2, 3)))
        assertFalse(inspectable.covers(CellPosition(3, 2)))
    }
}
