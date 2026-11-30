package com.github.zev88.juneygift.game.application

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Step(private val origin: TilePosition, val destination: TilePosition) {
    private var elapsed = Duration.ZERO

    val isComplete get() = elapsed >= DURATION
    val progress: Float get() = (elapsed / DURATION).toFloat().coerceAtMost(1f)

    fun advance(time: Duration): Duration {
        elapsed += time
        return (elapsed - DURATION).coerceAtLeast(Duration.ZERO)
    }

    fun column(): Float = origin.column + (destination.column - origin.column) * progress

    fun row(): Float = origin.row + (destination.row - origin.row) * progress

    private companion object {
        val DURATION = 250.milliseconds
    }
}
