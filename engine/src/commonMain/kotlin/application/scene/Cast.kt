package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.application.character.Npc
import kotlin.time.Duration

class Cast(npcs: List<Npc>, private val objects: List<Inspectable>) {
    private val npcs = npcs.toMutableList()
    private val marked = mutableListOf<Inspectable>()

    val inspectables get() = npcs.map(Npc::inspectable) + objects

    fun occupiedCells() = cellsOf(npcs)

    fun cellsAround(walker: Npc) = cellsOf(npcs - walker)

    fun inspectableOn(feet: Set<CellPosition>): Inspectable? = inspectables.firstOrNull { feet.any(it::covers) }

    fun npcOn(feet: Set<CellPosition>): Npc? = npcs.firstOrNull { npc -> feet.any(npc.inspectable::covers) }

    fun named(name: String): Npc? = npcs.firstOrNull { it.name == name }

    fun objectNamed(name: String): Inspectable? = objects.firstOrNull { it.name == name }

    fun mark(name: String, hint: Line) {
        objectNamed(name)?.let { revealed ->
            revealed.reveal(hint)
            marked += revealed
        }
    }

    fun markViews() = marked.map(Inspectable::mark)

    fun depart(npc: Npc) {
        npcs.remove(npc)
    }

    fun advance(elapsed: Duration) = npcs.forEach { it.advance(elapsed) }

    fun views() = npcs.map(Npc::view)

    private fun cellsOf(members: List<Npc>) = members.flatMap { it.inspectable.cells }.toSet()
}
