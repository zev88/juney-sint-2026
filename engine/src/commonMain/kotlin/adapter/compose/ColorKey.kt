package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.toArgb

class ColorKey(private val transparentColor: Color) {

    fun applyTo(image: ImageBitmap): ImageBitmap {
        val pixels = IntArray(image.width * image.height)
        image.readPixels(pixels)
        val keyed = ImageBitmap(image.width, image.height)
        val canvas = Canvas(keyed)
        val paint = Paint().apply { isAntiAlias = false }
        val transparentArgb = transparentColor.toArgb()
        pixels.forEachIndexed { index, argb ->
            if (argb != transparentArgb) {
                paint.color = Color(argb)
                canvas.drawRect(pixelAt(index % image.width, index / image.width), paint)
            }
        }
        return keyed
    }

    private fun pixelAt(x: Int, y: Int) = Rect(Offset(x.toFloat(), y.toFloat()), Size(1f, 1f))
}
