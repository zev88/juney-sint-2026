package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.api.TitleScreen

interface Bookmark {
    fun offer(title: TitleScreen, game: Game, play: () -> Unit)
}

object NoBookmark : Bookmark {
    override fun offer(title: TitleScreen, game: Game, play: () -> Unit) = title.showTitle(play)
}

class SavedBookmark(private val progress: Progress) : Bookmark {
    override fun offer(title: TitleScreen, game: Game, play: () -> Unit) = title.showSavedTitle(
        onContinue = {
            game.resume(progress)
            play()
        },
        onStart = play,
    )
}
