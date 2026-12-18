package com.github.zev88.juneygift.engine.application.scene

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InspectableTest {

    @Test
    fun blankLinesSplitTheTextIntoPages() {
        val dialog = Inspectable("sign", setOf(CellPosition(0, 0)), Remark("First page.\n\nSecond page.")).openDialog { it }
        assertEquals("First page.", dialog.view().page)

        dialog.proceed {}
        dialog.proceed {}
        assertEquals("Second page.", dialog.view().page)
    }

    @Test
    fun coversOnlyItsOwnTiles() {
        val inspectable = Inspectable("sign", setOf(CellPosition(2, 3)), Remark("Sign"))

        assertTrue(inspectable.covers(CellPosition(2, 3)))
        assertFalse(inspectable.covers(CellPosition(3, 2)))
    }

    @Test
    fun aRevealedHintIsReadAfterTheUsualText() {
        val pinball = Inspectable("pinball", setOf(CellPosition(0, 0)), Remark("A pinball."))
        pinball.reveal(Remark("Look under it!"))
        val dialog = pinball.openDialog { it }
        assertEquals("A pinball.", dialog.view().page)

        dialog.proceed {}
        dialog.proceed {}
        assertEquals("Look under it!", dialog.view().page)
    }
}
