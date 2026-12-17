package com.github.zev88.juneygift.engine.application.scene

class Area(private val positions: Set<CellPosition>, val exits: Set<Exit>, val inspectables: Set<Inspectable>) {
    operator fun contains(position: CellPosition) = position in positions
}
