package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.api.Button
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.GameView
import kotlin.time.Duration

class GameSession(private var scene: Scene, private val player: Player, private val world: World) : Game {
    private val controls = Controls()
    private var dialog: Dialog? = null
    private var transition: SceneTransition? = null
    private var playerCell = player.cell

    override fun press(button: Button) {
        val isNewPress = controls.press(button)
        if (isNewPress && button == Button.Action && transition == null) act()
    }

    override fun release(button: Button) = controls.release(button)

    override fun advance(elapsed: Duration) {
        val ongoingTransition = transition
        val openDialog = dialog
        when {
            ongoingTransition != null -> advanceTransition(ongoingTransition, elapsed)
            openDialog != null -> openDialog.advance(elapsed)
            else -> walk(elapsed)
        }
        controls.forgetTaps()
    }

    override fun view() = GameView(scene.view(), player.view(), dialog?.view(), transition?.darkness() ?: 0f)

    private fun walk(elapsed: Duration) {
        player.advance(elapsed, controls.intendedDirection(), scene)
        val reachedCell = player.cell.takeIf { it != playerCell }
        playerCell = player.cell
        val destination = reachedCell?.let(scene::exitAt) ?: return
        transition = SceneTransition(world.entranceTo(destination))
    }

    private fun advanceTransition(ongoingTransition: SceneTransition, elapsed: Duration) {
        ongoingTransition.advance(elapsed)?.let(::enter)
        if (ongoingTransition.isFinished) transition = null
    }

    private fun enter(entrance: Entrance) {
        scene = entrance.scene
        player.appearAt(entrance.spawnPoint)
        playerCell = player.cell
    }

    private fun act() {
        val openDialog = dialog
        if (openDialog != null) {
            openDialog.proceed()
            if (openDialog.isFinished) dialog = null
            return
        }
        if (!player.isIdle) return
        dialog = scene.inspectableAt(player.facedTile())?.openDialog()?.takeUnless { it.isFinished }
    }
}
