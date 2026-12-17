package com.github.zev88.juneygift.engine.application.scene

import com.github.zev88.juneygift.engine.application.character.Npc

class VisitRehearsal(private val floor: Floor, private val cast: Cast, private val landmarks: Landmarks) {
    fun stuckVisits(): List<Visit> = landmarks.visits.filterNot(::playsOut)

    private fun playsOut(visit: Visit): Boolean {
        val visitor = cast.named(visit.visitor) ?: return false
        val exit = landmarks.exitNamed(visit.leaveBy) ?: return false
        cast.objectNamed(visit.reveals) ?: return false
        val playerSpots = visit.cells.flatMap(floor::positionsWithFeetOn).toSet()
            .filter { floor.canStand(it, cast.occupiedCells()) }
        return playerSpots.all { player -> canComeAndGo(visitor, exit, player) }
    }

    private fun canComeAndGo(visitor: Npc, exit: Exit, player: CellPosition): Boolean {
        val obstacles = cast.cellsAround(visitor) + floor.feetAt(player)
        val canStand = { position: CellPosition -> floor.canStand(position, obstacles) }
        val meetingSpots = floor.spotsBeside(player).keys
        val meeting = Routes.find(visitor.cell, canStand) { it in meetingSpots }.lastOrNull()
            ?: visitor.cell.takeIf { it in meetingSpots }
            ?: return false
        return Routes.find(meeting, canStand) { position -> floor.feetAt(position).any(exit::covers) }.isNotEmpty()
    }
}
