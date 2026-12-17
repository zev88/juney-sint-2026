package com.github.zev88.juneygift.engine.api

import kotlin.time.Duration

interface Console : Controllable {
    fun advance(elapsed: Duration)
    fun view(): ConsoleView
}

sealed interface ConsoleView

data class TitleShown(val title: TitleView) : ConsoleView

data class GameShown(val game: GameView) : ConsoleView

data class PuzzleShown(val puzzle: PuzzleView) : ConsoleView
