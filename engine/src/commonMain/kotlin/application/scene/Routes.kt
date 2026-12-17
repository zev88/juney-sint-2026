package com.github.zev88.juneygift.engine.application.scene

object Routes {
    fun find(from: CellPosition, canStand: (CellPosition) -> Boolean, isGoal: (CellPosition) -> Boolean): List<CellPosition> {
        val cameFrom = mutableMapOf<CellPosition, CellPosition>()
        val reached = mutableSetOf(from)
        val pending = ArrayDeque(listOf(from))
        while (pending.isNotEmpty()) {
            val position = pending.removeFirst()
            if (isGoal(position)) return pathTo(position, from, cameFrom)
            Direction.entries.map(position::next).filter(canStand).filter(reached::add).forEach { next ->
                cameFrom[next] = position
                pending.addLast(next)
            }
        }
        return emptyList()
    }

    private fun pathTo(goal: CellPosition, start: CellPosition, cameFrom: Map<CellPosition, CellPosition>) =
        generateSequence(goal) { cameFrom[it] }.takeWhile { it != start }.toList().reversed()
}
