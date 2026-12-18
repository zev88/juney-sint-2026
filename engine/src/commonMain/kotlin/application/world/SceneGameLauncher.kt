package com.github.zev88.juneygift.engine.application.world

import arrow.core.Either
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.Destination
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.session.Backstage
import com.github.zev88.juneygift.engine.application.session.GameSession
import com.github.zev88.juneygift.engine.spi.SceneSource

class SceneGameLauncher(
    sceneSource: SceneSource,
    private val firstScene: String,
    private val spawnPoint: String,
    private val initialFacing: Facing,
) {
    private val loader = WorldLoader(sceneSource)

    suspend fun launch(backstage: Backstage): Either<SceneProblem, Game> = either {
        val world = loader.loadFrom(firstScene).bind()
        val start = world.findEntrance(Destination(firstScene, spawnPoint)).bind()
        val spawn = start.spawnPoint
        GameSession(start.scene, Player(spawn.position, spawn.facing ?: Direction.facing(initialFacing)), world, backstage)
    }
}
