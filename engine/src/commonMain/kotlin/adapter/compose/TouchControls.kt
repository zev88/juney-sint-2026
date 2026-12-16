package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Game

@Composable
fun TouchControls(game: Game, modifier: Modifier = Modifier) {
    Row(
        modifier.background(PANEL_COLOR).padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DirectionPad(game)
        ActionButton(game)
    }
}

@Composable
fun TouchControlsBeside(game: Game, modifier: Modifier = Modifier, screen: @Composable (Modifier) -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        SidePanel { DirectionPad(game) }
        screen(Modifier.weight(1f).fillMaxHeight())
        SidePanel { ActionButton(game) }
    }
}

@Composable
private fun SidePanel(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxHeight().background(PANEL_COLOR).padding(horizontal = SIDE_PANEL_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun DirectionPad(game: Game) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PadKey(game, Button.Up, rotationDegrees = 0f)
        Row {
            PadKey(game, Button.Left, rotationDegrees = 270f)
            Spacer(Modifier.size(PAD_KEY_SIZE).background(PAD_COLOR))
            PadKey(game, Button.Right, rotationDegrees = 90f)
        }
        PadKey(game, Button.Down, rotationDegrees = 180f)
    }
}

@Composable
private fun PadKey(game: Game, button: Button, rotationDegrees: Float) {
    Box(
        Modifier
            .size(PAD_KEY_SIZE)
            .background(PAD_COLOR, RoundedCornerShape(4.dp))
            .holdsDown(game, button),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(ARROW_SIZE)) {
            val upwardArrow = Path().apply {
                moveTo(size.width / 2, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            rotate(rotationDegrees) { drawPath(upwardArrow, PAD_ARROW_COLOR) }
        }
    }
}

@Composable
private fun ActionButton(game: Game) {
    Box(
        Modifier
            .size(ACTION_BUTTON_SIZE)
            .background(ACTION_COLOR, CircleShape)
            .holdsDown(game, Button.Action),
        contentAlignment = Alignment.Center,
    ) {
        BasicText("A", style = TextStyle(color = Color.White, fontSize = 24.sp))
    }
}

private fun Modifier.holdsDown(game: Game, button: Button) = pointerInput(game, button) {
    awaitEachGesture {
        awaitFirstDown().consume()
        game.press(button)
        waitForUpOrCancellation()
        game.release(button)
    }
}

private val SIDE_PANEL_PADDING = 20.dp
private val PAD_KEY_SIZE = 56.dp
private val ARROW_SIZE = 16.dp
private val ACTION_BUTTON_SIZE = 76.dp
private val PANEL_COLOR = Color(0xFF1E1E24)
private val PAD_COLOR = Color(0xFF3A3A44)
private val PAD_ARROW_COLOR = Color(0xFF9A9AA8)
private val ACTION_COLOR = Color(0xFFA0305A)
