package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

class ColorKey(transparentColor: Color) {
    private val keyArgb = transparentColor.toArgb()

    fun applyTo(pixels: IntArray): IntArray = IntArray(pixels.size) { index ->
        pixels[index].takeUnless { it == keyArgb } ?: TRANSPARENT
    }

    private companion object {
        val TRANSPARENT = Color.Transparent.toArgb()
    }
}
