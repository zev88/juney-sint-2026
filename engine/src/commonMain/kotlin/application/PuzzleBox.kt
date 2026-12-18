package com.github.zev88.juneygift.engine.application

import com.github.zev88.juneygift.engine.application.text.Dialog
import com.github.zev88.juneygift.engine.application.text.DialogFormat
import kotlin.random.Random

class PuzzleBox(private val scatter: Random, private val instructions: () -> String) {
    fun open(whenDone: () -> Unit) = JigsawPuzzle(scatter, Dialog(instructions(), DialogFormat.GAME_BOY), whenDone)
}
