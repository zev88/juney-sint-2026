package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.game.api.GameView
import com.github.zev88.juneygift.game.api.PlayerView
import com.github.zev88.juneygift.game.api.SceneView

class WorldPainter(private val images: ImageLibrary, private val playerSprite: CharacterSprite) {

    fun paint(canvas: DrawScope, view: GameView, camera: Camera) {
        paintScene(canvas, view.scene, camera)
        paintPlayer(canvas, view.player, camera)
    }

    private fun paintScene(canvas: DrawScope, scene: SceneView, camera: Camera) {
        val tileset = images[scene.tileset.imagePath] ?: return
        val tileSize = IntSize(scene.tileSize, scene.tileSize)
        val tileSizeOnScreen = IntSize(camera.tileSizeOnScreen, camera.tileSizeOnScreen)
        scene.layers.forEach { layer ->
            layer.forEachTile { column, row, tileIndex ->
                canvas.drawImage(
                    image = tileset,
                    srcOffset = IntOffset(
                        x = tileIndex % scene.tileset.columns * scene.tileSize,
                        y = tileIndex / scene.tileset.columns * scene.tileSize,
                    ),
                    srcSize = tileSize,
                    dstOffset = camera.tileOnScreen(column, row),
                    dstSize = tileSizeOnScreen,
                    filterQuality = FilterQuality.None,
                )
            }
        }
    }

    private fun paintPlayer(canvas: DrawScope, player: PlayerView, camera: Camera) {
        val sheet = images[playerSprite.imagePath] ?: return
        canvas.drawImage(
            image = sheet,
            srcOffset = playerSprite.frameOffset(player.facing, player.walkFrame),
            srcSize = playerSprite.frame,
            dstOffset = camera.positionOnScreen(player.column, player.row),
            dstSize = IntSize(camera.tileSizeOnScreen, camera.tileSizeOnScreen),
            filterQuality = FilterQuality.None,
        )
    }
}
