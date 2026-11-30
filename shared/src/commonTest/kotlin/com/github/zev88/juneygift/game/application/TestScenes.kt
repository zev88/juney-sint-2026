package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.spi.InspectableBlueprint
import com.github.zev88.juneygift.game.spi.SceneBlueprint
import com.github.zev88.juneygift.game.spi.TileCoordinate
import com.github.zev88.juneygift.game.spi.TilesetBlueprint
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

val FRAME = 16.milliseconds
val FULL_STEP = 250.milliseconds

fun sceneOf(
    widthInTiles: Int = 5,
    heightInTiles: Int = 5,
    blockedTiles: Set<TileCoordinate> = emptySet(),
    inspectables: List<InspectableBlueprint> = emptyList(),
) = Scene.from(
    SceneBlueprint(
        widthInTiles = widthInTiles,
        heightInTiles = heightInTiles,
        tileSize = 16,
        tileset = TilesetBlueprint("tiles.png", columns = 8),
        layers = emptyList(),
        blockedTiles = blockedTiles,
        spawnPoints = mapOf("start" to TileCoordinate(1, 1)),
        inspectables = inspectables,
    ),
)

fun Player.hold(direction: Direction, scene: Scene, duration: Duration) {
    var elapsed = Duration.ZERO
    while (elapsed < duration) {
        advance(FRAME, direction, scene)
        elapsed += FRAME
    }
}
