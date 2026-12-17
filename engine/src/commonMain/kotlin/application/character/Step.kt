package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.application.scene.CellPosition
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Step(private val origin: CellPosition, val destination: CellPosition, val lengthInPixels: Int) {
    private val duration = DURATION_PER_PIXEL * lengthInPixels
    private var elapsed = Duration.ZERO

    val isComplete get() = elapsed >= duration
    val progress: Float get() = (elapsed / duration).toFloat().coerceAtMost(1f)

    fun advance(time: Duration): Duration {
        elapsed += time
        return (elapsed - duration).coerceAtLeast(Duration.ZERO)
    }

    fun column(): Float = origin.column + (destination.column - origin.column) * progress

    fun row(): Float = origin.row + (destination.row - origin.row) * progress

    fun pixelsCovered(): Float = lengthInPixels * progress

    private companion object {
        val DURATION_PER_PIXEL = 250.milliseconds / 16
    }
}
