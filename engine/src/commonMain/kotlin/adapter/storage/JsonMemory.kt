package com.github.zev88.juneygift.engine.adapter.storage

import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.api.Settings
import com.github.zev88.juneygift.engine.spi.Memory
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class JsonMemory(private val storage: KeyValueStorage) : Memory {
    override fun recallSettings(): Settings? = recall(SETTINGS_KEY, SettingsRecord.serializer())?.toSettings()

    override fun rememberSettings(settings: Settings) =
        remember(SETTINGS_KEY, SettingsRecord.serializer(), SettingsRecord(settings.language, settings.music))

    override fun recallProgress(): Progress? = recall(PROGRESS_KEY, ProgressRecord.serializer())?.toProgress()

    override fun rememberProgress(progress: Progress) = remember(
        PROGRESS_KEY,
        ProgressRecord.serializer(),
        ProgressRecord(progress.scene, progress.column, progress.row, progress.facing, progress.finished),
    )

    private fun <T> recall(key: String, serializer: KSerializer<T>): T? =
        storage.read(key)?.let { stored -> runCatching { json.decodeFromString(serializer, stored) }.getOrNull() }

    private fun <T> remember(key: String, serializer: KSerializer<T>, record: T) =
        storage.write(key, json.encodeToString(serializer, record))

    @Serializable
    private class SettingsRecord(val language: Language, val music: Boolean) {
        fun toSettings() = Settings(language, music)
    }

    @Serializable
    private class ProgressRecord(val scene: String, val column: Int, val row: Int, val facing: Facing, val finished: Set<String>) {
        fun toProgress() = Progress(scene, column, row, facing, finished)
    }

    private companion object {
        const val SETTINGS_KEY = "juney.settings"
        const val PROGRESS_KEY = "juney.progress"
        val json = Json
    }
}
