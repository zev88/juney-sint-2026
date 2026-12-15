package com.github.zev88.juneygift.engine.application

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.GameLauncher
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.SceneSource

class SceneGameLauncher(
    sceneSource: SceneSource,
    private val firstScene: String,
    private val spawnPoint: String,
    private val initialFacing: Facing,
) : GameLauncher {
    private val loader = WorldLoader(sceneSource)

    override suspend fun launch(): Either<SceneProblem, Game> = either {
        val world = loader.loadFrom(firstScene).bind()
        val start = world.findEntrance(Destination(firstScene, spawnPoint)).bind()
        val spawn = start.spawnPoint
        GameSession(start.scene, Player(spawn.position, spawn.facing ?: Direction.facing(initialFacing)), world)
    }
}
