package com.github.zev88.juneygift.engine.application.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DialogFormatTest {

    @Test
    fun blankLinesStartANewPage() {
        assertEquals(listOf("First page.", "Second page."), DialogFormat(20, 2).pages("First page.\n\nSecond page."))
    }

    @Test
    fun wrapsWordsIntoTheColumns() {
        assertEquals(listOf("Cars drive\nfast here."), DialogFormat(10, 2).pages("Cars drive fast here."))
    }

    @Test
    fun linesBeyondThePageGoToTheNextPage() {
        assertEquals(
            listOf("Big glass\nwindows.", "Awesome Space\nmust be close"),
            DialogFormat(13, 2).pages("Big glass windows. Awesome Space must be close"),
        )
    }

    @Test
    fun explicitLineBreaksCountAsLines() {
        assertEquals(listOf("One\nTwo", "Three"), DialogFormat(20, 2).pages("One\nTwo\nThree"))
    }

    @Test
    fun noGameBoyPageHasMoreThanTwoLines() {
        val text = "The stairs up are closed off.\n\nOther people have offices up there. Something to do with movies... a cinema?"

        assertTrue(DialogFormat.GAME_BOY.pages(text).all { it.lines().size <= 2 })
    }
}
