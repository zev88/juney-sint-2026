package com.github.zev88.juneygift.engine.adapter.compose.controls

import kotlin.test.Test
import kotlin.test.assertEquals

class TouchSenseTest {
    @Test
    fun aPhoneHeldSidewaysShowsTheButtonsBeforeAnyTouch() {
        val phone = TouchSense { true }

        assertEquals(ControlsPlacement.BESIDE, phone.placementOn(width = 667, height = 320))
    }

    @Test
    fun aComputerShowsNoButtonsUntilAFingerTouchesTheScreen() {
        val computer = TouchSense { false }

        assertEquals(ControlsPlacement.HIDDEN, computer.placementOn(width = 1280, height = 800))
        computer.noticeTouch()
        assertEquals(ControlsPlacement.BESIDE, computer.placementOn(width = 1280, height = 800))
    }

    @Test
    fun anUprightScreenAlwaysShowsTheButtonsBelow() {
        assertEquals(ControlsPlacement.BELOW, TouchSense { false }.placementOn(width = 390, height = 844))
        assertEquals(ControlsPlacement.BELOW, TouchSense { true }.placementOn(width = 390, height = 844))
    }
}
