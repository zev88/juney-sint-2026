package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import com.github.zev88.juneygift.engine.api.Facing
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterSpriteTest {
    private val juney = CharacterSprite(
        imagePath = "sprite.png",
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

    @Test
    fun standingFacingDownUsesTheSecondCell() {
        assertEquals(IntOffset(17, 0), juney.frameOffset(Facing.Down, walkFrame = 0))
    }

    @Test
    fun strideFramesSkipTheOnePixelSpacing() {
        assertEquals(IntOffset(0, 0), juney.frameOffset(Facing.Down, walkFrame = 1))
        assertEquals(IntOffset(34, 0), juney.frameOffset(Facing.Down, walkFrame = 2))
    }

    @Test
    fun sidewaysWalkingAlternatesStandingAndOneStride() {
        assertEquals(IntOffset(153, 0), juney.frameOffset(Facing.Right, walkFrame = 1))
        assertEquals(IntOffset(153, 0), juney.frameOffset(Facing.Right, walkFrame = 2))
    }
}
