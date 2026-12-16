package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.NpcView

class Npc(
    val inspectable: Inspectable,
    private val position: CellPosition,
    private val pose: Direction,
    val spritePath: String,
) {
    private var facing = pose

    fun turnTowards(speaker: Direction) {
        facing = speaker.opposite()
    }

    fun turnBack() {
        facing = pose
    }

    fun view() = NpcView(position.column.toFloat(), position.row.toFloat(), facing.facing, spritePath)
}
