package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.api.SceneView
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class Camera(
    viewport: IntSize,
    private val scene: SceneView,
    private val scale: Int,
    focus: PlayerView,
) {
    val tileSizeOnScreen = scene.tileSize * scale

    private val origin = IntOffset(
        x = axisOrigin(viewport.width, scene.widthInTiles * scene.tileSize, focus.column),
        y = axisOrigin(viewport.height, scene.heightInTiles * scene.tileSize, focus.row),
    )

    fun tileOnScreen(column: Int, row: Int) =
        IntOffset(origin.x + column * tileSizeOnScreen, origin.y + row * tileSizeOnScreen)

    fun cellOnScreen(column: Float, row: Float) =
        IntOffset(origin.x + cellsToScreen(column), origin.y + cellsToScreen(row))

    fun sizeOnScreen(size: IntSize) = IntSize(size.width * scale, size.height * scale)

    private fun axisOrigin(viewportLength: Int, worldLengthInPixels: Int, focusInCells: Float): Int {
        val worldLength = worldLengthInPixels * scale
        if (worldLength <= viewportLength) return (viewportLength - worldLength) / 2
        val focusCenter = cellsToScreen(focusInCells) + scene.characterSize * scale / 2
        return (viewportLength / 2 - focusCenter).coerceIn(viewportLength - worldLength, 0)
    }

    private fun cellsToScreen(cells: Float) = (cells * scene.cellSize).roundToInt() * scale

    companion object {
        private const val VISIBLE_COLUMNS = 10
        private const val VISIBLE_ROWS = 9

        fun scaleFor(viewport: IntSize, characterSize: Int) = max(
            1,
            min(viewport.width / (VISIBLE_COLUMNS * characterSize), viewport.height / (VISIBLE_ROWS * characterSize)),
        )
    }
}
