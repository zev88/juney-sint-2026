@file:OptIn(ExperimentalWasmJsInterop::class)

package com.github.zev88.juneygift.engine.adapter.browser

object DocumentGestures : Gestures {
    private val gestures = listOf("pointerup", "touchend", "keydown", "click")

    override fun onEach(react: () -> Unit) = gestures.forEach { gesture -> document.addEventListener(gesture) { react() } }
}
