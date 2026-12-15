package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.GameView
import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.api.SceneView

class WorldPainter(private val images: ImageLibrary, private val playerSprite: CharacterSprite) {

    fun paint(canvas: DrawScope, view: GameView, camera: Camera) {
        paintScene(canvas, view.scene, camera)
        paintPlayer(canvas, view.player, camera)
    }

    private fun paintScene(canvas: DrawScope, scene: SceneView, camera: Camera) {
        val tilesetImages = scene.tilesets.map { images[it.imagePath] }
        val tileSize = IntSize(scene.tileSize, scene.tileSize)
        val tileSizeOnScreen = IntSize(camera.tileSizeOnScreen, camera.tileSizeOnScreen)
        scene.layers.forEach { layer ->
            layer.forEachTile { column, row, tile ->
                val image = tilesetImages[tile.tileset] ?: return@forEachTile
                val columns = scene.tilesets[tile.tileset].columns
                canvas.drawImage(
                    image = image,
                    srcOffset = IntOffset(
                        x = tile.index % columns * scene.tileSize,
                        y = tile.index / columns * scene.tileSize,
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
            dstOffset = camera.cellOnScreen(player.column, player.row),
            dstSize = camera.sizeOnScreen(playerSprite.frame),
            filterQuality = FilterQuality.None,
        )
    }
}
