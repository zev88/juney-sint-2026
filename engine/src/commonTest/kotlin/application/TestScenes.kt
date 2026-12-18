package com.github.zev88.juneygift.engine.application

import arrow.core.Either
import arrow.core.getOrElse
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.session.Backstage
import com.github.zev88.juneygift.engine.application.session.GameSession
import com.github.zev88.juneygift.engine.application.world.World
import com.github.zev88.juneygift.engine.spi.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

val FRAME = 16.milliseconds
val FULL_STEP = 250.milliseconds

fun blueprintOf(
    widthInTiles: Int = 5,
    heightInTiles: Int = 5,
    blockedCells: Set<CellCoordinate> = emptySet(),
    spawnPoints: Map<String, SpawnPointBlueprint> = mapOf("start" to SpawnPointBlueprint(CellCoordinate(1, 1), facing = null)),
    inspectables: List<InspectableBlueprint> = emptyList(),
    exits: List<ExitBlueprint> = emptyList(),
    npcs: List<NpcBlueprint> = emptyList(),
    events: List<EventBlueprint> = emptyList(),
    visits: List<VisitBlueprint> = emptyList(),
    music: String = "inside",
) = SceneBlueprint(
    widthInTiles = widthInTiles,
    heightInTiles = heightInTiles,
    tileSize = 16,
    cellSize = 16,
    tilesets = listOf(TilesetBlueprint("tiles.png", columns = 8, animations = emptyMap())),
    layers = emptyList(),
    blockedCells = blockedCells,
    spawnPoints = spawnPoints,
    inspectables = inspectables,
    exits = exits,
    npcs = npcs,
    events = events,
    visits = visits,
    music = music,
)

fun sceneOf(
    widthInTiles: Int = 5,
    heightInTiles: Int = 5,
    blockedCells: Set<CellCoordinate> = emptySet(),
    inspectables: List<InspectableBlueprint> = emptyList(),
    npcs: List<NpcBlueprint> = emptyList(),
) = Scene.from(blueprintOf(widthInTiles, heightInTiles, blockedCells, inspectables = inspectables, npcs = npcs))

fun sessionIn(scene: Scene, player: Player, vararg scenes: Pair<String, Scene>) = sessionIn(scene, player, backstageWith(), *scenes)

fun sessionIn(scene: Scene, player: Player, backstage: Backstage, vararg scenes: Pair<String, Scene>) =
    GameSession(scene, player, World.connecting(mapOf("here" to scene, *scenes)).getOrElse { error(it.description) }, backstage)

fun Player.hold(direction: Direction, scene: Scene, duration: Duration) {
    var elapsed = Duration.ZERO
    while (elapsed < duration) {
        advance(FRAME, direction, scene)
        elapsed += FRAME
    }
}

fun sourceOf(vararg scenes: Pair<String, Either<SceneProblem, SceneBlueprint>>) = object : SceneSource {
    private val results = scenes.toMap()
    override suspend fun load(sceneName: String) = results.getValue(sceneName)
}
