package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.SceneView
import com.github.zev88.juneygift.game.api.TileLayerView
import com.github.zev88.juneygift.game.api.TilesetView
import com.github.zev88.juneygift.game.spi.SceneBlueprint
import com.github.zev88.juneygift.game.spi.TileCoordinate

class Scene private constructor(
    private val widthInTiles: Int,
    private val heightInTiles: Int,
    private val blockedTiles: Set<TilePosition>,
    private val spawnPoints: Map<String, TilePosition>,
    private val inspectables: List<Inspectable>,
    private val view: SceneView,
) {
    fun isWalkable(position: TilePosition) =
        position.column in 0..<widthInTiles &&
            position.row in 0..<heightInTiles &&
            position !in blockedTiles

    fun spawnPoint(name: String): TilePosition =
        spawnPoints[name] ?: error("The scene has no spawn point named '$name'")

    fun inspectableAt(position: TilePosition): Inspectable? = inspectables.firstOrNull { it.covers(position) }

    fun view() = view

    companion object {
        fun from(blueprint: SceneBlueprint) = Scene(
            widthInTiles = blueprint.widthInTiles,
            heightInTiles = blueprint.heightInTiles,
            blockedTiles = blueprint.blockedTiles.map { it.toPosition() }.toSet(),
            spawnPoints = blueprint.spawnPoints.mapValues { it.value.toPosition() },
            inspectables = blueprint.inspectables.map { inspectable ->
                Inspectable(inspectable.tiles.map { it.toPosition() }.toSet(), inspectable.text)
            },
            view = SceneView(
                widthInTiles = blueprint.widthInTiles,
                heightInTiles = blueprint.heightInTiles,
                tileSize = blueprint.tileSize,
                tileset = TilesetView(blueprint.tileset.imagePath, blueprint.tileset.columns),
                layers = blueprint.layers.map { TileLayerView(blueprint.widthInTiles, it) },
            ),
        )

        private fun TileCoordinate.toPosition() = TilePosition(column, row)
    }
}
