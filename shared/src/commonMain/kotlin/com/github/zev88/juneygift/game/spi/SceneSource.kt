package com.github.zev88.juneygift.game.spi

interface SceneSource {
    suspend fun load(sceneName: String): SceneBlueprint
}
