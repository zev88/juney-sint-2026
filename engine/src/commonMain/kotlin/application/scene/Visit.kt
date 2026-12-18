package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.application.character.Npc
import com.github.zev88.juneygift.engine.application.text.Letter
import com.github.zev88.juneygift.engine.application.text.Phrases

class Visit(
    val cells: Set<CellPosition>,
    val visitor: String,
    private val letter: String,
    val event: String,
    private val farewell: String,
    val leaveBy: String,
    val reveals: String,
    private val hint: String,
) {
    fun covers(position: CellPosition) = position in cells

    fun letterWith(phrases: Phrases) = Letter(phrases.line(letter))

    fun farewellBy(visitor: Npc, phrases: Phrases) = visitor.say(farewell, phrases)

    fun lineKeys() = setOf(letter, farewell, hint)

    fun endIn(cast: Cast) {
        cast.named(visitor)?.let(cast::depart)
        cast.mark(reveals, Remark(hint))
    }
}
