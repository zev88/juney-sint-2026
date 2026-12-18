package com.github.zev88.juneygift.engine.application.session

import com.github.zev88.juneygift.engine.api.Progress
import com.github.zev88.juneygift.engine.application.character.Npc
import com.github.zev88.juneygift.engine.application.scene.Inspectable
import com.github.zev88.juneygift.engine.application.scene.Scene
import com.github.zev88.juneygift.engine.application.scene.Visit
import com.github.zev88.juneygift.engine.application.sound.Jukebox
import com.github.zev88.juneygift.engine.application.text.Phrases
import com.github.zev88.juneygift.engine.spi.Memory

class Backstage(private val phrases: Phrases, private val jukebox: Jukebox, private val memory: Memory) {
    fun startMusic() = jukebox.plugIn()

    fun enter(scene: Scene) = scene.playMusicOn(jukebox)

    fun hushMusic() = jukebox.hush()

    fun carryOnMusic() = jukebox.carryOn()

    fun remember(progress: Progress) = memory.rememberProgress(progress)

    fun open(inspectable: Inspectable) = inspectable.openDialog(phrases)

    fun letterOf(visit: Visit) = visit.letterWith(phrases)

    fun farewellOf(visitor: Npc, visit: Visit) = visit.farewellBy(visitor, phrases)
}
