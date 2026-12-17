package com.github.zev88.juneygift.engine.adapter.compose.text

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.api.DialogView

@Composable
fun DialogBox(dialog: DialogView, scale: Int, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    val pixel = with(LocalDensity.current) { scale.toDp() }
    val font = style.dialogFont
    val fontImage = images[font.imagePath]
    FramedBox(scale, style.dialogFrame, modifier) {
        Box(
            Modifier.size(
                width = pixel * (dialog.columns * font.glyphSize),
                height = pixel * (dialog.lines * font.glyphSize * LINE_HEIGHT_IN_GLYPHS),
            ),
        ) {
            if (fontImage != null) {
                BitmapDialogText(dialog, font, fontImage, scale)
            } else {
                PlainDialogText(dialog, scale)
            }
        }
        if (dialog.isPageComplete && dialog.hasMorePages) {
            NextPageArrow(Modifier.align(Alignment.BottomEnd).size(pixel * ARROW_SIZE))
        }
    }
}

@Composable
fun FramedBox(scale: Int, frame: PixelFrame, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val pixel = with(LocalDensity.current) { scale.toDp() }
    Box(
        modifier
            .padding(pixel * MARGIN)
            .drawBehind { frame.draw(this, scale) }
            .padding(pixel * (frame.thickness + TEXT_INSET)),
        content = content,
    )
}

@Composable
private fun BitmapDialogText(dialog: DialogView, font: BitmapFont, image: ImageBitmap, scale: Int) {
    val lineHeight = font.glyphSize * scale * LINE_HEIGHT_IN_GLYPHS
    Canvas(Modifier.fillMaxSize()) {
        var charactersLeft = dialog.revealedCharacters
        dialog.page.lines().forEachIndexed { row, line ->
            val visiblePart = line.take(charactersLeft.coerceAtLeast(0))
            font.drawLine(this, image, visiblePart, IntOffset(0, row * lineHeight), scale, BitmapFont.OWN_INK)
            charactersLeft -= line.length + 1
        }
    }
}

@Composable
private fun PlainDialogText(dialog: DialogView, scale: Int) {
    val style = with(LocalDensity.current) {
        TextStyle(
            color = Color.Black,
            fontFamily = FontFamily.Monospace,
            fontSize = (PLAIN_FONT_SIZE * scale).toSp(),
            lineHeight = (PLAIN_LINE_HEIGHT * scale).toSp(),
        )
    }
    BasicText(dialog.page.take(dialog.revealedCharacters), style = style)
}

@Composable
private fun NextPageArrow(modifier: Modifier) {
    Canvas(modifier) {
        val arrow = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width / 2, size.height)
            close()
        }
        drawPath(arrow, Color.Black)
    }
}

private const val LINE_HEIGHT_IN_GLYPHS = 2
private const val PLAIN_FONT_SIZE = 8
private const val PLAIN_LINE_HEIGHT = 12
private const val MARGIN = 4
private const val TEXT_INSET = 3
private const val ARROW_SIZE = 6
