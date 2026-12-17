package com.github.zev88.juneygift.engine.api

interface Controllable {
    fun press(button: Button)
    fun release(button: Button)
}
