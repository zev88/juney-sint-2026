package com.github.zev88.juneygift.engine.adapter.compose.title

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix

class TitleStyle(
    val logo: String,
    val sky: Color,
    val horizon: List<Color>,
    val ground: Color,
    val stars: List<Pair<Int, Int>>,
) {
    val lightInk = inkOf(WHITE)

    val lightShape = ColorFilter.tint(Color.White)

    private fun inkOf(level: Float) = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0f, 0f, 0f, 0f, level,
                0f, 0f, 0f, 0f, level,
                0f, 0f, 0f, 0f, level,
                -PAPER_TO_CLEAR, 0f, 0f, 0f, PAPER_TO_CLEAR * PAPER_LEVEL,
            ),
        ),
    )

    private companion object {
        const val WHITE = 255f
        const val PAPER_LEVEL = 248f
        const val PAPER_TO_CLEAR = 255f / PAPER_LEVEL
    }
}
