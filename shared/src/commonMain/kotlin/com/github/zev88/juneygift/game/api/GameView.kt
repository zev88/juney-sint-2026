package com.github.zev88.juneygift.game.api

data class GameView(
    val scene: SceneView,
    val player: PlayerView,
    val dialog: DialogView?,
)

class SceneView(
    val widthInTiles: Int,
    val heightInTiles: Int,
    val tileSize: Int,
    val tileset: TilesetView,
    val layers: List<TileLayerView>,
)

data class TilesetView(val imagePath: String, val columns: Int)

class TileLayerView(private val widthInTiles: Int, private val tiles: List<Int?>) {
    fun forEachTile(draw: (column: Int, row: Int, tileIndex: Int) -> Unit) {
        tiles.forEachIndexed { index, tileIndex ->
            if (tileIndex != null) draw(index % widthInTiles, index / widthInTiles, tileIndex)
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

data class DialogView(
    val page: String,
    val revealedCharacters: Int,
    val isPageComplete: Boolean,
    val hasMorePages: Boolean,
)
