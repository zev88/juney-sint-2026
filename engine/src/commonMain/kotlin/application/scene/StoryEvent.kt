package com.github.zev88.juneygift.engine.application.scene

class StoryEvent(private val cells: Set<CellPosition>, val name: String) {
    fun covers(position: CellPosition) = position in cells
}
