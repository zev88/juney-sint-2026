package com.github.zev88.juneygift.engine.spi

import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.api.Settings

interface Memory {
    fun recallSettings(): Settings?
    fun rememberSettings(settings: Settings)
    fun recallProgress(): Progress?
    fun rememberProgress(progress: Progress)
}
