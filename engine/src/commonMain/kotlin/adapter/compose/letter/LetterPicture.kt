package com.github.zev88.juneygift.engine.adapter.compose.letter

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.compose.PixelArt
import com.github.zev88.juneygift.engine.adapter.compose.VirtualScreen
import com.github.zev88.juneygift.engine.adapter.compose.VirtualScreenSize.HEIGHT
import com.github.zev88.juneygift.engine.adapter.compose.VirtualScreenSize.WIDTH
import com.github.zev88.juneygift.engine.adapter.compose.text.BitmapFont
import com.github.zev88.juneygift.engine.api.LetterView

@Composable
internal fun LetterPicture(view: LetterView, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    val fontImage = images[style.dialogFont.imagePath] ?: return
    VirtualScreen(modifier.background(Color.Black)) { scale -> Stationery(style, fontImage).draw(this, view, scale) }
}

private class Stationery(style: GameStyle, private val fontImage: ImageBitmap) {
    private val colors = style.letter
    private val font = style.dialogFont
    private val cookie = PixelArt(listOf(".#.", "###", ".#."), mapOf('#' to colors.cookie))
    private val more = PixelArt(listOf("#####", ".###.", "..#.."), mapOf('#' to colors.border))

    fun draw(canvas: DrawScope, view: LetterView, scale: Int) {
        drawPaper(canvas, scale)
        colors.mitre.draw(canvas, (WIDTH - colors.mitre.width) / 2, MITRE_TOP, scale)
        COOKIE_SPOTS.forEach { (left, top) -> cookie.draw(canvas, left, top, scale) }
        view.lines.forEachIndexed { row, line ->
            val left = (WIDTH - line.length * font.glyphSize) / 2
            font.drawLine(canvas, fontImage, line, IntOffset(left * scale, (TEXT_TOP + row * LINE_HEIGHT) * scale), scale, BitmapFont.INK_WITHOUT_PAPER)
        }
        if (view.hasMorePages) more.draw(canvas, (WIDTH - more.width) / 2, MORE_TOP, scale)
    }

    private fun drawPaper(canvas: DrawScope, scale: Int) {
        canvas.drawRect(colors.border)
        canvas.drawRect(colors.paper, offset(MARGIN, MARGIN, scale), size(WIDTH - 2 * MARGIN, HEIGHT - 2 * MARGIN, scale))
        (0..<WIDTH step TRIM_STEP).forEach { x ->
            canvas.drawRect(colors.trim, offset(x + 3, 2, scale), size(2, 2, scale))
            canvas.drawRect(colors.trim, offset(x + 3, HEIGHT - 4, scale), size(2, 2, scale))
        }
        (0..<HEIGHT step TRIM_STEP).forEach { y ->
            canvas.drawRect(colors.trim, offset(2, y + 3, scale), size(2, 2, scale))
            canvas.drawRect(colors.trim, offset(WIDTH - 4, y + 3, scale), size(2, 2, scale))
        }
    }

    private fun offset(x: Int, y: Int, scale: Int) = Offset((x * scale).toFloat(), (y * scale).toFloat())

    private fun size(width: Int, height: Int, scale: Int) = Size((width * scale).toFloat(), (height * scale).toFloat())

    private companion object {
        const val MARGIN = 6
        const val TRIM_STEP = 8
        const val MITRE_TOP = 10
        const val TEXT_TOP = 30
        const val LINE_HEIGHT = 16
        const val MORE_TOP = 124
        val COOKIE_SPOTS = listOf(12 to 12, 145 to 12, 12 to 129, 145 to 129, 30 to 16, 127 to 16)
    }
}
