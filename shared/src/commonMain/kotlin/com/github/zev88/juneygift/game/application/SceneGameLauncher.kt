package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.Game
import com.github.zev88.juneygift.game.api.GameLauncher
import com.github.zev88.juneygift.game.spi.SceneSource

class SceneGameLauncher(private val sceneSource: SceneSource) : GameLauncher {
    override suspend fun launch(): Game {
        val scene = Scene.from(sceneSource.load(FIRST_SCENE))
        val player = Player(scene.spawnPoint(START_SPAWN_POINT), Direction.Right)
        return GameSession(scene, player)
    }

    private companion object {
        const val FIRST_SCENE = "street"
        const val START_SPAWN_POINT = "start"
    }
}
