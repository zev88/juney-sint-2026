package com.github.zev88.juneygift.engine.application.scene

class Landmarks(
    val spawnPoints: Map<String, SpawnPoint>,
    val exits: List<Exit>,
    private val events: List<StoryEvent>,
    val visits: List<Visit>,
) {
    fun exitOn(feet: Set<CellPosition>): Exit? = exits.firstOrNull { feet.any(it::covers) }

    fun exitNamed(name: String): Exit? = exits.firstOrNull { it.name == name }

    fun eventOn(feet: Set<CellPosition>): String? = events.firstOrNull { feet.any(it::covers) }?.name

    fun visitOn(feet: Set<CellPosition>): Visit? = visits.firstOrNull { feet.any(it::covers) }

    fun visitsAmong(finished: Set<String>) = visits.filter { it.event in finished }
}
