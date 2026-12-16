package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.PlayerView
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Player(private var position: CellPosition, facing: Direction) {
    var facing = facing
        private set

    private var step: Step? = null
    private var turnHesitation: Duration? = null
    private var pixelsWalked = 0

    val isIdle get() = step == null

    val cell get() = position

    fun facedTile() = position.next(facing)

    fun appearAt(spawnPoint: SpawnPoint) {
        position = spawnPoint.position
        facing = spawnPoint.facing ?: facing
        step = null
        turnHesitation = null
    }

    fun advance(elapsed: Duration, intent: Direction?, scene: Scene) {
        val current = step
        if (current == null) {
            respondWhileStanding(elapsed, intent, scene)
            return
        }
        val leftover = current.advance(elapsed)
        if (!current.isComplete) return
        position = current.destination
        pixelsWalked += current.lengthInPixels
        step = null
        if (intent != null) {
            facing = intent
            walk(scene, leftover)
        }
    }

    fun view(): PlayerView {
        val current = step
        return PlayerView(
            column = current?.column() ?: position.column.toFloat(),
            row = current?.row() ?: position.row.toFloat(),
            facing = facing.facing,
            walkFrame = walkFrame(),
        )
    }

    private fun respondWhileStanding(elapsed: Duration, intent: Direction?, scene: Scene) {
        when {
            intent == null -> turnHesitation = null
            intent != facing -> turnTowards(intent)
            isHesitating(elapsed) -> Unit
            else -> walk(scene, Duration.ZERO)
        }
    }

    private fun turnTowards(direction: Direction) {
        facing = direction
        turnHesitation = Duration.ZERO
    }

    private fun isHesitating(elapsed: Duration): Boolean {
        val hesitation = turnHesitation ?: return false
        val total = hesitation + elapsed
        turnHesitation = total.takeIf { it < TURN_HESITATION }
        return turnHesitation != null
    }

    private fun walk(scene: Scene, headStart: Duration) {
        val destination = position.next(facing)
        if (!scene.isWalkable(destination)) return
        step = Step(position, destination, scene.cellSize).also { it.advance(headStart) }
    }

    private fun walkFrame(): Int {
        val current = step ?: return STANDING_FRAME
        val distance = pixelsWalked + current.pixelsCovered()
        val stride = (distance / STRIDE_LENGTH).toInt()
        val isMidStride = distance % STRIDE_LENGTH < STRIDE_LENGTH / 2
        return if (isMidStride) FIRST_STRIDE_FRAME + stride % 2 else STANDING_FRAME
    }

    private companion object {
        val TURN_HESITATION = 90.milliseconds
        const val STRIDE_LENGTH = 16f
        const val STANDING_FRAME = 0
        const val FIRST_STRIDE_FRAME = 1
    }
}
