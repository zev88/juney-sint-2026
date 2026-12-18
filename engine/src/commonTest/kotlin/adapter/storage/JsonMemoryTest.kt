package com.github.zev88.juneygift.engine.adapter.storage

import com.github.zev88.juneygift.engine.api.Facing
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.api.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JsonMemoryTest {
    private val storage = object : KeyValueStorage {
        val stored = mutableMapOf<String, String>()
        override fun read(key: String) = stored[key]
        override fun write(key: String, value: String) {
            stored[key] = value
        }
    }
    private val memory = JsonMemory(storage)

    @Test
    fun remembersNothingAtFirst() {
        assertNull(memory.recallSettings())
        assertNull(memory.recallProgress())
    }

    @Test
    fun remembersTheSettings() {
        memory.rememberSettings(Settings(Language.Dutch, music = false))

        assertEquals(Settings(Language.Dutch, music = false), JsonMemory(storage).recallSettings())
    }

    @Test
    fun remembersTheProgress() {
        val progress = Progress("awesome-space", 12, 40, Facing.Up, setOf("puzzle"))

        memory.rememberProgress(progress)

        assertEquals(progress, JsonMemory(storage).recallProgress())
    }

    @Test
    fun forgetsWhatItCannotRead() {
        storage.stored["juney.progress"] = "{ not json"

        assertNull(memory.recallProgress())
    }
}
