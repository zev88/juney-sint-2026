package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.GameView
import com.github.zev88.juneygift.engine.api.SceneView

class WorldPainter(private val images: ImageLibrary, private val playerSprite: CharacterSprite) {
    private val npcSprites = mutableMapOf<String, CharacterSprite>()

    fun paint(canvas: DrawScope, view: GameView, camera: Camera) {
        paintScene(canvas, view.scene, camera)
        val player = Figure(playerSprite, view.player.column, view.player.row, view.player.facing, view.player.walkFrame)
        val npcs = view.npcs.map { npc -> Figure(npcSprite(npc.spritePath), npc.column, npc.row, npc.facing, STANDING) }
        (npcs + player).sortedBy(Figure::row).forEach { it.paint(canvas, camera) }
    }

    private fun npcSprite(path: String) = npcSprites.getOrPut(path) { playerSprite.withImage(path) }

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

    private inner class Figure(
        private val sprite: CharacterSprite,
        private val column: Float,
        val row: Float,
        private val facing: Facing,
        private val walkFrame: Int,
    ) {
        fun paint(canvas: DrawScope, camera: Camera) {
            val sheet = images[sprite.imagePath] ?: return
            canvas.drawImage(
                image = sheet,
                srcOffset = sprite.frameOffset(facing, walkFrame),
                srcSize = sprite.frame,
                dstOffset = camera.cellOnScreen(column, row),
                dstSize = camera.sizeOnScreen(sprite.frame),
                filterQuality = FilterQuality.None,
            )
        }
    }

    private companion object {
        const val STANDING = 0
    }
}
