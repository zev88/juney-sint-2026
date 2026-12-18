package com.github.zev88.juneygift.engine.adapter.compose.puzzle

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.adapter.compose.text.DialogBox
import com.github.zev88.juneygift.engine.api.FrameCell
import com.github.zev88.juneygift.engine.api.PlacedPiece
import com.github.zev88.juneygift.engine.api.PuzzleView
import kotlin.math.max
import kotlin.math.min

@Composable
internal fun PuzzlePicture(view: PuzzleView, images: ImageLibrary, style: GameStyle, modifier: Modifier) {
    LaunchedEffect(style) {
        images.loadIfPresent(style.puzzle.picture)
        images.loadIfPresent(style.dialogFont.imagePath)
    }

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val scale = max(1, min(constraints.maxWidth / SCREEN_WIDTH, constraints.maxHeight / SCREEN_HEIGHT))
        val pixel = with(LocalDensity.current) { scale.toDp() }
        val picture = images[style.puzzle.picture]
        val fontImage = images[style.dialogFont.imagePath]
        Box(Modifier.size(pixel * SCREEN_WIDTH, pixel * SCREEN_HEIGHT)) {
            if (picture != null && fontImage != null) {
                val board = PuzzleBoard(view, picture, style, fontImage)
                Canvas(Modifier.fillMaxSize()) { board.draw(this, scale) }
            }
            view.dialog?.let { DialogBox(it, scale, images, style, Modifier.align(Alignment.BottomCenter)) }
        }
    }
}

private class PuzzleBoard(
    private val view: PuzzleView,
    private val picture: ImageBitmap,
    private val style: GameStyle,
    private val fontImage: ImageBitmap,
) {
    private val colors = style.puzzle
    private val pieceSize = picture.width / view.boardSize
    private val frameLeft = (SCREEN_WIDTH - view.frameSize * pieceSize) / 2

    fun draw(canvas: DrawScope, scale: Int) {
        canvas.drawRect(colors.backdrop)
        drawFrame(canvas, scale)
        view.pieces.forEach { drawPlaced(canvas, it, scale) }
        view.heldPiece?.let { drawHeld(canvas, it, scale) }
        drawCursor(canvas, scale)
        drawCaption(canvas, scale)
    }

    private fun drawFrame(canvas: DrawScope, scale: Int) {
        cells().forEach { cell ->
            val color = if (isOnBoard(cell)) colors.slot else colors.ring[(cell.column + cell.row) % colors.ring.size]
            canvas.drawRect(color, topLeft(cell, scale), Size(pieceSize * scale.toFloat(), pieceSize * scale.toFloat()))
        }
        val boardLeft = topLeft(FrameCell(1, 1), scale)
        val boardLength = view.boardSize * pieceSize * scale.toFloat()
        (0..view.boardSize).forEach { line ->
            val step = line * pieceSize * scale.toFloat()
            canvas.drawRect(colors.seam, Offset(boardLeft.x + step, boardLeft.y), Size(scale.toFloat(), boardLength))
            canvas.drawRect(colors.seam, Offset(boardLeft.x, boardLeft.y + step), Size(boardLength, scale.toFloat()))
        }
    }

    private fun drawPlaced(canvas: DrawScope, placed: PlacedPiece, scale: Int) {
        drawPiece(canvas, placed.piece, placed.cell, lift = 0, scale)
        if (!placed.isHome) drawOutline(canvas, topLeft(placed.cell, scale), colors.loose, scale)
    }

    private fun drawPiece(canvas: DrawScope, piece: Int, cell: FrameCell, lift: Int, scale: Int) {
        val origin = topLeft(cell, scale)
        canvas.drawImage(
            image = picture,
            srcOffset = IntOffset(piece % view.boardSize * pieceSize, piece / view.boardSize * pieceSize),
            srcSize = IntSize(pieceSize, pieceSize),
            dstOffset = IntOffset(origin.x.toInt() - lift * scale, origin.y.toInt() - lift * scale),
            dstSize = IntSize(pieceSize * scale, pieceSize * scale),
            filterQuality = FilterQuality.None,
        )
    }

    private fun drawHeld(canvas: DrawScope, piece: Int, scale: Int) {
        canvas.drawRect(colors.shadow, topLeft(view.cursor, scale), Size(pieceSize * scale.toFloat(), pieceSize * scale.toFloat()))
        drawPiece(canvas, piece, view.cursor, HELD_LIFT, scale)
        drawOutline(canvas, lifted(view.cursor, HELD_LIFT, scale), colors.loose, scale)
    }

    private fun drawCursor(canvas: DrawScope, scale: Int) {
        if (view.isSolved) return
        val lift = view.heldPiece?.let { HELD_LIFT } ?: 0
        val origin = lifted(view.cursor, lift, scale) - Offset(scale.toFloat(), scale.toFloat())
        val width = 2 * scale.toFloat()
        val side = (pieceSize + 2) * scale - width
        canvas.drawRect(colors.cursor, origin + Offset(width / 2, width / 2), Size(side, side), style = Stroke(width = width))
    }

    private fun drawOutline(canvas: DrawScope, origin: Offset, color: Color, scale: Int) {
        val half = scale / 2f
        val side = pieceSize * scale - scale.toFloat()
        canvas.drawRect(color, origin + Offset(half, half), Size(side, side), style = Stroke(width = scale.toFloat()))
    }

    private fun lifted(cell: FrameCell, lift: Int, scale: Int) = topLeft(cell, scale) - Offset(lift * scale.toFloat(), lift * scale.toFloat())

    private fun drawCaption(canvas: DrawScope, scale: Int) {
        if (!view.isSolved) return
        val left = (SCREEN_WIDTH - SOLVED.length * style.dialogFont.glyphSize) / 2
        val top = FRAME_TOP + view.frameSize * pieceSize + CAPTION_GAP
        style.dialogFont.drawLine(canvas, fontImage, SOLVED, IntOffset(left * scale, top * scale), scale, style.title.lightInk)
    }

    private fun cells() = (0..<view.frameSize).flatMap { row -> (0..<view.frameSize).map { column -> FrameCell(column, row) } }

    private fun isOnBoard(cell: FrameCell) = cell.column in 1..view.boardSize && cell.row in 1..view.boardSize

    private fun topLeft(cell: FrameCell, scale: Int) =
        Offset((frameLeft + cell.column * pieceSize) * scale.toFloat(), (FRAME_TOP + cell.row * pieceSize) * scale.toFloat())
}

private const val SCREEN_WIDTH = 160
private const val SCREEN_HEIGHT = 144
private const val FRAME_TOP = 4
private const val CAPTION_GAP = 6
private const val HELD_LIFT = 2
private const val SOLVED = "Bravo!"
