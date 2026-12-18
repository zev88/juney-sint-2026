package com.github.zev88.juneygift.engine.adapter.storage

interface KeyValueStorage {
    fun read(key: String): String?
    fun write(key: String, value: String)
}
