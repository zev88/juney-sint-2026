@file:OptIn(ExperimentalWasmJsInterop::class)

package com.github.zev88.juneygift.engine.adapter.browser

import kotlin.js.Promise

external class Audio(src: String) : JsAny {
    var loop: Boolean
    fun play(): Promise<JsAny?>
    fun pause()
}

external interface Storage : JsAny {
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
}

external val sessionStorage: Storage
