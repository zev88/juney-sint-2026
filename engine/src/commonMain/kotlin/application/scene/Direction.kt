package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.api.Facing

enum class Direction(val columnStep: Int, val rowStep: Int, val facing: Facing) {
    Up(0, -1, Facing.Up),
    Down(0, 1, Facing.Down),
    Left(-1, 0, Facing.Left),
    Right(1, 0, Facing.Right),
    ;

    fun opposite(): Direction = when (this) {
        Up -> Down
        Down -> Up
        Left -> Right
        Right -> Left
    }

    companion object {
        fun facing(facing: Facing): Direction = entries.first { it.facing == facing }
    }
}
