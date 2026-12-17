package com.github.zev88.juneygift.engine.application.text

import com.github.zev88.juneygift.engine.api.LetterView

class Letter(text: String) {
    private val pages = text.split(STANZA_BREAK)
        .map(String::trim)
        .chunked(STANZAS_PER_PAGE)
        .map { stanzas -> stanzas.joinToString(STANZA_BREAK).lines() }
    private var pageIndex = 0

    fun turn(whenRead: () -> Unit) {
        when (pageIndex) {
            pages.lastIndex -> whenRead()
            else -> pageIndex++
        }
    }

    fun view() = LetterView(pages[pageIndex], hasMorePages = pageIndex < pages.lastIndex)

    private companion object {
        const val STANZA_BREAK = "\n\n"
        const val STANZAS_PER_PAGE = 2
    }
}
