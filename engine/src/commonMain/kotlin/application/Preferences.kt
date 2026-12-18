package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Settings
import com.github.zev88.juneygift.engine.application.sound.Jukebox
import com.github.zev88.juneygift.engine.application.text.Translator
import com.github.zev88.juneygift.engine.spi.Memory

class Preferences(private val translator: Translator, private val jukebox: Jukebox, private val memory: Memory) {
    fun adopt(settings: Settings) {
        translator.speak(settings.language)
        jukebox.switch(settings.music)
        memory.rememberSettings(settings)
    }
}
