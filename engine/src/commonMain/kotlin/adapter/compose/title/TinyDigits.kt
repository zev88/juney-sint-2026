package com.github.zev88.juneygift.engine.adapter.compose.title

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

object TinyDigits {
    const val WIDTH = 3
    const val HEIGHT = 5
    private const val SPACING = 1

    private val GLYPHS = mapOf(
        '0' to listOf("###", "#.#", "#.#", "#.#", "###"),
        '1' to listOf(".#.", "##.", ".#.", ".#.", "###"),
        '2' to listOf("###", "..#", "###", "#..", "###"),
        '3' to listOf("###", "..#", ".##", "..#", "###"),
        '4' to listOf("#.#", "#.#", "###", "..#", "..#"),
        '5' to listOf("###", "#..", "###", "..#", "###"),
        '6' to listOf("###", "#..", "###", "#.#", "###"),
        '7' to listOf("###", "..#", ".#.", ".#.", ".#."),
        '8' to listOf("###", "#.#", "###", "#.#", "###"),
        '9' to listOf("###", "#.#", "###", "..#", "###"),
    )

    fun widthOf(text: String) = text.length * (WIDTH + SPACING) - SPACING

    fun draw(canvas: DrawScope, text: String, left: Int, top: Int, scale: Int, color: Color) {
        text.forEachIndexed { index, digit ->
            val glyphLeft = left + index * (WIDTH + SPACING)
            GLYPHS[digit].orEmpty().forEachIndexed { row, pixels ->
                pixels.forEachIndexed { column, pixel ->
                    if (pixel == '#') canvas.dot(glyphLeft + column, top + row, scale, color)
                }
            }
        }
    }

    private fun DrawScope.dot(x: Int, y: Int, scale: Int, color: Color) =
        drawRect(color, Offset(x * scale.toFloat(), y * scale.toFloat()), Size(scale.toFloat(), scale.toFloat()))
}
