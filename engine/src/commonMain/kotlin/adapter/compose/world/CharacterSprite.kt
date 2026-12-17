package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.Facing

class CharacterSprite(
    val imagePath: String,
    val colorKey: ColorKey,
    private val frameSize: Int,
    private val spacing: Int,
    private val columns: Int,
    private val poses: Map<Facing, List<Int>>,
) {
    val frame = IntSize(frameSize, frameSize)

    fun withImage(path: String) = CharacterSprite(path, colorKey, frameSize, spacing, columns, poses)

    fun frameOffset(facing: Facing, walkFrame: Int): IntOffset {
        val sheetIndex = poses.getValue(facing)[walkFrame]
        val cell = frameSize + spacing
        return IntOffset(sheetIndex % columns * cell, sheetIndex / columns * cell)
    }
}
