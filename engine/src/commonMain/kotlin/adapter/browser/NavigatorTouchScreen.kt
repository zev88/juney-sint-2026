package com.github.zev88.juneygift.engine.adapter.browser

import com.github.zev88.juneygift.engine.adapter.compose.controls.TouchScreen

object NavigatorTouchScreen : TouchScreen {
    override fun isPresent() = navigator.maxTouchPoints > 0
}
