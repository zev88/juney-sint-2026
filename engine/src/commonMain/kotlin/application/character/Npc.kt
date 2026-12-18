package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.api.NpcView
import com.github.zev88.juneygift.engine.application.scene.Body
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Inspectable
import com.github.zev88.juneygift.engine.application.scene.Speech
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat
import com.github.zev88.juneygift.engine.application.text.Phrases
import kotlin.time.Duration

class Npc(
    val name: String,
    private var position: CellPosition,
    val spritePath: String,
    private val routine: Routine,
    private val body: Body,
    private val speech: String,
) {
    private var behaviour: Behaviour = Idle(routine)
    private var pixelsWalked = 0

    var inspectable = inspectableAt(position)
        private set

    val cell get() = position

    fun advance(elapsed: Duration) = behaviour.advance(elapsed)

    fun say(key: String, phrases: Phrases) = Dialog(Speech(name, key).readWith(phrases), DialogFormat.GAME_BOY)

    fun turnTowards(speaker: Direction) {
        behaviour = Idle(StandingStill(speaker.opposite()))
    }

    fun turnBack() {
        behaviour = Idle(routine)
    }

    fun becomeAlerted() {
        behaviour = Alerted(behaviour.facing)
    }

    fun follow(route: List<CellPosition>, whenArrived: () -> Unit) {
        behaviour = Following(route, behaviour.facing, whenArrived)
    }

    fun view() = NpcView(
        column = behaviour.column(),
        row = behaviour.row(),
        facing = behaviour.facing.facing,
        spritePath = spritePath,
        walkFrame = behaviour.walkFrame(),
        isAlerted = behaviour.isAlerted,
    )

    private fun inspectableAt(cell: CellPosition) = Inspectable(name, body.feetAt(cell), Speech(name, speech))

    private interface Behaviour {
        val facing: Direction
        val isAlerted: Boolean
        fun advance(elapsed: Duration)
        fun column(): Float
        fun row(): Float
        fun walkFrame(): Int
    }

    private abstract inner class InPlace : Behaviour {
        override fun column() = position.column.toFloat()
        override fun row() = position.row.toFloat()
        override fun walkFrame() = STANDING_FRAME
    }

    private inner class Idle(private val routine: Routine) : InPlace() {
        override val facing get() = routine.facing
        override val isAlerted = false

        override fun advance(elapsed: Duration) = routine.advance(elapsed)
    }

    private inner class Alerted(override val facing: Direction) : InPlace() {
        override val isAlerted = true

        override fun advance(elapsed: Duration) = Unit
    }

    private inner class Following(
        route: List<CellPosition>,
        override var facing: Direction,
        private val whenArrived: () -> Unit,
    ) : Behaviour {
        private val remaining = ArrayDeque(route)
        private var step = nextStep()

        override val isAlerted = false

        override fun advance(elapsed: Duration) {
            val current = step ?: return arrive()
            val leftover = current.advance(elapsed)
            if (!current.isComplete) return
            position = current.destination
            inspectable = inspectableAt(position)
            pixelsWalked += current.lengthInPixels
            step = nextStep()?.also { it.advance(leftover) }
        }

        override fun column() = step?.column() ?: position.column.toFloat()
        override fun row() = step?.row() ?: position.row.toFloat()

        override fun walkFrame(): Int {
            val distance = pixelsWalked + (step?.pixelsCovered() ?: 0f)
            val isMidStride = step != null && distance % STRIDE_LENGTH < STRIDE_LENGTH / 2
            return if (isMidStride) FIRST_STRIDE_FRAME + (distance / STRIDE_LENGTH).toInt() % 2 else STANDING_FRAME
        }

        private fun nextStep(): Step? {
            val destination = remaining.removeFirstOrNull() ?: return null
            facing = Direction.entries.first { position.next(it) == destination }
            return Step(position, destination, body.cellSize)
        }

        private fun arrive() {
            behaviour = Idle(StandingStill(facing))
            whenArrived()
        }
    }

    private companion object {
        const val STRIDE_LENGTH = 16f
        const val STANDING_FRAME = 0
        const val FIRST_STRIDE_FRAME = 1
    }
}
