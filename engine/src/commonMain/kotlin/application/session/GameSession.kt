package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.*
import com.github.zev88.juneygift.engine.application.character.Npc
import com.github.zev88.juneygift.engine.application.character.Player
import com.github.zev88.juneygift.engine.application.scene.*
import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.Letter
import com.github.zev88.juneygift.engine.application.world.Entrance
import com.github.zev88.juneygift.engine.application.world.World
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class GameSession(
    private var scene: Scene,
    private val player: Player,
    private val world: World,
    private val backstage: Backstage,
) : Game {
    private val controls = Controls()
    private var mode: Mode = Exploring()
    private var clock = Duration.ZERO
    private var story = Story { _, afterwards -> afterwards() }
    private val happened = mutableSetOf<String>()
    private val finished = mutableSetOf<String>()

    init {
        backstage.enter(scene)
    }

    override fun press(button: Button) {
        if (controls.press(button)) mode.press(button)
    }

    override fun release(button: Button) = controls.release(button)

    override fun tell(story: Story) {
        this.story = story
    }

    override fun resume(progress: Progress) {
        happened += progress.finished
        finished += progress.finished
        world.settle(progress.finished)
        world.sceneNamed(progress.scene)?.let { saved ->
            scene = saved
            player.returnTo(progress)
        }
        backstage.enter(scene)
    }

    override fun advance(elapsed: Duration) {
        backstage.startMusic()
        clock += elapsed
        scene.advance(elapsed)
        mode.advance(elapsed)
        controls.forgetTaps()
    }

    override fun view() = GameView(
        scene = scene.view(),
        player = player.view(),
        dialog = mode.dialog,
        letter = mode.letter,
        npcs = scene.npcViews(),
        marks = scene.markViews(),
        darkness = mode.darkness,
        clock = clock,
    )

    private fun explore() {
        mode = Exploring()
    }

    private fun happenOnce(event: String, happen: () -> Unit) {
        if (happened.add(event)) happen()
    }

    private fun finish(event: String) {
        finished += event
        remember()
    }

    private fun remember() = backstage.remember(player.progressIn(world.nameOf(scene), finished.toSet()))

    private interface Mode {
        val dialog: DialogView?
        val letter: LetterView?
        val darkness: Float
        fun press(button: Button)
        fun advance(elapsed: Duration)
    }

    private inner class Exploring : Mode {
        private val reactions: Map<Button, () -> Unit> = mapOf(Button.Action to { player.whenStanding(::inspect) })
        private var playerCell = player.cell

        override val dialog = null
        override val letter = null
        override val darkness = 0f

        override fun press(button: Button) = reactions[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) {
            player.advance(elapsed, controls.intendedDirection(), scene)
            val reachedCell = player.cell.takeIf { it != playerCell }
            playerCell = player.cell
            reachedCell?.let { remember() }
            reachedCell?.let(scene::eventAt)?.let { event -> happenOnce(event) { story.happen(event) { finish(event) } } }
            reachedCell?.let(scene::visitAt)?.let { visit -> happenOnce(visit.event) { receive(visit) } }
            reachedCell?.let(scene::exitAt)?.let { travelTo(it.destination) }
        }

        private fun inspect(facedTile: CellPosition) {
            scene.inspectableAt(facedTile)?.let { found -> talkAbout(found, scene.npcAt(facedTile)) }
        }

        private fun talkAbout(found: Inspectable, listener: Npc?) {
            listener?.turnTowards(player.facing)
            mode = Talking(backstage.open(found)) {
                listener?.turnBack()
                explore()
            }
        }

        private fun receive(visit: Visit) {
            scene.npcNamed(visit.visitor)?.let { visitor -> mode = Noticing(visitor, visit) }
        }

        private fun travelTo(destination: Destination) {
            mode = Travelling(world.entranceTo(destination))
        }
    }

    private inner class Talking(private val text: Dialog, private val whenClosed: () -> Unit) : Mode {
        private val reactions: Map<Button, () -> Unit> = mapOf(Button.Action to ::proceed, Button.Back to ::proceed, Button.Cancel to whenClosed)

        override val dialog get() = text.view()
        override val letter = null
        override val darkness = 0f

        override fun press(button: Button) = reactions[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) = text.advance(elapsed)

        private fun proceed() = text.proceed(whenClosed)
    }

    private open inner class Watching : Mode {
        override val dialog: DialogView? = null
        override val letter: LetterView? = null
        override val darkness = 0f

        override fun press(button: Button) = Unit

        override fun advance(elapsed: Duration) = player.advance(elapsed, null, scene)
    }

    private inner class Noticing(private val visitor: Npc, private val visit: Visit) : Watching() {
        private var waited = Duration.ZERO

        init {
            visitor.becomeAlerted()
            backstage.hushMusic()
        }

        override fun advance(elapsed: Duration) {
            super.advance(elapsed)
            waited += elapsed
            if (waited >= NOTICE_TIME) approach()
        }

        private fun approach() {
            val spots = scene.spotsBeside(player.cell)
            mode = Watching()
            visitor.follow(scene.routeTo(visitor, spots.keys, player.cell)) { meet(spots[visitor.cell]) }
        }

        private fun meet(side: Direction?) {
            side?.let {
                player.face(it)
                visitor.turnTowards(it)
            }
            mode = Talking(backstage.open(visitor.inspectable)) {
                mode = Reading(backstage.letterOf(visit)) {
                    mode = Watching()
                    story.happen(visit.event) { mode = Talking(backstage.farewellOf(visitor, visit), ::leave) }
                }
            }
        }

        private fun leave() {
            val leftScene = scene
            visitor.follow(scene.routeOut(visitor, visit.leaveBy, player.cell)) {
                leftScene.end(visit)
                finish(visit.event)
                backstage.carryOnMusic()
            }
            explore()
        }
    }

    private inner class Travelling(entrance: Entrance) : Mode {
        private val transition = SceneTransition(entrance, ::enter, ::explore)

        override val dialog = null
        override val letter = null
        override val darkness get() = transition.darkness()

        override fun press(button: Button) = Unit

        override fun advance(elapsed: Duration) = transition.advance(elapsed)

        private fun enter(entrance: Entrance) {
            scene = entrance.scene
            player.appearAt(entrance.spawnPoint)
            backstage.enter(scene)
            remember()
        }
    }

    private inner class Reading(private val paper: Letter, private val whenRead: () -> Unit) : Mode {
        private val reactions: Map<Button, () -> Unit> = mapOf(Button.Action to ::turn)

        override val dialog = null
        override val letter get() = paper.view()
        override val darkness = 0f

        override fun press(button: Button) = reactions[button]?.invoke() ?: Unit

        override fun advance(elapsed: Duration) = Unit

        private fun turn() = paper.turn(whenRead)
    }

    private companion object {
        val NOTICE_TIME = 800.milliseconds
    }
}
