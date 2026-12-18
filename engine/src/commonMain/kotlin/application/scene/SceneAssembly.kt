package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.character.Dance
import com.github.zev88.juneygift.engine.application.character.Npc
import com.github.zev88.juneygift.engine.application.character.Routine
import com.github.zev88.juneygift.engine.application.character.StandingStill
import com.github.zev88.juneygift.engine.spi.*
import kotlin.time.Duration.Companion.milliseconds

object SceneAssembly {
    private val ROUTINES: Map<NpcRoutine, (Direction) -> Routine> =
        mapOf(NpcRoutine.StandingStill to ::StandingStill, NpcRoutine.Dancing to ::Dance)

    fun assemble(blueprint: SceneBlueprint): Scene {
        val body = Body(blueprint.cellSize)
        return Scene(floorOf(blueprint, body), castOf(blueprint, body), landmarksOf(blueprint), viewOf(blueprint), blueprint.music)
    }

    private fun floorOf(blueprint: SceneBlueprint, body: Body) = Floor(
        body = body,
        widthInCells = blueprint.widthInTiles * blueprint.tileSize / blueprint.cellSize,
        heightInCells = blueprint.heightInTiles * blueprint.tileSize / blueprint.cellSize,
        walls = blueprint.blockedCells.map { it.toPosition() }.toSet(),
    )

    private fun castOf(blueprint: SceneBlueprint, body: Body) = Cast(
        npcs = blueprint.npcs.map { it.toNpc(body) },
        objects = blueprint.inspectables.map { Inspectable(it.name, it.cells.toPositions(), Remark(it.text)) },
    )

    private fun landmarksOf(blueprint: SceneBlueprint) = Landmarks(
        spawnPoints = blueprint.spawnPoints.mapValues { (_, spawnPoint) ->
            SpawnPoint(spawnPoint.cell.toPosition(), spawnPoint.facing?.let(Direction::facing))
        },
        exits = blueprint.exits.map { Exit(it.name, it.cells.toPositions(), Destination(it.sceneName, it.spawnPoint)) },
        events = blueprint.events.map { StoryEvent(it.cells.toPositions(), it.event) },
        visits = blueprint.visits.map { Visit(it.cells.toPositions(), it.visitor, it.letter, it.event, it.farewell, it.leaveBy, it.reveals, it.hint) },
    )

    private fun viewOf(blueprint: SceneBlueprint) = SceneView(
        widthInTiles = blueprint.widthInTiles,
        heightInTiles = blueprint.heightInTiles,
        tileSize = blueprint.tileSize,
        cellSize = blueprint.cellSize,
        characterSize = Body.CHARACTER_SIZE,
        tilesets = blueprint.tilesets.map { it.toView() },
        layers = blueprint.layers.map { layer -> TileLayerView(blueprint.widthInTiles, layer.map { it?.toView() }) },
        npcSprites = blueprint.npcs.map(NpcBlueprint::spritePath).distinct(),
    )

    private fun NpcBlueprint.toNpc(body: Body) =
        Npc(name, cell.toPosition(), spritePath, ROUTINES.getValue(routine)(Direction.facing(facing)), body, text)

    private fun CellCoordinate.toPosition() = CellPosition(column, row)

    private fun Set<CellCoordinate>.toPositions() = map { it.toPosition() }.toSet()

    private fun TileReference.toView() = TileView(tileset, tile)

    private fun TilesetBlueprint.toView() = TilesetView(
        imagePath = imagePath,
        columns = columns,
        animations = animations.mapValues { (_, frames) ->
            TileAnimation(frames.map { AnimationFrame(it.tile, it.durationMillis.milliseconds) })
        },
    )
}
