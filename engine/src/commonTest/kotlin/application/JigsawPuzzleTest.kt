package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.FrameCell
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat
import kotlin.random.Random
import kotlin.test.*

class JigsawPuzzleTest {
    private var done = 0
    private val unread = JigsawPuzzle(Random(7), Dialog("Move the pieces.", DialogFormat.GAME_BOY)) {}
    private val puzzle = JigsawPuzzle(Random(7), Dialog("Move the pieces.", DialogFormat.GAME_BOY)) { done++ }

    init {
        tap(Button.Action)
        tap(Button.Action)
    }

    @Test
    fun theInstructionsComeFirst() {
        assertEquals("Move the pieces.", unread.view().dialog?.page)
    }

    @Test
    fun theCursorWaitsUntilTheInstructionsAreRead() {
        unread.press(Button.Right)
        unread.release(Button.Right)

        assertEquals(FrameCell(0, 0), unread.view().cursor)
    }

    @Test
    fun readingTheInstructionsStartsThePuzzle() {
        tap(Button.Right)

        assertNull(puzzle.view().dialog)
        assertEquals(FrameCell(1, 0), puzzle.view().cursor)
    }

    @Test
    fun theNinePiecesStartScatteredAroundTheBoard() {
        val pieces = puzzle.view().pieces

        assertEquals((0..8).toList(), pieces.map { it.piece }.sorted())
        assertTrue(pieces.all { it.cell.column in setOf(0, 4) || it.cell.row in setOf(0, 4) })
    }

    @Test
    fun theCursorStaysInsideTheFrame() {
        tap(Button.Up)
        tap(Button.Left)

        assertEquals(FrameCell(0, 0), puzzle.view().cursor)
    }

    @Test
    fun aPieceCanBePickedUpAndDroppedElsewhere() {
        val piece = pieceAt(firstRingCell())
        moveCursorTo(firstRingCell())
        tap(Button.Action)
        assertEquals(piece, puzzle.view().heldPiece)

        moveCursorTo(FrameCell(2, 2))
        tap(Button.Action)

        assertNull(puzzle.view().heldPiece)
        assertEquals(piece, pieceAt(FrameCell(2, 2)))
    }

    @Test
    fun droppingOnAnotherPieceSwapsThem() {
        val (first, second) = puzzle.view().pieces.take(2)
        moveCursorTo(first.cell)
        tap(Button.Action)

        moveCursorTo(second.cell)
        tap(Button.Action)

        assertEquals(first.piece, pieceAt(second.cell))
        assertEquals(second.piece, puzzle.view().heldPiece)
    }

    @Test
    fun backPutsTheHeldPieceWhereItWas() {
        val start = firstRingCell()
        val piece = pieceAt(start)
        moveCursorTo(start)
        tap(Button.Action)
        moveCursorTo(FrameCell(2, 2))

        tap(Button.Back)

        assertNull(puzzle.view().heldPiece)
        assertEquals(piece, pieceAt(start))
    }

    @Test
    fun placingEveryPieceAtHomeSolvesIt() {
        solve()

        assertTrue(puzzle.view().isSolved)
        assertEquals(0, done)
    }

    @Test
    fun onlyAPieceInItsOwnPlaceCountsAsHome() {
        assertTrue(puzzle.view().pieces.none { it.isHome })
        val piece = pieceAt(firstRingCell())!!
        moveCursorTo(firstRingCell())
        tap(Button.Action)
        moveCursorTo(FrameCell(1 + piece % 3, 1 + piece / 3))
        tap(Button.Action)

        assertEquals(listOf(piece), puzzle.view().pieces.filter { it.isHome }.map { it.piece })
    }

    @Test
    fun afterSolvingActionFinishes() {
        solve()

        tap(Button.Action)

        assertEquals(1, done)
    }

    @Test
    fun anUnsolvedPuzzleDoesNotFinish() {
        moveCursorTo(FrameCell(2, 2))
        tap(Button.Action)

        assertFalse(puzzle.view().isSolved)
        assertEquals(0, done)
    }

    private fun solve() {
        (0..8).forEach { piece ->
            val cell = puzzle.view().pieces.first { it.piece == piece }.cell
            moveCursorTo(cell)
            tap(Button.Action)
            moveCursorTo(FrameCell(1 + piece % 3, 1 + piece / 3))
            tap(Button.Action)
        }
    }

    private fun firstRingCell() = puzzle.view().pieces.first().cell

    private fun pieceAt(cell: FrameCell) = puzzle.view().pieces.firstOrNull { it.cell == cell }?.piece

    private fun moveCursorTo(target: FrameCell) {
        repeat(4) { tap(Button.Left) }
        repeat(4) { tap(Button.Up) }
        repeat(target.column) { tap(Button.Right) }
        repeat(target.row) { tap(Button.Down) }
    }

    private fun tap(button: Button) {
        puzzle.press(button)
        puzzle.release(button)
    }
}
