package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.GameView
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds

@Composable
fun GameScreen(game: Game, images: ImageLibrary, style: GameStyle) {
    val view by rememberRunningGame(game)
    val keyboard = remember(game) { KeyboardControls(game) }
    val painter = remember(images, style) { WorldPainter(images, style.playerSprite) }
    val focus = remember { FocusRequester() }
    var touchDetected by remember { mutableStateOf(false) }

    LaunchedEffect(view.scene.tilesets) { view.scene.tilesets.forEach { images.load(it.imagePath) } }
    LaunchedEffect(view.scene.npcSprites) {
        view.scene.npcSprites.forEach { images.load(it, style.playerSprite.colorKey) }
    }
    LaunchedEffect(style) {
        focus.requestFocus()
        images.load(style.playerSprite.imagePath, style.playerSprite.colorKey)
        images.loadIfPresent(style.dialogFont.imagePath)
    }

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
                GameWorld(view, painter, images, style, Modifier.weight(1f).fillMaxWidth())
                TouchControls(game, Modifier.fillMaxWidth())
            }
            touchDetected -> TouchControlsBeside(game, Modifier.fillMaxSize()) { screen ->
                GameWorld(view, painter, images, style, screen)
            }
            else -> GameWorld(view, painter, images, style, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun GameWorld(view: GameView, painter: WorldPainter, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    BoxWithConstraints(modifier.clipToBounds()) {
        val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
        val scale = Camera.scaleFor(viewport, view.scene.characterSize)
        Canvas(Modifier.fillMaxSize()) {
            painter.paint(this, view, Camera(viewport, view.scene, scale, view.player))
            if (view.darkness > 0f) drawRect(Color.Black, alpha = view.darkness)
        }
        view.dialog?.let { DialogBox(it, scale, images, style, Modifier.align(Alignment.BottomCenter)) }
    }
}

@Composable
private fun rememberRunningGame(game: Game): State<GameView> {
    val view = remember(game) { mutableStateOf(game.view()) }
    LaunchedEffect(game) {
        var previousFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                game.advance((frame - previousFrame).nanoseconds.coerceAtMost(LONGEST_FRAME))
                previousFrame = frame
                view.value = game.view()
            }
        }
    }
    return view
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
