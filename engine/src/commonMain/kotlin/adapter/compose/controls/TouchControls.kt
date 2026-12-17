package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Controllable

@Composable
fun TouchControls(game: Controllable, modifier: Modifier) {
    Column(
        modifier.background(PANEL_COLOR).padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DirectionPad(game)
            FaceButtons(game)
        }
        StartButton(game)
    }
}

@Composable
fun TouchControlsBeside(game: Controllable, modifier: Modifier, screen: @Composable (Modifier) -> Unit) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        SidePanel {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DirectionPad(game)
                Spacer(Modifier.size(START_BUTTON_GAP))
                StartButton(game)
            }
        }
        screen(Modifier.weight(1f).fillMaxHeight())
        SidePanel { FaceButtons(game) }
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
private fun DirectionPad(game: Controllable) {
    Column(Modifier.steers(game).padding(PAD_REACH), horizontalAlignment = Alignment.CenterHorizontally) {
        PadKey(rotationDegrees = 0f)
        Row {
            PadKey(rotationDegrees = 270f)
            Spacer(Modifier.size(PAD_KEY_SIZE).background(PAD_COLOR))
            PadKey(rotationDegrees = 90f)
        }
        PadKey(rotationDegrees = 180f)
    }
}

@Composable
private fun PadKey(rotationDegrees: Float) {
    Box(
        Modifier
            .size(PAD_KEY_SIZE)
            .background(PAD_COLOR, RoundedCornerShape(4.dp)),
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
private fun FaceButtons(game: Controllable) {
    Row {
        FaceButton(game, Button.Back, "B", B_BUTTON_COLOR, Modifier.padding(top = FACE_BUTTON_STAGGER))
        Spacer(Modifier.size(FACE_BUTTON_GAP))
        FaceButton(game, Button.Action, "A", A_BUTTON_COLOR, Modifier.padding(bottom = FACE_BUTTON_STAGGER))
    }
}

@Composable
private fun StartButton(game: Controllable) {
    Box(
        Modifier
            .size(START_BUTTON_WIDTH, START_BUTTON_HEIGHT)
            .background(PAD_COLOR, RoundedCornerShape(START_BUTTON_HEIGHT / 2))
            .holdsDown(game, Button.Start),
        contentAlignment = Alignment.Center,
    ) {
        BasicText("START", style = TextStyle(color = PAD_ARROW_COLOR, fontSize = 11.sp))
    }
}

@Composable
private fun FaceButton(game: Controllable, button: Button, label: String, color: Color, modifier: Modifier) {
    Box(
        modifier
            .size(FACE_BUTTON_SIZE)
            .background(color, CircleShape)
            .holdsDown(game, button),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = TextStyle(color = Color.White, fontSize = 22.sp))
    }
}

private fun Modifier.steers(game: Controllable) = pointerInput(game) {
    awaitEachGesture {
        val down = awaitFirstDown().also { it.consume() }
        val center = Offset(size.width / 2f, size.height / 2f)
        val grip = PadGrip(game, PadDirection.towards(down.position - center))
        var finger = down
        while (finger.pressed) {
            finger = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
            finger.consume()
            grip.slideTo(PadDirection.towards(finger.position - center))
        }
        grip.letGo()
    }
}

private fun Modifier.holdsDown(game: Controllable, button: Button) = pointerInput(game, button) {
    awaitEachGesture {
        awaitFirstDown().consume()
        game.press(button)
        waitForUpOrCancellation()
        game.release(button)
    }
}

private val SIDE_PANEL_PADDING = 20.dp
private val PAD_KEY_SIZE = 56.dp
private val PAD_REACH = 16.dp
private val ARROW_SIZE = 16.dp
private val FACE_BUTTON_SIZE = 60.dp
private val START_BUTTON_WIDTH = 64.dp
private val START_BUTTON_HEIGHT = 22.dp
private val START_BUTTON_GAP = 24.dp
private val FACE_BUTTON_GAP = 8.dp
private val FACE_BUTTON_STAGGER = 24.dp
private val PANEL_COLOR = Color(0xFF1E1E24)
private val PAD_COLOR = Color(0xFF3A3A44)
private val PAD_ARROW_COLOR = Color(0xFF9A9AA8)
private val A_BUTTON_COLOR = Color(0xFFA0305A)
private val B_BUTTON_COLOR = Color(0xFF3A5AA0)
