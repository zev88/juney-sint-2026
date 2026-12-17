package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset

object AlertMark {
    private val PIXELS = listOf(
        ".#####.",
        "#oo#oo#",
        "#oo#oo#",
        "#oo#oo#",
        "#ooooo#",
        "#oo#oo#",
        ".##o##.",
        "...#...",
    )
    private val COLORS = mapOf('#' to Color.Black, 'o' to Color.White)
    private val WIDTH = PIXELS.first().length
    private const val GAP = 1

    fun draw(canvas: DrawScope, figureTopLeft: IntOffset, figureWidth: Int, scale: Int) {
        val left = figureTopLeft.x + (figureWidth - WIDTH) / 2 * scale
        val top = figureTopLeft.y - (PIXELS.size + GAP) * scale
        PIXELS.forEachIndexed { row, line ->
            line.forEachIndexed { column, pixel ->
                COLORS[pixel]?.let { color ->
                    canvas.drawRect(
                        color,
                        Offset((left + column * scale).toFloat(), (top + row * scale).toFloat()),
                        Size(scale.toFloat(), scale.toFloat()),
                    )
                }
            }
        }
    }
}
