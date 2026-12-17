package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

object GuideArrow {
    private val PIXELS = listOf(
        "..#####..",
        "..#ooo#..",
        "..#ooo#..",
        "..#ooo#..",
        "###ooo###",
        "#ooooooo#",
        ".#ooooo#.",
        "..#ooo#..",
        "...#o#...",
        "....#....",
    )
    private val COLORS = mapOf('#' to Color.Black, 'o' to Color(0xFFF8C040))
    private val WIDTH = PIXELS.first().length
    private val BOB_TIME = 300.milliseconds
    private const val BOB_HEIGHT = 2

    fun draw(canvas: DrawScope, pointedAt: IntOffset, scale: Int, clock: Duration) {
        val bob = (clock / BOB_TIME).toInt() % 2 * BOB_HEIGHT
        val left = pointedAt.x - WIDTH / 2 * scale - scale / 2
        val top = pointedAt.y - (PIXELS.size + bob) * scale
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
