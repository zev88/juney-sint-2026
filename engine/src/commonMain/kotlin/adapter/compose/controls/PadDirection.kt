package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.ui.geometry.Offset
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Controllable

object PadDirection {
    private val ARROWS = mapOf(
        Button.Up to Offset(0f, -1f),
        Button.Down to Offset(0f, 1f),
        Button.Left to Offset(-1f, 0f),
        Button.Right to Offset(1f, 0f),
    )

    fun towards(fromCenter: Offset): Button =
        ARROWS.maxBy { [_, arrow] -> arrow.x * fromCenter.x + arrow.y * fromCenter.y }.key
}

class PadGrip(private val controls: Controllable, private var held: Button) {
    init {
        controls.press(held)
    }

    fun slideTo(direction: Button) {
        if (direction == held) return
        controls.release(held)
        held = direction
        controls.press(held)
    }

    fun letGo() = controls.release(held)
}
