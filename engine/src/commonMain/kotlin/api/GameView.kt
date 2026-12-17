package com.github.zev88.juneygift.engine.api

import kotlin.time.Duration

data class GameView(
    val scene: SceneView,
    val player: PlayerView,
    val dialog: DialogView?,
    val letter: LetterView?,
    val npcs: List<NpcView>,
    val marks: List<MarkView>,
    val darkness: Float,
    val clock: Duration,
)

data class MarkView(val column: Float, val row: Float)

class SceneView(
    val widthInTiles: Int,
    val heightInTiles: Int,
    val tileSize: Int,
    val cellSize: Int,
    val characterSize: Int,
    val tilesets: List<TilesetView>,
    val layers: List<TileLayerView>,
    val npcSprites: List<String>,
)

data class TilesetView(
    val imagePath: String,
    val columns: Int,
    private val animations: Map<Int, TileAnimation>,
) {
    fun tileShownAt(index: Int, clock: Duration) = animations[index]?.tileAt(clock) ?: index
}

class TileAnimation(private val frames: List<AnimationFrame>) {
    private val cycle = frames.fold(Duration.ZERO) { total, frame -> total + frame.duration }

    fun tileAt(clock: Duration): Int {
        if (cycle == Duration.ZERO) return frames.first().tile
        var remaining = clock.inWholeMilliseconds % cycle.inWholeMilliseconds
        frames.forEach { frame ->
            if (remaining < frame.duration.inWholeMilliseconds) return frame.tile
            remaining -= frame.duration.inWholeMilliseconds
        }
        return frames.last().tile
    }
}

data class AnimationFrame(val tile: Int, val duration: Duration)

data class TileView(val tileset: Int, val index: Int)

class TileLayerView(private val widthInTiles: Int, private val tiles: List<TileView?>) {
    fun forEachTile(draw: (column: Int, row: Int, tile: TileView) -> Unit) {
        tiles.forEachIndexed { index, tile ->
            if (tile != null) draw(index % widthInTiles, index / widthInTiles, tile)
        }
    }
}

enum class Facing { Down, Up, Left, Right }

data class PlayerView(
    val column: Float,
    val row: Float,
    val facing: Facing,
    val walkFrame: Int,
)

data class NpcView(
    val column: Float,
    val row: Float,
    val facing: Facing,
    val spritePath: String,
    val walkFrame: Int,
    val isAlerted: Boolean,
)

data class DialogView(
    val page: String,
    val revealedCharacters: Int,
    val isPageComplete: Boolean,
    val hasMorePages: Boolean,
    val columns: Int,
    val lines: Int,
)
