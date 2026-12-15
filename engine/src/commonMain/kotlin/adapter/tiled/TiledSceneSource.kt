package com.github.zev88.juneygift.engine.adapter.tiled

import arrow.core.Either
import arrow.core.raise.catch
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.SceneSource
import kotlinx.serialization.json.Json

class TiledSceneSource(
    private val readFile: suspend (String) -> ByteArray,
    private val scenesDirectory: ResourcePath = ResourcePath("files/scenes"),
) : SceneSource {
    override suspend fun load(sceneName: String): Either<SceneProblem, SceneBlueprint> = either {
        val mapPath = scenesDirectory.resolve("$sceneName.tmj")
        val content = catch({ readFile(mapPath.value).decodeToString() }) { failure ->
            raise(SceneProblem.Unreadable(sceneName, failure.message ?: "the file is missing"))
        }
        val map = catch({ json.decodeFromString<TiledMap>(content) }) { failure ->
            raise(SceneProblem.Unreadable(sceneName, failure.message ?: "the map is not valid Tiled JSON"))
        }
        map.toBlueprint(sceneName, mapPath.directory()).bind()
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
