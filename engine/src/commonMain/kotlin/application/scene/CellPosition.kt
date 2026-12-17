package com.github.zev88.juneygift.engine.application.scene

data class CellPosition(val column: Int, val row: Int) {
    fun next(direction: Direction) = CellPosition(column + direction.columnStep, row + direction.rowStep)
}
