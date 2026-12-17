package com.github.zev88.juneygift.engine.adapter.compose.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import com.github.zev88.juneygift.engine.api.Controllable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds

@Composable
fun ControlledScreen(controls: Controllable, screen: @Composable (Modifier) -> Unit) {
    val keyboard = remember(controls) { KeyboardControls(controls) }
    val focus = remember { FocusRequester() }
    var touchDetected by remember { mutableStateOf(false) }

    LaunchedEffect(controls) { focus.requestFocus() }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onFirstTouch { touchDetected = true }
            .onKeyEvent(keyboard::handle)
            .focusRequester(focus)
            .focusable(),
    ) {
        val isPortrait = constraints.maxHeight > constraints.maxWidth
        when {
            isPortrait -> Column(Modifier.fillMaxSize()) {
                screen(Modifier.weight(1f).fillMaxWidth())
                TouchControls(controls, Modifier.fillMaxWidth())
            }
            touchDetected -> TouchControlsBeside(controls, Modifier.fillMaxSize(), screen)
            else -> screen(Modifier.fillMaxSize())
        }
    }
}

@Composable
fun <View> rememberRunning(key: Any, advance: (Duration) -> Unit, view: () -> View): State<View> {
    val state = remember(key) { mutableStateOf(view()) }
    LaunchedEffect(key) {
        var previousFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                advance((frame - previousFrame).nanoseconds.coerceAtMost(LONGEST_FRAME))
                previousFrame = frame
                state.value = view()
            }
        }
    }
    return state
}

private fun Modifier.onFirstTouch(onTouch: () -> Unit) = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.any { it.type == PointerType.Touch }) onTouch()
        }
    }
}

private val LONGEST_FRAME = 100.milliseconds
