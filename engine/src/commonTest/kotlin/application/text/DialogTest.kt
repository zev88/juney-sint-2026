package com.github.zev88.juneygift.engine.application.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class DialogTest {

    @Test
    fun revealsThePageOverTime() {
        val dialog = Dialog("Hello there", DialogFormat.GAME_BOY)

        dialog.advance(100.milliseconds)

        assertEquals(4, dialog.view().revealedCharacters)
        assertFalse(dialog.view().isPageComplete)
    }

    @Test
    fun proceedingRevealsTheWholePageFirst() {
        val dialog = Dialog("Hello there", DialogFormat.GAME_BOY)

        dialog.proceed {}

        assertEquals(11, dialog.view().revealedCharacters)
        assertTrue(dialog.view().isPageComplete)
    }

    @Test
    fun proceedingACompletePageShowsTheNextOne() {
        val dialog = Dialog("One\n\nTwo", DialogFormat.GAME_BOY)

        dialog.proceed {}
        dialog.proceed {}

        assertEquals("Two", dialog.view().page)
        assertFalse(dialog.view().hasMorePages)
    }

    @Test
    fun announcesThatMorePagesFollow() {
        assertTrue(Dialog("One\n\nTwo", DialogFormat.GAME_BOY).view().hasMorePages)
    }

    @Test
    fun aLongTextIsShownTwoLinesAtATime() {
        val dialog = Dialog("Other people have offices up there. Something to do with movies... a cinema?", DialogFormat.GAME_BOY)

        assertEquals("Other people have\noffices up there.", dialog.view().page)
        assertEquals(2, dialog.view().lines)
        assertTrue(dialog.view().hasMorePages)
    }

    @Test
    fun finishesAfterTheLastPage() {
        val dialog = Dialog("Only", DialogFormat.GAME_BOY)
        var finished = 0

        dialog.proceed { finished++ }
        assertEquals(0, finished)
        dialog.proceed { finished++ }

        assertEquals(1, finished)
    }
}
