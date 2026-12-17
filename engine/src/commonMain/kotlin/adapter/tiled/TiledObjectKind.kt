package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.Either
import com.github.zev88.juneygift.engine.api.SceneProblem

sealed interface TiledObjectKind {
    fun place(source: TiledObject, map: MapContext, found: SceneContents): Either<SceneProblem, Unit>

    data object SpawnPoint : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toSpawnPoint(map).map { found.spawnPoints[source.name] = it }
    }

    data object Inspectable : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toInspectable(map).map { found.inspectables += it }
    }

    data object Exit : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toExit(map).map { found.exits += it }
    }

    data object Npc : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toNpc(map).map { found.npcs += it }
    }

    data object Event : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toEvent(map).map { found.events += it }
    }

    data object Visit : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) =
            source.toVisit(map).map { found.visits += it }
    }

    data object Ignored : TiledObjectKind {
        override fun place(source: TiledObject, map: MapContext, found: SceneContents) = Either.Right(Unit)
    }

    companion object {
        private val NAMED = mapOf(
            "spawn" to SpawnPoint,
            "inspect" to Inspectable,
            "exit" to Exit,
            "npc" to Npc,
            "event" to Event,
            "visit" to Visit,
        )

        fun named(kind: String): TiledObjectKind = NAMED.getOrElse(kind) { Ignored }
    }
}
