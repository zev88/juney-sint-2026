package com.github.zev88.juneygift.game.application

class Inspectable(private val tiles: Set<TilePosition>, private val text: String) {
    fun covers(position: TilePosition) = position in tiles

    fun openDialog() = Dialog(text.split(PAGE_BREAK).map(String::trim).filter(String::isNotEmpty))

    private companion object {
        val PAGE_BREAK = Regex("""\n\s*\n""")
    }
}
