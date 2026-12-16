package com.github.zev88.juneygift.engine.spi

import com.github.zev88.juneygift.engine.api.Facing

data class SceneBlueprint(
    val widthInTiles: Int,
    val heightInTiles: Int,
    val tileSize: Int,
    val cellSize: Int,
    val tilesets: List<TilesetBlueprint>,
    val layers: List<List<TileReference?>>,
    val blockedCells: Set<CellCoordinate>,
    val spawnPoints: Map<String, SpawnPointBlueprint>,
    val inspectables: List<InspectableBlueprint>,
    val exits: List<ExitBlueprint> = emptyList(),
    val npcs: List<NpcBlueprint> = emptyList(),
)

data class TilesetBlueprint(val imagePath: String, val columns: Int)

data class TileReference(val tileset: Int, val tile: Int)

data class CellCoordinate(val column: Int, val row: Int)

data class SpawnPointBlueprint(val cell: CellCoordinate, val facing: Facing? = null)

data class InspectableBlueprint(val name: String, val cells: Set<CellCoordinate>, val text: String)

data class NpcBlueprint(
    val name: String,
    val cell: CellCoordinate,
    val facing: Facing,
    val spritePath: String,
    val text: String,
)

data class ExitBlueprint(val name: String, val cells: Set<CellCoordinate>, val sceneName: String, val spawnPoint: String)
