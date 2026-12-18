package com.github.zev88.juneygift.engine.adapter.browser

import com.github.zev88.juneygift.engine.adapter.storage.KeyValueStorage

object BrowserSessionStorage : KeyValueStorage {
    override fun read(key: String): String? = sessionStorage.getItem(key)

    override fun write(key: String, value: String) = sessionStorage.setItem(key, value)
}
