package com.github.zev88.juneygift.engine.application.text

import com.github.zev88.juneygift.engine.api.DialogView
import kotlin.time.Duration
import kotlin.time.DurationUnit

class Dialog(text: String, private val format: DialogFormat) {
    private val pages = format.pages(text)
    private var pageIndex = 0
    private var revealedCharacters = 0.0

    private val currentPage get() = pages[pageIndex]
    private val isPageComplete get() = revealedCharacters >= currentPage.length
    private val isLastPage get() = pageIndex == pages.lastIndex

    fun advance(elapsed: Duration) {
        revealedCharacters = (revealedCharacters + elapsed.toDouble(DurationUnit.SECONDS) * CHARACTERS_PER_SECOND)
            .coerceAtMost(currentPage.length.toDouble())
    }

    fun proceed(whenFinished: () -> Unit) {
        when {
            !isPageComplete -> revealedCharacters = currentPage.length.toDouble()
            isLastPage -> whenFinished()
            else -> {
                pageIndex++
                revealedCharacters = 0.0
            }
        }
    }

    fun view() = DialogView(
        page = currentPage,
        revealedCharacters = revealedCharacters.toInt(),
        isPageComplete = isPageComplete,
        hasMorePages = !isLastPage,
        columns = format.columns,
        lines = format.linesPerPage,
    )

    private companion object {
        const val CHARACTERS_PER_SECOND = 40.0
    }
}
