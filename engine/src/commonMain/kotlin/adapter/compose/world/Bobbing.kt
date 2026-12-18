package com.github.zev88.juneygift.engine.adapter.compose.world

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

object Bobbing {
    private val BOB_TIME = 300.milliseconds
    private const val BOB_HEIGHT = 2

    fun lift(clock: Duration, scale: Int) = (clock / BOB_TIME).toInt() % 2 * BOB_HEIGHT * scale
}
