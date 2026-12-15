package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.toArgb
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorKeyTest {
    private val orange = Color(0xFFFF7F27)
    private val black = Color(0xFF000001)

    @Test
    fun aDrawnImageCanBeReadBack() {
        val image = twoPixelImage(orange, black)

        assertEquals(listOf(orange.toArgb(), black.toArgb()), pixelsOf(image))
    }

    @Test
    fun theKeyColorBecomesTransparentAndTheRestIsKept() {
        val keyed = ColorKey(orange).applyTo(twoPixelImage(orange, black))

        assertEquals(listOf(Color.Transparent.toArgb(), black.toArgb()), pixelsOf(keyed))
    }

    @OptIn(ExperimentalEncodingApi::class, ExperimentalResourceApi::class)
    @Test
    fun worksOnImagesDecodedFromPng() {
        val decoded = Base64.decode(ORANGE_AND_BLACK_PNG).decodeToImageBitmap()

        val keyed = ColorKey(orange).applyTo(decoded)

        assertEquals(listOf(Color.Transparent.toArgb(), black.toArgb()), pixelsOf(keyed))
    }

    private fun twoPixelImage(left: Color, right: Color): ImageBitmap {
        val image = ImageBitmap(2, 1)
        val canvas = Canvas(image)
        val paint = Paint().apply { isAntiAlias = false }
        paint.color = left
        canvas.drawRect(Rect(Offset(0f, 0f), Size(1f, 1f)), paint)
        paint.color = right
        canvas.drawRect(Rect(Offset(1f, 0f), Size(1f, 1f)), paint)
        return image
    }

    private fun pixelsOf(image: ImageBitmap): List<Int> {
        val pixels = IntArray(image.width * image.height)
        image.readPixels(pixels)
        return pixels.toList()
    }

    private companion object {
        const val ORANGE_AND_BLACK_PNG =
            "iVBORw0KGgoAAAANSUhEUgAAAAIAAAABCAYAAAD0In+KAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAAAARSURBVBhXY/hfr/6fgYHxPwASYAOllRJGxAAAAABJRU5ErkJggg=="
    }
}
