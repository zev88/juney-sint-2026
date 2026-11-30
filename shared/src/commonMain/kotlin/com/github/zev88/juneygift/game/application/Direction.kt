package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.Facing

enum class Direction(val columnStep: Int, val rowStep: Int, val facing: Facing) {
    Up(0, -1, Facing.Up),
    Down(0, 1, Facing.Down),
    Left(-1, 0, Facing.Left),
    Right(1, 0, Facing.Right),
}
