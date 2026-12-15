package com.github.zev88.juneygift.engine.application

class Inspectable(val name: String, private val cells: Set<CellPosition>, private val text: String) {
    fun covers(position: CellPosition) = position in cells

    fun openDialog() = Dialog(text.split(PAGE_BREAK).map(String::trim).filter(String::isNotEmpty))

    private companion object {
        val PAGE_BREAK = Regex("""\n\s*\n""")
    }
}
