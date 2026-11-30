package com.github.zev88.juneygift.game.application

import com.github.zev88.juneygift.game.api.Button
import com.github.zev88.juneygift.game.api.Game
import com.github.zev88.juneygift.game.api.GameView
import kotlin.time.Duration

class GameSession(private val scene: Scene, private val player: Player) : Game {
    private val controls = Controls()
    private var dialog: Dialog? = null

    override fun press(button: Button) {
        val isNewPress = controls.press(button)
        if (isNewPress && button == Button.Action) act()
    }

    override fun release(button: Button) = controls.release(button)

    override fun advance(elapsed: Duration) {
        val openDialog = dialog
        if (openDialog != null) {
            openDialog.advance(elapsed)
        } else {
            player.advance(elapsed, controls.intendedDirection(), scene)
        }
        controls.forgetTaps()
    }

    override fun view() = GameView(scene.view(), player.view(), dialog?.view())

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
