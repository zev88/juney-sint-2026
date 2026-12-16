package com.github.zev88.juneygift.engine.api

data class GameView(
    val scene: SceneView,
    val player: PlayerView,
    val dialog: DialogView?,
    val npcs: List<NpcView>,
    val darkness: Float,
)

class SceneView(
    val widthInTiles: Int,
    val heightInTiles: Int,
    val tileSize: Int,
    val cellSize: Int,
    val characterSize: Int,
    val tilesets: List<TilesetView>,
    val layers: List<TileLayerView>,
    val npcSprites: List<String> = emptyList(),
)

data class TilesetView(val imagePath: String, val columns: Int)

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
)

data class DialogView(
    val page: String,
    val revealedCharacters: Int,
    val isPageComplete: Boolean,
    val hasMorePages: Boolean,
    val columns: Int,
    val lines: Int,
)
