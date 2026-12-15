package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.decodeToImageBitmap

class ImageLibrary(private val readFile: suspend (String) -> ByteArray) {
    private val images = mutableStateMapOf<String, ImageBitmap>()

    operator fun get(path: String): ImageBitmap? = images[path]

    suspend fun load(path: String, colorKey: ColorKey? = null) {
        if (path in images) return
        val decoded = readFile(path).decodeToImageBitmap()
        images[path] = colorKey?.let { decoded.keyedBy(it) } ?: decoded
    }

    suspend fun loadIfPresent(path: String) {
        try {
            load(path)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
        }
    }

    private fun ImageBitmap.keyedBy(colorKey: ColorKey): ImageBitmap {
        val pixels = IntArray(width * height).also { readPixels(it) }
        return imageOf(colorKey.applyTo(pixels), width, height)
    }

    private fun imageOf(pixels: IntArray, width: Int, height: Int): ImageBitmap {
        val image = ImageBitmap(width, height)
        val canvas = Canvas(image)
        val paint = Paint().apply { isAntiAlias = false }
        pixels.forEachIndexed { index, argb ->
            if (Color(argb).alpha > 0f) {
                paint.color = Color(argb)
                canvas.drawRect(Rect(Offset((index % width).toFloat(), (index / width).toFloat()), Size(1f, 1f)), paint)
            }
        }
        return image
    }
}
