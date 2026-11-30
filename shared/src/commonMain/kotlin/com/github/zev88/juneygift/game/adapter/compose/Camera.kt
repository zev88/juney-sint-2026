package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.game.api.PlayerView
import com.github.zev88.juneygift.game.api.SceneView
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class Camera(
    private val viewport: IntSize,
    private val scene: SceneView,
    private val scale: Int,
    focus: PlayerView,
) {
    val tileSizeOnScreen = scene.tileSize * scale

    private val origin = IntOffset(
        x = axisOrigin(viewport.width, scene.widthInTiles, focus.column),
        y = axisOrigin(viewport.height, scene.heightInTiles, focus.row),
    )

    fun tileOnScreen(column: Int, row: Int) =
        IntOffset(origin.x + column * tileSizeOnScreen, origin.y + row * tileSizeOnScreen)

    fun positionOnScreen(column: Float, row: Float) =
        IntOffset(origin.x + snapToPixel(column), origin.y + snapToPixel(row))

    private fun axisOrigin(viewportLength: Int, lengthInTiles: Int, focus: Float): Int {
        val worldLength = lengthInTiles * tileSizeOnScreen
        if (worldLength <= viewportLength) return (viewportLength - worldLength) / 2
        val centered = viewportLength / 2 - snapToPixel(focus + HALF_TILE)
        return centered.coerceIn(viewportLength - worldLength, 0)
    }

    private fun snapToPixel(tiles: Float) = (tiles * scene.tileSize).roundToInt() * scale

    companion object {
        private const val HALF_TILE = 0.5f
        private const val VISIBLE_COLUMNS = 10
        private const val VISIBLE_ROWS = 9

        fun scaleFor(viewport: IntSize, tileSize: Int) = max(
            1,
            min(viewport.width / (VISIBLE_COLUMNS * tileSize), viewport.height / (VISIBLE_ROWS * tileSize)),
        )
    }
}
