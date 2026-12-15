package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

class BitmapFont(
    val imagePath: String,
    private val rows: List<String>,
    val glyphSize: Int,
    private val spacing: Int,
) {
    fun drawLine(canvas: DrawScope, image: ImageBitmap, line: String, origin: IntOffset, scale: Int) {
        val glyphOnScreen = glyphSize * scale
        line.forEachIndexed { column, character ->
            val glyph = glyphOffset(character) ?: return@forEachIndexed
            canvas.drawImage(
                image = image,
                srcOffset = glyph,
                srcSize = IntSize(glyphSize, glyphSize),
                dstOffset = IntOffset(origin.x + column * glyphOnScreen, origin.y),
                dstSize = IntSize(glyphOnScreen, glyphOnScreen),
                filterQuality = FilterQuality.None,
            )
        }
    }

    private fun glyphOffset(character: Char): IntOffset? {
        val cell = glyphSize + spacing
        rows.forEachIndexed { row, characters ->
            val column = characters.indexOf(character)
            if (column >= 0) return IntOffset(column * cell, row * cell)
        }
        return null
    }

    companion object {
        const val UNUSED_CELL = '\u0000'
    }
}
