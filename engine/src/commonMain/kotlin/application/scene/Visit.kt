package com.github.zev88.juneygift.engine.application.scene

class Visit(
    val cells: Set<CellPosition>,
    val visitor: String,
    val letter: String,
    val event: String,
    val farewell: String,
    val leaveBy: String,
    val reveals: String,
) {
    fun covers(position: CellPosition) = position in cells
}
