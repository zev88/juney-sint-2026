package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.ui.geometry.Offset
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Controllable
import kotlin.test.Test
import kotlin.test.assertEquals

class PadDirectionTest {
    @Test
    fun theFingerPointsTheWayFromTheCenter() {
        assertEquals(Button.Up, PadDirection.towards(Offset(3f, -40f)))
        assertEquals(Button.Down, PadDirection.towards(Offset(-5f, 30f)))
        assertEquals(Button.Left, PadDirection.towards(Offset(-50f, 12f)))
        assertEquals(Button.Right, PadDirection.towards(Offset(20f, -8f)))
    }

    @Test
    fun aFingerOutsideTheArrowsStillCounts() {
        assertEquals(Button.Right, PadDirection.towards(Offset(200f, 150f)))
    }

    @Test
    fun slidingTheFingerChangesTheDirection() {
        val presses = Recorder()
        val grip = PadGrip(presses, Button.Left)

        grip.slideTo(Button.Left)
        grip.slideTo(Button.Up)
        grip.letGo()

        assertEquals(listOf("press Left", "release Left", "press Up", "release Up"), presses.log)
    }

    private class Recorder : Controllable {
        val log = mutableListOf<String>()
        override fun press(button: Button) {
            log += "press $button"
        }
        override fun release(button: Button) {
            log += "release $button"
        }
    }
}
