package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.application.text.Phrases

interface Line {
    val key: String
    fun readWith(phrases: Phrases): String
}

class Remark(override val key: String) : Line {
    override fun readWith(phrases: Phrases) = phrases.line(key)
}

class Speech(private val speaker: String, override val key: String) : Line {
    override fun readWith(phrases: Phrases) = "$speaker: ${phrases.line(key)}"
}
