package com.github.zev88.juneygift.engine.api

fun interface Story {
    fun happen(event: String, afterwards: () -> Unit)
}
