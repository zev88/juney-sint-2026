package com.github.zev88.juneygift.engine.api

data class FrameCell(val column: Int, val row: Int)

data class PlacedPiece(val piece: Int, val cell: FrameCell, val isHome: Boolean)

data class PuzzleView(
    val frameSize: Int,
    val boardSize: Int,
    val pieces: List<PlacedPiece>,
    val cursor: FrameCell,
    val heldPiece: Int?,
    val isSolved: Boolean,
    val dialog: DialogView?,
)
