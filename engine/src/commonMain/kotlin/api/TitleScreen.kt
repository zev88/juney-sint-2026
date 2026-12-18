package com.github.zev88.juneygift.engine.api

import kotlin.time.Duration

interface TitleScreen : Controllable {
    fun advance(elapsed: Duration)
    fun view(): TitleView
    fun showTitle(onStart: () -> Unit)
    fun showSavedTitle(onContinue: () -> Unit, onStart: () -> Unit)
    fun showPause(onResume: () -> Unit)
}

enum class Language(val code: String) { English("en"), Dutch("nl") }

data class Settings(val language: Language, val music: Boolean)

data class TitleTexts(
    val title: String,
    val subtitle: String,
    val year: String,
    val start: String,
    val startOver: String,
    val resume: String,
    val music: Switch,
    val instructions: String,
    val language: String,
    val instructionsText: String,
)

data class Switch(private val on: String, private val off: String) {
    fun labelFor(isOn: Boolean) = if (isOn) on else off
}

data class TitleView(
    val title: String,
    val subtitle: String,
    val year: String,
    val options: List<String>,
    val selected: Int,
    val dialog: DialogView?,
    val settings: Settings,
)
