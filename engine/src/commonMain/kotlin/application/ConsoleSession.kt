package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.*
import kotlin.time.Duration

class ConsoleSession(
    private val title: TitleScreen,
    private val game: Game,
    private val puzzles: PuzzleBox,
    bookmark: Bookmark,
) : Console {
    private var screen: Screen = OnTitle()
    private val events: Map<String, (() -> Unit) -> Unit> = mapOf(PUZZLE_EVENT to ::solvePuzzle)

    init {
        bookmark.offer(title, game, ::play)
        game.tell { event, afterwards -> events[event]?.invoke(afterwards) ?: afterwards() }
    }

    override fun press(button: Button) = screen.press(button)

    override fun release(button: Button) {
        title.release(button)
        game.release(button)
        screen.release(button)
    }

    override fun advance(elapsed: Duration) = screen.advance(elapsed)

    override fun view() = screen.view()

    private fun play() {
        screen = Playing()
    }

    private fun pause() {
        title.showPause(::play)
        screen = OnTitle()
    }

    private fun solvePuzzle(afterwards: () -> Unit) {
        screen = Puzzling(
            puzzles.open {
                play()
                afterwards()
            },
        )
    }

    private interface Screen {
        fun press(button: Button)
        fun release(button: Button)
        fun advance(elapsed: Duration)
        fun view(): ConsoleView
    }

    private inner class OnTitle : Screen {
        override fun press(button: Button) = title.press(button)
        override fun release(button: Button) = Unit
        override fun advance(elapsed: Duration) = title.advance(elapsed)
        override fun view() = TitleShown(title.view())
    }

    private inner class Playing : Screen {
        private val pauseButtons: Map<Button, () -> Unit> = mapOf(Button.Start to ::pause, Button.Cancel to ::closeDialogOrPause)

        override fun press(button: Button) = pauseButtons[button]?.invoke() ?: game.press(button)
        override fun release(button: Button) = Unit
        override fun advance(elapsed: Duration) = game.advance(elapsed)
        override fun view() = GameShown(game.view())

        private fun closeDialogOrPause() = game.view().dialog?.let { game.press(Button.Cancel) } ?: pause()
    }

    private inner class Puzzling(private val puzzle: JigsawPuzzle) : Screen {
        override fun press(button: Button) = puzzle.press(button)
        override fun release(button: Button) = puzzle.release(button)
        override fun advance(elapsed: Duration) = puzzle.advance(elapsed)
        override fun view() = PuzzleShown(puzzle.view())
    }

    companion object {
        const val PUZZLE_EVENT = "puzzle"
    }
}
