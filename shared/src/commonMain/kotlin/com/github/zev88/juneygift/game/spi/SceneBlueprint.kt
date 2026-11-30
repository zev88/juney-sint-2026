package com.github.zev88.juneygift.game.spi

data class SceneBlueprint(
    val widthInTiles: Int,
    val heightInTiles: Int,
    val tileSize: Int,
    val tileset: TilesetBlueprint,
    val layers: List<List<Int?>>,
    val blockedTiles: Set<TileCoordinate>,
    val spawnPoints: Map<String, TileCoordinate>,
    val inspectables: List<InspectableBlueprint>,
)

data class TilesetBlueprint(val imagePath: String, val columns: Int)

data class TileCoordinate(val column: Int, val row: Int)

data class InspectableBlueprint(val tiles: Set<TileCoordinate>, val text: String)
