package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.text.Dialog
import kotlin.random.Random
import kotlin.time.Duration

class JigsawPuzzle(scatter: Random, instructions: Dialog, private val whenDone: () -> Unit) : Controllable {
    private val heldButtons = mutableSetOf<Button>()
    private val placed = mutableMapOf<FrameCell, Int>()
    private var cursor = FrameCell(0, 0)
    private var hand: Hand = EmptyHand()
    private var stage: Stage = Reading(instructions)

    init {
        RING.shuffled(scatter).zip(PIECES).forEach { (cell, piece) -> placed[cell] = piece }
    }

    override fun press(button: Button) {
        if (heldButtons.add(button)) stage.press(button)
    }

    override fun release(button: Button) {
        heldButtons.remove(button)
    }

    fun advance(elapsed: Duration) = stage.advance(elapsed)

    fun view() = PuzzleView(
        frameSize = FRAME_SIZE,
        boardSize = BOARD_SIZE,
        pieces = placed.map { (cell, piece) -> PlacedPiece(piece, cell, cell == home(piece)) },
        cursor = cursor,
        heldPiece = hand.piece,
        isSolved = stage.isSolved,
        dialog = stage.dialog,
    )

    private fun checkSolved() {
        if (PIECES.all { placed[home(it)] == it }) stage = Solved()
    }

    private interface Stage {
        val isSolved: Boolean
        val dialog: DialogView? get() = null
        fun press(button: Button)
        fun advance(elapsed: Duration) = Unit
    }

    private inner class Reading(private val instructions: Dialog) : Stage {
        override val isSolved = false
        override val dialog get() = instructions.view()
        private val commands: Map<Button, () -> Unit> = mapOf(Button.Action to { instructions.proceed { stage = Solving() } })

        override fun press(button: Button) = commands[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) = instructions.advance(elapsed)
    }

    private inner class Solving : Stage {
        override val isSolved = false
        private val commands: Map<Button, () -> Unit> = mapOf(
            Button.Up to { move(0, -1) },
            Button.Down to { move(0, 1) },
            Button.Left to { move(-1, 0) },
            Button.Right to { move(1, 0) },
            Button.Action to { hand.act() },
            Button.Back to { hand.putBack() },
        )

        override fun press(button: Button) = commands[button]?.invoke() ?: Unit

        private fun move(columns: Int, rows: Int) {
            cursor = FrameCell(
                (cursor.column + columns).coerceIn(0, FRAME_SIZE - 1),
                (cursor.row + rows).coerceIn(0, FRAME_SIZE - 1),
            )
        }
    }

    private inner class Solved : Stage {
        override val isSolved = true
        private val commands: Map<Button, () -> Unit> = mapOf(Button.Action to whenDone)

        override fun press(button: Button) = commands[button]?.invoke() ?: Unit
    }

    private interface Hand {
        val piece: Int?
        fun act()
        fun putBack()
    }

    private inner class EmptyHand : Hand {
        override val piece = null

        override fun act() {
            placed.remove(cursor)?.let { hand = Holding(it, cursor) }
        }

        override fun putBack() = Unit
    }

    private inner class Holding(override val piece: Int, private val from: FrameCell) : Hand {
        override fun act() {
            val other = placed.put(cursor, piece)
            hand = other?.let { Holding(it, from) } ?: EmptyHand()
            checkSolved()
        }

        override fun putBack() {
            placed[from] = piece
            hand = EmptyHand()
            checkSolved()
        }
    }

    private companion object {
        const val FRAME_SIZE = 5
        const val BOARD_SIZE = 3
        val PIECES = 0..<BOARD_SIZE * BOARD_SIZE
        val CELLS = (0..<FRAME_SIZE).flatMap { row -> (0..<FRAME_SIZE).map { column -> FrameCell(column, row) } }
        val RING = CELLS.filter { it.column in setOf(0, FRAME_SIZE - 1) || it.row in setOf(0, FRAME_SIZE - 1) }

        fun home(piece: Int) = FrameCell(1 + piece % BOARD_SIZE, 1 + piece / BOARD_SIZE)
    }
}
