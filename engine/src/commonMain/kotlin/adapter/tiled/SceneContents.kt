package com.github.zev88.juneygift.engine.adapter.tiled

import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.EventBlueprint
import com.github.zev88.juneygift.engine.spi.ExitBlueprint
import com.github.zev88.juneygift.engine.spi.InspectableBlueprint
import com.github.zev88.juneygift.engine.spi.NpcBlueprint
import com.github.zev88.juneygift.engine.spi.SpawnPointBlueprint
import com.github.zev88.juneygift.engine.spi.TileReference
import com.github.zev88.juneygift.engine.spi.VisitBlueprint

class MapContext(
    val sceneName: String,
    val cellSize: Int,
    val mapDirectory: ResourcePath,
    val widthInTiles: Int,
    val tilesPerCell: Int,
    val globalIds: GlobalTileIds,
)

class SceneContents {
    val paintedLayers = mutableListOf<List<TileReference?>>()
    val blockedCells = mutableSetOf<CellCoordinate>()
    val spawnPoints = mutableMapOf<String, SpawnPointBlueprint>()
    val inspectables = mutableListOf<InspectableBlueprint>()
    val exits = mutableListOf<ExitBlueprint>()
    val npcs = mutableListOf<NpcBlueprint>()
    val events = mutableListOf<EventBlueprint>()
    val visits = mutableListOf<VisitBlueprint>()
}
