package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.ui.input.key.*
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Controllable

class KeyboardControls(private val game: Controllable) {

    fun handle(event: KeyEvent): Boolean {
        val button = buttonFor(event.key) ?: return false
        when (event.type) {
            KeyEventType.KeyDown -> game.press(button)
            KeyEventType.KeyUp -> game.release(button)
            else -> return false
        }
        return true
    }

    private fun buttonFor(key: Key): Button? = when (key) {
        Key.DirectionUp, Key.W -> Button.Up
        Key.DirectionDown, Key.S -> Button.Down
        Key.DirectionLeft, Key.A -> Button.Left
        Key.DirectionRight, Key.D -> Button.Right
        Key.Z, Key.Spacebar -> Button.Action
        Key.Enter -> Button.Start
        Key.X, Key.Backspace -> Button.Back
        Key.Escape -> Button.Cancel
        else -> null
    }
}
