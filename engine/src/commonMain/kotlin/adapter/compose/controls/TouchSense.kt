package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class TouchSense(touchScreen: TouchScreen) {
    private var fingersExpected by mutableStateOf(touchScreen.isPresent())

    fun noticeTouch() {
        fingersExpected = true
    }

    fun placementOn(width: Int, height: Int): ControlsPlacement = when {
        height > width -> ControlsPlacement.BELOW
        fingersExpected -> ControlsPlacement.BESIDE
        else -> ControlsPlacement.HIDDEN
    }
}
