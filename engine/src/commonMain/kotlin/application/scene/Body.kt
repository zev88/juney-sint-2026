package com.github.zev88.juneygift.engine.application.scene

import kotlin.math.max

class Body(val cellSize: Int) {
    private val sizeInCells = max(1, CHARACTER_SIZE / cellSize)
    private val feetInRows = max(1, sizeInCells / 2)

    fun cellsAt(position: CellPosition) = cellsAt(position, rows = 0..<sizeInCells)

    fun feetAt(position: CellPosition) = cellsAt(position, rows = sizeInCells - feetInRows..<sizeInCells)

    fun positionsWithFeetOn(cell: CellPosition): List<CellPosition> =
        (cell.row - sizeInCells + 1..cell.row).flatMap { row ->
            (cell.column - sizeInCells + 1..cell.column).map { column -> CellPosition(column, row) }
        }.filter { cell in feetAt(it) }

    fun besides(position: CellPosition, direction: Direction) = CellPosition(
        position.column + direction.columnStep * sizeInCells,
        position.row + direction.rowStep * feetInRows,
    )

    private fun cellsAt(position: CellPosition, rows: IntRange) = (0..<sizeInCells).flatMap { column ->
        rows.map { row -> CellPosition(position.column + column, position.row + row) }
    }.toSet()

    companion object {
        const val CHARACTER_SIZE = 16
    }
}
