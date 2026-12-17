package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorKeyTest {
    private val orange = Color(0xFFFF7F27).toArgb()
    private val black = Color(0xFF000001).toArgb()
    private val transparent = Color.Transparent.toArgb()

    @Test
    fun theKeyColorBecomesTransparentAndTheRestIsKept() {
        val keyed = ColorKey(Color(0xFFFF7F27)).applyTo(intArrayOf(orange, black, orange))

        assertEquals(listOf(transparent, black, transparent), keyed.toList())
    }

    @Test
    fun aColorCloseToTheKeyIsKept() {
        val almostOrange = Color(0xFFFF7F28).toArgb()

        val keyed = ColorKey(Color(0xFFFF7F27)).applyTo(intArrayOf(almostOrange))

        assertEquals(listOf(almostOrange), keyed.toList())
    }
}
