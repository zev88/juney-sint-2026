package com.github.zev88.juneygift.engine.adapter.compose.title

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.compose.text.BitmapFont
import com.github.zev88.juneygift.engine.adapter.compose.text.DialogBox
import com.github.zev88.juneygift.engine.adapter.compose.text.FramedBox
import com.github.zev88.juneygift.engine.api.TitleView
import kotlin.math.max
import kotlin.math.min

@Composable
internal fun TitlePicture(view: TitleView, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    LaunchedEffect(style) {
        images.loadIfPresent(style.dialogFont.imagePath)
        images.loadIfPresent(style.title.logo)
    }

    BoxWithConstraints(modifier.background(Color.Black), contentAlignment = Alignment.Center) {
        val scale = max(1, min(constraints.maxWidth / SCREEN_WIDTH, constraints.maxHeight / SCREEN_HEIGHT))
        val pixel = with(LocalDensity.current) { scale.toDp() }
        Box(Modifier.size(pixel * SCREEN_WIDTH, pixel * SCREEN_HEIGHT)) {
            val fontImage = images[style.dialogFont.imagePath]
            val logo = images[style.title.logo]
            if (fontImage != null && logo != null) {
                val heading = Heading(view, style.dialogFont, fontImage, style.title, logo)
                Canvas(Modifier.fillMaxSize()) { heading.draw(this, scale) }
                Menu(view, style, fontImage, scale, Modifier.align(Alignment.BottomCenter))
            }
            view.dialog?.let { DialogBox(it, scale, images, style, Modifier.align(Alignment.BottomCenter)) }
        }
    }
}

@Composable
private fun Menu(view: TitleView, style: GameStyle, fontImage: ImageBitmap, scale: Int, modifier: Modifier) {
    val pixel = with(LocalDensity.current) { scale.toDp() }
    val font = style.dialogFont
    FramedBox(scale, style.dialogFrame, modifier) {
        Canvas(Modifier.size(pixel * (MENU_COLUMNS * font.glyphSize), pixel * (view.options.size * MENU_LINE_HEIGHT))) {
            view.options.forEachIndexed { index, option ->
                val cursor = if (index == view.selected) CURSOR else ' '
                font.drawLine(this, fontImage, "$cursor$option", IntOffset(0, index * MENU_LINE_HEIGHT * scale), scale, BitmapFont.OWN_INK)
            }
            val yearLeft = MENU_COLUMNS * font.glyphSize - TinyDigits.widthOf(view.year)
            val yearTop = view.options.size * MENU_LINE_HEIGHT - TinyDigits.HEIGHT
            TinyDigits.draw(this, view.year, yearLeft, yearTop, scale, Color.Black)
        }
    }
}

private class Heading(
    private val view: TitleView,
    private val font: BitmapFont,
    private val fontImage: ImageBitmap,
    private val style: TitleStyle,
    private val logo: ImageBitmap,
) {
    fun draw(canvas: DrawScope, scale: Int) {
        drawSky(canvas, scale)
        drawLogo(canvas, scale)
        drawCentered(canvas, view.title, TITLE_TOP, scale, TITLE_ZOOM)
        drawCentered(canvas, view.subtitle, SUBTITLE_TOP, scale, zoom = 1)
    }

    private fun drawSky(canvas: DrawScope, scale: Int) {
        canvas.drawRect(style.ground)
        canvas.drawBand(style.sky, top = 0, height = HORIZON_TOP, scale)
        style.horizon.forEachIndexed { index, color ->
            canvas.drawBand(color, top = HORIZON_TOP + index * HORIZON_BAND, height = HORIZON_BAND, scale)
        }
        style.stars.forEach { (x, y) ->
            canvas.drawRect(Color.White, Offset(x * scale.toFloat(), y * scale.toFloat()), Size(scale.toFloat(), scale.toFloat()))
        }
    }

    private fun DrawScope.drawBand(color: Color, top: Int, height: Int, scale: Int) =
        drawRect(color, Offset(0f, top * scale.toFloat()), Size(size.width, height * scale.toFloat()))

    private fun drawLogo(canvas: DrawScope, scale: Int) {
        val left = (SCREEN_WIDTH - logo.width) / 2
        canvas.drawImage(
            image = logo,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(logo.width, logo.height),
            dstOffset = IntOffset(left * scale, LOGO_TOP * scale),
            dstSize = IntSize(logo.width * scale, logo.height * scale),
            filterQuality = FilterQuality.None,
            colorFilter = style.lightShape,
        )
    }

    private fun drawCentered(canvas: DrawScope, line: String, top: Int, scale: Int, zoom: Int) {
        val left = (SCREEN_WIDTH - line.length * font.glyphSize * zoom) / 2
        font.drawLine(canvas, fontImage, line, IntOffset(left * scale, top * scale), scale * zoom, style.lightInk)
    }
}

private const val SCREEN_WIDTH = 160
private const val SCREEN_HEIGHT = 144
private const val LOGO_TOP = 4
private const val TITLE_TOP = 25
private const val TITLE_ZOOM = 2
private const val SUBTITLE_TOP = 43
private const val HORIZON_TOP = 53
private const val HORIZON_BAND = 3
private const val MENU_COLUMNS = 17
private const val MENU_LINE_HEIGHT = 16
private const val CURSOR = '▶'
