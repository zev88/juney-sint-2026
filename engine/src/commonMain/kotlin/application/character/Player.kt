package com.github.zev88.juneygift.engine.application.character

import com.github.zev88.juneygift.engine.api.PlayerView
import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.application.scene.CellPosition
import com.github.zev88.juneygift.engine.application.scene.Direction
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.scene.SpawnPoint
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class Player(private var position: CellPosition, facing: Direction) {
    var facing = facing
        private set

    private var state: State = Standing()
    private var pixelsWalked = 0

    val cell get() = position

    fun whenStanding(action: (CellPosition) -> Unit) = state.whenStanding(action)

    fun face(direction: Direction) {
        facing = direction
    }

    fun appearAt(spawnPoint: SpawnPoint) {
        position = spawnPoint.position
        facing = spawnPoint.facing ?: facing
        state = Standing()
    }

    fun returnTo(progress: Progress) =
        appearAt(SpawnPoint(CellPosition(progress.column, progress.row), Direction.facing(progress.facing)))

    fun progressIn(sceneName: String, finished: Set<String>) =
        Progress(sceneName, position.column, position.row, facing.facing, finished)

    fun advance(elapsed: Duration, intent: Direction?, scene: Scene) = state.advance(elapsed, intent, scene)

    fun view() = PlayerView(
        column = state.column(),
        row = state.row(),
        facing = facing.facing,
        walkFrame = state.walkFrame(),
    )

    private fun turnTowards(direction: Direction) {
        facing = direction
        state = Turning()
    }

    private fun walk(scene: Scene, headStart: Duration) {
        val destination = position.next(facing)
        if (scene.isWalkable(destination)) state = Walking(Step(position, destination, scene.cellSize).also { it.advance(headStart) })
    }

    private interface State {
        fun advance(elapsed: Duration, intent: Direction?, scene: Scene)
        fun whenStanding(action: (CellPosition) -> Unit)
        fun column(): Float
        fun row(): Float
        fun walkFrame(): Int
    }

    private abstract inner class StandingStill : State {
        override fun whenStanding(action: (CellPosition) -> Unit) = action(position.next(facing))
        override fun column() = position.column.toFloat()
        override fun row() = position.row.toFloat()
        override fun walkFrame() = STANDING_FRAME
    }

    private inner class Standing : StandingStill() {
        override fun advance(elapsed: Duration, intent: Direction?, scene: Scene) = when (intent) {
            null -> Unit
            facing -> walk(scene, Duration.ZERO)
            else -> turnTowards(intent)
        }
    }

    private inner class Turning : StandingStill() {
        private var waited = Duration.ZERO

        override fun advance(elapsed: Duration, intent: Direction?, scene: Scene) {
            when (intent) {
                null -> state = Standing()
                facing -> wait(elapsed, scene)
                else -> turnTowards(intent)
            }
        }

        private fun wait(elapsed: Duration, scene: Scene) {
            waited += elapsed
            if (waited < TURN_HESITATION) return
            state = Standing()
            walk(scene, Duration.ZERO)
        }
    }

    private inner class Walking(private val step: Step) : State {
        override fun advance(elapsed: Duration, intent: Direction?, scene: Scene) {
            val leftover = step.advance(elapsed)
            if (!step.isComplete) return
            position = step.destination
            pixelsWalked += step.lengthInPixels
            state = Standing()
            intent?.let { keepWalking(it, scene, leftover) }
        }

        override fun whenStanding(action: (CellPosition) -> Unit) = Unit
        override fun column() = step.column()
        override fun row() = step.row()

        override fun walkFrame(): Int {
            val distance = pixelsWalked + step.pixelsCovered()
            val stride = (distance / STRIDE_LENGTH).toInt()
            val isMidStride = distance % STRIDE_LENGTH < STRIDE_LENGTH / 2
            return if (isMidStride) FIRST_STRIDE_FRAME + stride % 2 else STANDING_FRAME
        }

        private fun keepWalking(direction: Direction, scene: Scene, headStart: Duration) {
            facing = direction
            walk(scene, headStart)
        }
    }

    private companion object {
        val TURN_HESITATION = 90.milliseconds
        const val STRIDE_LENGTH = 16f
        const val STANDING_FRAME = 0
        const val FIRST_STRIDE_FRAME = 1
    }
}
