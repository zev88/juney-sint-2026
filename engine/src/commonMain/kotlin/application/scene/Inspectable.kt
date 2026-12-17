package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.MarkView
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat

class Inspectable(val name: String, val cells: Set<CellPosition>, private val text: String) {
    fun covers(position: CellPosition) = position in cells

    fun openDialog() = Dialog(text, DialogFormat.GAME_BOY)

    fun mark() = MarkView(
        column = (cells.minOf(CellPosition::column) + cells.maxOf(CellPosition::column) + 1) / 2f,
        row = cells.minOf(CellPosition::row).toFloat(),
    )
}
