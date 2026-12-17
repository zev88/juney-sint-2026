package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.SceneProblem

sealed interface TiledLayerKind {
    fun place(source: TiledLayer, map: MapContext, found: SceneContents): Either<SceneProblem, Unit>

    data object Painted : TiledLayerKind {
        override fun place(source: TiledLayer, map: MapContext, found: SceneContents) = either<SceneProblem, Unit> {
            found.paintedLayers += source.tileReferences(map.globalIds)
        }
    }

    data object Collision : TiledLayerKind {
        override fun place(source: TiledLayer, map: MapContext, found: SceneContents) = either<SceneProblem, Unit> {
            found.blockedCells += source.occupiedCells(map.widthInTiles, map.tilesPerCell)
        }
    }

    data object Objects : TiledLayerKind {
        override fun place(source: TiledLayer, map: MapContext, found: SceneContents) = either<SceneProblem, Unit> {
            source.objects.forEach { it.placeIn(map, found).bind() }
        }
    }

    data object Ignored : TiledLayerKind {
        override fun place(source: TiledLayer, map: MapContext, found: SceneContents) = Either.Right(Unit)
    }

    companion object {
        private const val TILE_LAYER = "tilelayer"
        private const val OBJECT_GROUP = "objectgroup"
        private const val COLLISION_LAYER_NAME = "collision"

        fun of(type: String, name: String, visible: Boolean): TiledLayerKind = when {
            type == OBJECT_GROUP -> Objects
            type != TILE_LAYER -> Ignored
            name.equals(COLLISION_LAYER_NAME, ignoreCase = true) -> Collision
            visible -> Painted
            else -> Ignored
        }
    }
}
