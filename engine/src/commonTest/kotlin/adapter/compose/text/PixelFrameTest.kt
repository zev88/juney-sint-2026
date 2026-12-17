package com.github.zev88.juneygift.engine.adapter.compose.text

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PixelFrameTest {
    private val frame = PixelFrame(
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
        paper = Color.White,
    )
    private val width = 40
    private val height = 20

    @Test
    fun theOutermostCornerPixelsStayEmptyToRoundTheCorner() {
        assertFalse(frame.hasInkAt(0, 0, width, height))
        assertFalse(frame.hasInkAt(1, 0, width, height))
        assertFalse(frame.hasInkAt(0, 1, width, height))
        assertTrue(frame.hasInkAt(1, 1, width, height))
    }

    @Test
    fun allFourCornersMirrorEachOther() {
        val corners = listOf(
            frame.hasInkAt(1, 1, width, height),
            frame.hasInkAt(width - 2, 1, width, height),
            frame.hasInkAt(1, height - 2, width, height),
            frame.hasInkAt(width - 2, height - 2, width, height),
        )

        assertEquals(listOf(true, true, true, true), corners)
    }

    @Test
    fun theTopEdgeHasAThinOuterLineAndAThickInnerLine() {
        val column = width / 2
        val topEdge = (0..4).map { row -> frame.hasInkAt(column, row, width, height) }

        assertEquals(listOf(true, false, true, true, false), topEdge)
    }

    @Test
    fun theLeftEdgeHasTwoThinLines() {
        val row = height / 2
        val leftEdge = (0..4).map { column -> frame.hasInkAt(column, row, width, height) }

        assertEquals(listOf(true, false, true, false, false), leftEdge)
    }

    @Test
    fun theInsideIsLeftForTheText() {
        assertFalse(frame.hasInkAt(width / 2, height / 2, width, height))
    }
}
