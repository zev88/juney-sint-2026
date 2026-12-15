package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Game

class KeyboardControls(private val game: Game) {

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
        Key.Z, Key.Spacebar, Key.Enter -> Button.Action
        else -> null
    }
}
