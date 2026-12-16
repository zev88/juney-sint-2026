package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.DialogView
import kotlin.time.Duration
import kotlin.time.DurationUnit

class Dialog(text: String, private val format: DialogFormat = DialogFormat.GAME_BOY) {
    private val pages = format.pages(text)
    private var pageIndex = 0
    private var revealedCharacters = 0.0

    val isFinished get() = pageIndex > pages.lastIndex

    private val currentPage get() = pages[pageIndex]
    private val isPageComplete get() = revealedCharacters >= currentPage.length

    fun advance(elapsed: Duration) {
        if (isFinished) return
        revealedCharacters = (revealedCharacters + elapsed.toDouble(DurationUnit.SECONDS) * CHARACTERS_PER_SECOND)
            .coerceAtMost(currentPage.length.toDouble())
    }

    fun proceed() {
        if (isPageComplete) {
            pageIndex++
            revealedCharacters = 0.0
        } else {
            revealedCharacters = currentPage.length.toDouble()
        }
    }

    fun view() = DialogView(
        page = currentPage,
        revealedCharacters = revealedCharacters.toInt(),
        isPageComplete = isPageComplete,
        hasMorePages = pageIndex < pages.lastIndex,
        columns = format.columns,
        lines = format.linesPerPage,
    )

    private companion object {
        const val CHARACTERS_PER_SECOND = 40.0
    }
}
