package com.github.zev88.juneygift.engine.application

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class DialogTest {

    @Test
    fun revealsThePageOverTime() {
        val dialog = Dialog(listOf("Hello there"))

        dialog.advance(100.milliseconds)

        assertEquals(4, dialog.view().revealedCharacters)
        assertFalse(dialog.view().isPageComplete)
    }

    @Test
    fun proceedingRevealsTheWholePageFirst() {
        val dialog = Dialog(listOf("Hello there"))

        dialog.proceed()

        assertEquals(11, dialog.view().revealedCharacters)
        assertTrue(dialog.view().isPageComplete)
    }

    @Test
    fun proceedingACompletePageShowsTheNextOne() {
        val dialog = Dialog(listOf("One", "Two"))

        dialog.proceed()
        dialog.proceed()

        assertEquals("Two", dialog.view().page)
        assertFalse(dialog.view().hasMorePages)
    }

    @Test
    fun announcesThatMorePagesFollow() {
        assertTrue(Dialog(listOf("One", "Two")).view().hasMorePages)
    }

    @Test
    fun finishesAfterTheLastPage() {
        val dialog = Dialog(listOf("Only"))

        dialog.proceed()
        dialog.proceed()

        assertTrue(dialog.isFinished)
    }
}
