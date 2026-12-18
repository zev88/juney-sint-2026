package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.GameView
import com.github.zev88.juneygift.engine.api.NpcView
import com.github.zev88.juneygift.engine.api.SceneView
import kotlin.time.Duration

class WorldPainter(
    private val images: ImageLibrary,
    private val playerSprite: CharacterSprite,
    private val alert: Bubble,
    private val giftMark: Bubble,
) {
    private val npcSprites = mutableMapOf<String, CharacterSprite>()

    fun paint(canvas: DrawScope, view: GameView, camera: Camera) {
        paintScene(canvas, view.scene, camera, view.clock)
        val player = Figure(playerSprite, view.player.column, view.player.row, view.player.facing, view.player.walkFrame)
        val npcs = view.npcs.map { npc -> Figure(npcSprite(npc.spritePath), npc.column, npc.row, npc.facing, npc.walkFrame) }
        (npcs + player).sortedBy(Figure::row).forEach { it.paint(canvas, camera) }
        images[alert.imagePath]?.let { image ->
            view.npcs.filter(NpcView::isAlerted).forEach { npc ->
                val figure = camera.cellOnScreen(npc.column, npc.row)
                alert.drawAbove(canvas, image, IntOffset(figure.x + camera.sizeOnScreen(playerSprite.frame).width / 2, figure.y), camera)
            }
        }
        images[giftMark.imagePath]?.let { image ->
            val lift = Bobbing.lift(view.clock, camera.sizeOnScreen(IntSize(1, 1)).width)
            view.marks.forEach { mark ->
                val pointedAt = camera.cellOnScreen(mark.column, mark.row)
                giftMark.drawAbove(canvas, image, IntOffset(pointedAt.x, pointedAt.y - lift), camera)
            }
        }
    }

    private fun npcSprite(path: String) = npcSprites.getOrPut(path) { playerSprite.withImage(path) }

    private fun paintScene(canvas: DrawScope, scene: SceneView, camera: Camera, clock: Duration) {
        val tilesetImages = scene.tilesets.map { images[it.imagePath] }
        val tileSize = IntSize(scene.tileSize, scene.tileSize)
        val tileSizeOnScreen = IntSize(camera.tileSizeOnScreen, camera.tileSizeOnScreen)
        scene.layers.forEach { layer ->
            layer.forEachTile { column, row, tile ->
                val image = tilesetImages[tile.tileset] ?: return@forEachTile
                val tileset = scene.tilesets[tile.tileset]
                val shown = tileset.tileShownAt(tile.index, clock)
                canvas.drawImage(
                    image = image,
                    srcOffset = IntOffset(
                        x = shown % tileset.columns * scene.tileSize,
                        y = shown / tileset.columns * scene.tileSize,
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
}
