package com.github.zev88.juneygift.engine.adapter.tiled

class ResourcePath(val value: String) {
    fun directory() = ResourcePath(value.substringBeforeLast('/', missingDelimiterValue = ""))

    fun resolve(relativePath: String): ResourcePath {
        val segments = ArrayDeque(value.split('/').filter(String::isNotEmpty))
        relativePath.split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> segments.removeLastOrNull()
                else -> segments.addLast(segment)
            }
        }
        return ResourcePath(segments.joinToString("/"))
    }
}
