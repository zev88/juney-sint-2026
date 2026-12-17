package com.github.zev88.juneygift.engine.application.text

class DialogFormat(val columns: Int, val linesPerPage: Int) {
    private val wrapper = TextWrapper(columns)

    fun pages(text: String): List<String> =
        text.split(PAGE_BREAK)
            .map(String::trim)
            .filter(String::isNotEmpty)
            .flatMap { paragraph -> wrapper.wrap(paragraph).chunked(linesPerPage) }
            .map { lines -> lines.joinToString(LINE_BREAK) }

    companion object {
        val GAME_BOY = DialogFormat(columns = 17, linesPerPage = 2)
        private val PAGE_BREAK = Regex("""\n\s*\n""")
        private const val LINE_BREAK = "\n"
    }
}
