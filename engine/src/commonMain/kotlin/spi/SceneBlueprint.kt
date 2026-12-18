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
    val exits: List<ExitBlueprint>,
    val npcs: List<NpcBlueprint>,
    val events: List<EventBlueprint>,
    val visits: List<VisitBlueprint>,
    val music: String,
)

data class TilesetBlueprint(
    val imagePath: String,
    val columns: Int,
    val animations: Map<Int, List<AnimationFrameBlueprint>>,
)

data class AnimationFrameBlueprint(val tile: Int, val durationMillis: Int)

data class TileReference(val tileset: Int, val tile: Int)

data class CellCoordinate(val column: Int, val row: Int)

data class SpawnPointBlueprint(val cell: CellCoordinate, val facing: Facing?)

data class InspectableBlueprint(val name: String, val cells: Set<CellCoordinate>, val text: String)

data class NpcBlueprint(
    val name: String,
    val cell: CellCoordinate,
    val facing: Facing,
    val spritePath: String,
    val text: String,
    val routine: NpcRoutine,
)

enum class NpcRoutine { StandingStill, Dancing }

data class ExitBlueprint(val name: String, val cells: Set<CellCoordinate>, val sceneName: String, val spawnPoint: String)

data class EventBlueprint(val cells: Set<CellCoordinate>, val event: String)

data class VisitBlueprint(
    val cells: Set<CellCoordinate>,
    val visitor: String,
    val letter: String,
    val event: String,
    val farewell: String,
    val leaveBy: String,
    val reveals: String,
    val hint: String,
)
