package com.github.zev88.juneygift.engine.application

import kotlin.math.max

class Body(cellSize: Int) {
    private val sizeInCells = max(1, CHARACTER_SIZE / cellSize)
    private val feetInRows = max(1, sizeInCells / 2)

    fun cellsAt(position: CellPosition) = cellsAt(position, rows = 0..<sizeInCells)

    fun feetAt(position: CellPosition) = cellsAt(position, rows = sizeInCells - feetInRows..<sizeInCells)

    private fun cellsAt(position: CellPosition, rows: IntRange) = (0..<sizeInCells).flatMap { column ->
        rows.map { row -> CellPosition(position.column + column, position.row + row) }
    }.toSet()

    companion object {
        const val CHARACTER_SIZE = 16
    }
}
