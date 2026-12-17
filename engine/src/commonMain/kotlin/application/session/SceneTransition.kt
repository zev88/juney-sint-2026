package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.application.world.Entrance
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class SceneTransition(
    private val entrance: Entrance,
    private val arrive: (Entrance) -> Unit,
    private val finish: () -> Unit,
) {
    private var elapsed = Duration.ZERO

    fun advance(time: Duration) {
        val before = elapsed
        elapsed += time
        if (before < FADE && elapsed >= FADE) arrive(entrance)
        if (elapsed >= FADE * 2) finish()
    }

    fun darkness(): Float {
        val fadedIn = if (elapsed < FADE) elapsed / FADE else 2 - elapsed / FADE
        return fadedIn.toFloat().coerceIn(0f, 1f)
    }

    private companion object {
        val FADE = 200.milliseconds
    }
}
