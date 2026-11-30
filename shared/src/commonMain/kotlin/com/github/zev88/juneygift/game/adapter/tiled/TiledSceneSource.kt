package com.github.zev88.juneygift.game.adapter.tiled

import com.github.zev88.juneygift.game.spi.SceneBlueprint
import com.github.zev88.juneygift.game.spi.SceneSource
import kotlinx.serialization.json.Json

class TiledSceneSource(
    private val readFile: suspend (String) -> ByteArray,
    private val scenesDirectory: ResourcePath = ResourcePath("files/scenes"),
) : SceneSource {
    override suspend fun load(sceneName: String): SceneBlueprint {
        val mapPath = scenesDirectory.resolve("$sceneName.tmj")
        val map = json.decodeFromString<TiledMap>(readFile(mapPath.value).decodeToString())
        return map.toBlueprint(mapPath.directory())
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
