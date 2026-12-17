package com.github.zev88.juneygift.engine.application.text

class TextWrapper(private val maxColumns: Int) {

    fun wrap(text: String): List<String> = text.split('\n').flatMap(::wrapParagraph)

    private fun wrapParagraph(paragraph: String): List<String> {
        val lines = mutableListOf<String>()
        var currentLine = ""
        paragraph.split(' ').forEach { word ->
            val extendedLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (extendedLine.length <= maxColumns || currentLine.isEmpty()) {
                currentLine = extendedLine
            } else {
                lines += currentLine
                currentLine = word
            }
        }
        lines += currentLine
        return lines
    }
}
