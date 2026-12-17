package com.github.zev88.juneygift.engine.application.scene

data class Destination(val sceneName: String, val spawnPoint: String)

class Exit(val name: String, private val cells: Set<CellPosition>, val destination: Destination) {
    fun covers(position: CellPosition) = position in cells
}
