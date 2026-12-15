package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Button
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ControlsTest {
    private val controls = Controls()

    @Test
    fun theLatestHeldDirectionWins() {
        controls.press(Button.Up)
        controls.press(Button.Left)
        assertEquals(Direction.Left, controls.intendedDirection())

        controls.release(Button.Left)
        assertEquals(Direction.Up, controls.intendedDirection())
    }

    @Test
    fun aTapIsRememberedUntilItIsForgotten() {
        controls.press(Button.Right)
        controls.release(Button.Right)
        assertEquals(Direction.Right, controls.intendedDirection())

        controls.forgetTaps()
        assertNull(controls.intendedDirection())
    }

    @Test
    fun holdingAButtonIsNotANewPress() {
        assertTrue(controls.press(Button.Action))
        assertFalse(controls.press(Button.Action))

        controls.release(Button.Action)
        assertTrue(controls.press(Button.Action))
    }

    @Test
    fun theActionButtonIsNotADirection() {
        controls.press(Button.Action)

        assertNull(controls.intendedDirection())
    }
}
