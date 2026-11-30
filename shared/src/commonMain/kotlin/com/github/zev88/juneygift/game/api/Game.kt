package com.github.zev88.juneygift.game.api

import kotlin.time.Duration

interface Game {
    fun press(button: Button)
    fun release(button: Button)
    fun advance(elapsed: Duration)
    fun view(): GameView
}
