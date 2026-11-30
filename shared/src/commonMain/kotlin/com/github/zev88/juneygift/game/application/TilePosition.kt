package com.github.zev88.juneygift.game.application

data class TilePosition(val column: Int, val row: Int) {
    fun next(direction: Direction) = TilePosition(column + direction.columnStep, row + direction.rowStep)
}
