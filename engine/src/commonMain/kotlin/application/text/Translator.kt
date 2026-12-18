package com.github.zev88.juneygift.engine.application.text

import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.spi.Phrasebook

class Translator(private val books: Map<Language, Phrasebook>, private var language: Language) : Phrases {
    override fun line(key: String) = books.getValue(language).lines[key] ?: key

    fun speak(language: Language) {
        this.language = language
    }

    fun titles() = books.mapValues { (_, book) -> book.title }

    fun puzzleInstructions() = books.getValue(language).puzzle.instructions

    fun missingLines(keys: Set<String>): Map<Language, Set<String>> =
        books.mapValues { (_, book) -> keys - book.lines.keys }.filterValues { it.isNotEmpty() }

    fun unusedLines(keys: Set<String>): Map<Language, Set<String>> =
        books.mapValues { (_, book) -> book.lines.keys - keys }.filterValues { it.isNotEmpty() }
}
