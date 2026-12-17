package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.application.scene.Direction

class Controls {
    private val heldButtons = mutableSetOf<Button>()
    private val heldDirections = mutableListOf<Direction>()
    private var tappedDirection: Direction? = null

    fun press(button: Button): Boolean {
        if (!heldButtons.add(button)) return false
        button.direction()?.let { direction ->
            heldDirections.add(direction)
            tappedDirection = direction
        }
        return true
    }

    fun release(button: Button) {
        heldButtons.remove(button)
        button.direction()?.let(heldDirections::remove)
    }

    fun intendedDirection(): Direction? = heldDirections.lastOrNull() ?: tappedDirection

    fun forgetTaps() {
        tappedDirection = null
    }

    private fun Button.direction(): Direction? = when (this) {
        Button.Up -> Direction.Up
        Button.Down -> Direction.Down
        Button.Left -> Direction.Left
        Button.Right -> Direction.Right
        Button.Action, Button.Back, Button.Start, Button.Cancel -> null
    }
}
