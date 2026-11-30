package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.min

class PixelFrame(
    private val corner: List<String>,
    private val topEdge: String,
    private val leftEdge: String,
    private val ink: Color,
    private val paper: Color,
) {
    val thickness = corner.size

    fun draw(canvas: DrawScope, scale: Int) {
        val width = (canvas.size.width / scale).toInt()
        val height = (canvas.size.height / scale).toInt()
        val pixel = Size(scale.toFloat(), scale.toFloat())
        canvas.drawRect(paper, Offset(scale.toFloat(), scale.toFloat()), Size((width - 2f) * scale, (height - 2f) * scale))
        for (y in 0..<height) {
            for (x in 0..<width) {
                if (hasInkAt(x, y, width, height)) {
                    canvas.drawRect(ink, Offset(x * scale.toFloat(), y * scale.toFloat()), pixel)
                }
            }
        }
    }

    fun hasInkAt(x: Int, y: Int, width: Int, height: Int): Boolean {
        val fromSide = min(x, width - 1 - x)
        val fromTopOrBottom = min(y, height - 1 - y)
        return when {
            fromSide < thickness && fromTopOrBottom < thickness -> corner[fromTopOrBottom][fromSide] == INK
            fromTopOrBottom < thickness -> topEdge[fromTopOrBottom] == INK
            fromSide < thickness -> leftEdge[fromSide] == INK
            else -> false
        }
    }

    companion object {
        private const val INK = '#'

        val Dialog = PixelFrame(
            corner = listOf(
                "..###",
                ".#...",
                "#..##",
                "#.###",
                "#.##.",
            ),
            topEdge = "#.##.",
            leftEdge = "#.#..",
            ink = Color.Black,
            paper = Color(0xFFF8F8F8),
        )
    }
}
