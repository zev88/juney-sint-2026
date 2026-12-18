package com.github.zev88.juneygift.engine.api

import kotlin.time.Duration

interface Game : Controllable {
    fun tell(story: Story)
    fun resume(progress: Progress)
    fun advance(elapsed: Duration)
    fun view(): GameView
}
