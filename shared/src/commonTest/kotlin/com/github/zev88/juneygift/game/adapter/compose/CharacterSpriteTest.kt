package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.unit.IntOffset
import com.github.zev88.juneygift.game.api.Facing
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterSpriteTest {
    private val juney = CharacterSprite.Juney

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
