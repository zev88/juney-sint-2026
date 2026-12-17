package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.application.scene.Direction
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

interface Routine {
    val facing: Direction
    fun advance(elapsed: Duration)
}

class StandingStill(override val facing: Direction) : Routine {
    override fun advance(elapsed: Duration) = Unit
}

class Dance(firstMove: Direction) : Routine {
    private var move = SPIN.indexOf(firstMove)
    private var sinceLastMove = Duration.ZERO

    override val facing get() = SPIN[move]

    override fun advance(elapsed: Duration) {
        sinceLastMove += elapsed
        while (sinceLastMove >= BEAT) {
            sinceLastMove -= BEAT
            move = (move + 1) % SPIN.size
        }
    }

    companion object {
        val BEAT = 400.milliseconds
        private val SPIN = listOf(Direction.Down, Direction.Left, Direction.Up, Direction.Right)
    }
}
