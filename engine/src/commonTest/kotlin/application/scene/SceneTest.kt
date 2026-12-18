package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.spi.CellCoordinate
import com.github.zev88.juneygift.engine.spi.SceneBlueprint
import com.github.zev88.juneygift.engine.spi.TilesetBlueprint
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SceneTest {
    private val smallTiles = Scene.from(
        SceneBlueprint(
            widthInTiles = 4,
            heightInTiles = 4,
            tileSize = 8,
            cellSize = 16,
            tilesets = listOf(TilesetBlueprint("tiles.png", columns = 16, animations = emptyMap())),
            layers = emptyList(),
            blockedCells = setOf(CellCoordinate(0, 1)),
            spawnPoints = emptyMap(),
            inspectables = emptyList(),
            exits = emptyList(),
            npcs = emptyList(),
            events = emptyList(),
            visits = emptyList(),
            music = "inside",
        ),
    )

    @Test
    fun measuresItsSizeInMovementCells() {
        assertTrue(smallTiles.isWalkable(CellPosition(1, 1)))
        assertFalse(smallTiles.isWalkable(CellPosition(2, 0)))
        assertFalse(smallTiles.isWalkable(CellPosition(0, 2)))
    }

    @Test
    fun blockedCellsAreNotWalkable() {
        assertFalse(smallTiles.isWalkable(CellPosition(0, 1)))
    }

    @Test
    fun onAFineGridOnlyTheFeetNeedFreeCells() {
        val fineGrid = Scene.from(
            SceneBlueprint(
                widthInTiles = 4,
                heightInTiles = 4,
                tileSize = 8,
                cellSize = 8,
                tilesets = listOf(TilesetBlueprint("tiles.png", columns = 16, animations = emptyMap())),
                layers = emptyList(),
                blockedCells = setOf(CellCoordinate(2, 1)),
                spawnPoints = emptyMap(),
                inspectables = emptyList(),
                exits = emptyList(),
                npcs = emptyList(),
                events = emptyList(),
                visits = emptyList(),
                music = "inside",
            ),
        )

        assertFalse(fineGrid.isWalkable(CellPosition(1, 0)))
        assertTrue(fineGrid.isWalkable(CellPosition(1, 1)))
        assertFalse(fineGrid.isWalkable(CellPosition(3, 2)))
        assertFalse(fineGrid.isWalkable(CellPosition(0, 3)))
        assertTrue(fineGrid.isWalkable(CellPosition(2, 2)))
    }
}
