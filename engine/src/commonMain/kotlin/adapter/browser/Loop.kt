package com.github.zev88.juneygift.engine.adapter.browser

interface Loop {
    val isPaused: Boolean

    fun play()

    fun pause()
}
