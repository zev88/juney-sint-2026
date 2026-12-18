package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat
import kotlin.time.Duration

class TitleMenu(
    private val texts: Map<Language, TitleTexts>,
    initialSettings: Settings,
    private val whenChanged: (Settings) -> Unit,
) : TitleScreen {
    private val heldButtons = mutableSetOf<Button>()
    private val settingOptions = listOf(Music(), Instructions(), LanguageChoice())
    private var selected = 0
    private var mode: Mode = Browsing()
    private var entrance = Entrance(listOf(Beginning(TitleTexts::start) {}), leave = {})
    private var settings = initialSettings
        set(value) {
            field = value
            whenChanged(value)
        }

    private val currentTexts get() = texts.getValue(settings.language)
    private val options get() = entrance.choices + settingOptions

    override fun press(button: Button) {
        if (heldButtons.add(button)) mode.press(button)
    }

    override fun release(button: Button) {
        heldButtons.remove(button)
    }

    override fun advance(elapsed: Duration) = mode.advance(elapsed)

    override fun showTitle(onStart: () -> Unit) = show(Entrance(listOf(Beginning(TitleTexts::start, onStart)), leave = {}))

    override fun showSavedTitle(onContinue: () -> Unit, onStart: () -> Unit) = show(
        Entrance(listOf(Beginning(TitleTexts::resume, onContinue), Beginning(TitleTexts::startOver, onStart)), leave = {}),
    )

    override fun showPause(onResume: () -> Unit) = show(Entrance(listOf(Beginning(TitleTexts::resume, onResume)), leave = onResume))

    override fun view() = TitleView(
        title = currentTexts.title,
        subtitle = currentTexts.subtitle,
        year = currentTexts.year,
        options = options.map(Option::label),
        selected = selected,
        dialog = mode.dialog,
        settings = settings,
    )

    private fun show(newEntrance: Entrance) {
        entrance = newEntrance
        selected = 0
        mode = Browsing()
    }

    private class Entrance(val choices: List<Option>, val leave: () -> Unit) {
        fun beginWith(selected: Option) = (selected.takeIf(choices::contains) ?: choices.first()).choose()
    }

    private interface Mode {
        val dialog: DialogView?
        fun press(button: Button)
        fun advance(elapsed: Duration)
    }

    private inner class Browsing : Mode {
        override val dialog = null
        private val commands: Map<Button, () -> Unit> = mapOf(
            Button.Up to { move(-1) },
            Button.Down to { move(1) },
            Button.Left to { options[selected].toggle() },
            Button.Right to { options[selected].toggle() },
            Button.Action to { options[selected].choose() },
            Button.Back to { entrance.leave() },
            Button.Cancel to { entrance.leave() },
            Button.Start to { entrance.beginWith(options[selected]) },
        )

        override fun press(button: Button) = commands[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) = Unit

        private fun move(step: Int) {
            selected = (selected + step).mod(options.size)
        }
    }

    private inner class Reading(private val text: Dialog) : Mode {
        private val commands: Map<Button, () -> Unit> = mapOf(Button.Action to ::proceed, Button.Back to ::close, Button.Cancel to ::close)

        override val dialog get() = text.view()

        override fun press(button: Button) = commands[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) = text.advance(elapsed)

        private fun proceed() = text.proceed(::close)

        private fun close() {
            mode = Browsing()
        }
    }

    private interface Option {
        fun label(): String
        fun toggle()
        fun choose()
    }

    private inner class Beginning(private val label: (TitleTexts) -> String, private val begin: () -> Unit) : Option {
        override fun label() = label(currentTexts)
        override fun toggle() = Unit
        override fun choose() = begin()
    }

    private inner class Music : Option {
        override fun label() = currentTexts.music.labelFor(settings.music)
        override fun choose() = toggle()
        override fun toggle() {
            settings = settings.copy(music = !settings.music)
        }
    }

    private inner class Instructions : Option {
        override fun label() = currentTexts.instructions
        override fun toggle() = Unit
        override fun choose() {
            mode = Reading(Dialog(currentTexts.instructionsText, DialogFormat.GAME_BOY))
        }
    }

    private inner class LanguageChoice : Option {
        override fun label() = currentTexts.language
        override fun choose() = toggle()
        override fun toggle() {
            val languages = Language.entries
            settings = settings.copy(language = languages[(settings.language.ordinal + 1) % languages.size])
        }
    }
}
