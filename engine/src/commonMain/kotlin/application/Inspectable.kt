package com.github.zev88.juneygift.engine.application

class Inspectable(val name: String, val cells: Set<CellPosition>, private val text: String) {
    fun covers(position: CellPosition) = position in cells

    fun openDialog() = Dialog(text)
}
