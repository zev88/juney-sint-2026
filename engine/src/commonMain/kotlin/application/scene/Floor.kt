package com.github.zev88.juneygift.engine.application.scene

class Floor(
    private val body: Body,
    private val widthInCells: Int,
    private val heightInCells: Int,
    private val walls: Set<CellPosition>,
) {
    val cellSize get() = body.cellSize

    fun feetAt(position: CellPosition) = body.feetAt(position)

    fun positionsWithFeetOn(cell: CellPosition) = body.positionsWithFeetOn(cell)

    fun canStand(position: CellPosition, obstacles: Set<CellPosition>) =
        body.cellsAt(position).all(::isInside) && body.feetAt(position).none { it in walls || it in obstacles }

    fun spotsBeside(position: CellPosition): Map<CellPosition, Direction> =
        Direction.entries.associateBy { body.besides(position, it) }

    private fun isInside(cell: CellPosition) = cell.column in 0..<widthInCells && cell.row in 0..<heightInCells
}
