package com.github.zev88.juneygift.engine.application.text

import kotlin.test.Test
import kotlin.test.assertEquals

class TextWrapperTest {

    @Test
    fun breaksLinesBetweenWords() {
        assertEquals(listOf("Cars drive", "fast here."), TextWrapper(10).wrap("Cars drive fast here."))
    }

    @Test
    fun keepsExplicitLineBreaks() {
        assertEquals(listOf("One", "Two"), TextWrapper(20).wrap("One\nTwo"))
    }

    @Test
    fun aWordLongerThanTheLineGetsItsOwnLine() {
        assertEquals(listOf("Awesome", "Space"), TextWrapper(4).wrap("Awesome Space"))
    }
}
