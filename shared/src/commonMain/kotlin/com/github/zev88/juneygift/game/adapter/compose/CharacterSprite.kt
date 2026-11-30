package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.game.api.Facing

class CharacterSprite(
    val imagePath: String,
    val colorKey: ColorKey?,
    private val frameSize: Int,
    private val spacing: Int,
    private val columns: Int,
    private val poses: Map<Facing, List<Int>>,
) {
    val frame = IntSize(frameSize, frameSize)

    fun frameOffset(facing: Facing, walkFrame: Int): IntOffset {
        val sheetIndex = poses.getValue(facing)[walkFrame]
        val cell = frameSize + spacing
        return IntOffset(sheetIndex % columns * cell, sheetIndex / columns * cell)
    }

    companion object {
        val Juney = CharacterSprite(
            imagePath = "files/sprites/juney.png",
            colorKey = ColorKey(Color(0xFFFF7F27)),
            frameSize = 16,
            spacing = 1,
            columns = 10,
            poses = mapOf(
                Facing.Down to listOf(1, 0, 2),
                Facing.Up to listOf(4, 3, 5),
                Facing.Left to listOf(6, 7, 7),
                Facing.Right to listOf(8, 9, 9),
            ),
        )
    }
}
