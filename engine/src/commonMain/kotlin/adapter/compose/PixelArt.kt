package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

class PixelArt(private val rows: List<String>, private val colors: Map<Char, Color>) {
    val width = rows.first().length
    val height = rows.size

    fun draw(canvas: DrawScope, left: Int, top: Int, scale: Int) {
        rows.forEachIndexed { row, line ->
            line.forEachIndexed { column, pixel ->
                colors[pixel]?.let { color ->
                    canvas.drawRect(
                        color,
                        Offset(((left + column) * scale).toFloat(), ((top + row) * scale).toFloat()),
                        Size(scale.toFloat(), scale.toFloat()),
                    )
                }
            }
        }
    }
}
