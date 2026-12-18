package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.MarkView
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat
import com.github.zev88.juneygift.engine.application.text.Phrases

class Inspectable(val name: String, val cells: Set<CellPosition>, val line: Line) {
    private val hints = mutableListOf<Line>()

    fun covers(position: CellPosition) = position in cells

    fun reveal(hint: Line) {
        hints += hint
    }

    fun openDialog(phrases: Phrases) =
        Dialog((listOf(line) + hints).joinToString(PAGE_BREAK) { it.readWith(phrases) }, DialogFormat.GAME_BOY)

    fun mark() = MarkView(
        column = (cells.minOf(CellPosition::column) + cells.maxOf(CellPosition::column) + 1) / 2f,
        row = cells.minOf(CellPosition::row).toFloat(),
    )

    private companion object {
        const val PAGE_BREAK = "\n\n"
    }
}
