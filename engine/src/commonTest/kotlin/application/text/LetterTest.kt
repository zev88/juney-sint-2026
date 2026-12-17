package com.github.zev88.juneygift.engine.application.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LetterTest {
    private val letter = Letter("One\nTwo\n\nThree\nFour\n\nFive\nSix")
    private var read = 0

    @Test
    fun aPageHoldsTwoStanzas() {
        assertEquals(listOf("One", "Two", "", "Three", "Four"), letter.view().lines)
        assertTrue(letter.view().hasMorePages)
    }

    @Test
    fun turningShowsTheNextPage() {
        letter.turn { read++ }

        assertEquals(listOf("Five", "Six"), letter.view().lines)
        assertFalse(letter.view().hasMorePages)
        assertEquals(0, read)
    }

    @Test
    fun turningTheLastPageFinishesReading() {
        letter.turn { read++ }
        letter.turn { read++ }

        assertEquals(1, read)
    }
}
