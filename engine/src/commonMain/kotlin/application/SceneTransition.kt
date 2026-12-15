package com.github.zev88.juneygift.engine.application

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class SceneTransition(private val entrance: Entrance) {
    private var elapsed = Duration.ZERO

    val isFinished get() = elapsed >= FADE * 2

    fun advance(time: Duration): Entrance? {
        val wasDark = elapsed >= FADE
        elapsed += time
        return entrance.takeIf { !wasDark && elapsed >= FADE }
    }

    fun darkness(): Float {
        val fadedIn = if (elapsed < FADE) elapsed / FADE else 2 - elapsed / FADE
        return fadedIn.toFloat().coerceIn(0f, 1f)
    }

    private companion object {
        val FADE = 200.milliseconds
    }
}
