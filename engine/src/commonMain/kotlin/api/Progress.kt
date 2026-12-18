package com.github.zev88.juneygift.engine.api

data class Progress(
    val scene: String,
    val column: Int,
    val row: Int,
    val facing: Facing,
    val finished: Set<String>,
)
