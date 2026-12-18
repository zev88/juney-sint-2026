package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.compose.letter.LetterPicture
import com.github.zev88.juneygift.engine.adapter.compose.text.DialogBox
import com.github.zev88.juneygift.engine.api.GameView

@Composable
internal fun GameWorld(view: GameView, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    val painter = remember(images, style) { WorldPainter(images, style.playerSprite, style.alert, style.giftMark) }

    LaunchedEffect(view.scene.tilesets) { view.scene.tilesets.forEach { images.load(it.imagePath) } }
    LaunchedEffect(view.scene.npcSprites) {
        view.scene.npcSprites.forEach { images.load(it, style.playerSprite.colorKey) }
    }
    LaunchedEffect(style) {
        images.load(style.playerSprite.imagePath, style.playerSprite.colorKey)
        images.load(style.alert.imagePath, style.alert.colorKey)
        images.load(style.giftMark.imagePath, style.giftMark.colorKey)
        images.loadIfPresent(style.dialogFont.imagePath)
    }

    BoxWithConstraints(modifier.clipToBounds()) {
        val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
        val scale = Camera.scaleFor(viewport, view.scene.characterSize)
        Canvas(Modifier.fillMaxSize()) {
            painter.paint(this, view, Camera(viewport, view.scene, scale, view.player))
            if (view.darkness > 0f) drawRect(Color.Black, alpha = view.darkness)
        }
        view.dialog?.let { DialogBox(it, scale, images, style, Modifier.align(Alignment.BottomCenter)) }
        view.letter?.let { LetterPicture(it, images, style, Modifier.fillMaxSize()) }
    }
}
