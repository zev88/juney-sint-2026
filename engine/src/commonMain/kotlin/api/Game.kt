package com.github.zev88.juneygift.engine.api

import kotlin.time.Duration

interface Game {
    fun press(button: Button)
    fun release(button: Button)
    fun advance(elapsed: Duration)
    fun view(): GameView
}
