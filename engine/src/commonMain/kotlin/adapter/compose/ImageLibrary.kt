package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap

class ImageLibrary(private val readFile: suspend (String) -> ByteArray) {
    private val images = mutableStateMapOf<String, ImageBitmap>()

    operator fun get(path: String): ImageBitmap? = images[path]

    @OptIn(ExperimentalResourceApi::class)
    suspend fun load(path: String, colorKey: ColorKey? = null) {
        if (path in images) return
        val decoded = readFile(path).decodeToImageBitmap()
        images[path] = colorKey?.applyTo(decoded) ?: decoded
    }

    suspend fun loadIfPresent(path: String) {
        runCatching { load(path) }
    }
}
