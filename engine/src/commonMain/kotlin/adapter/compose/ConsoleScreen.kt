package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.github.zev88.juneygift.engine.adapter.compose.controls.ControlledScreen
import com.github.zev88.juneygift.engine.adapter.compose.controls.TouchScreen
import com.github.zev88.juneygift.engine.adapter.compose.controls.rememberRunning
import com.github.zev88.juneygift.engine.adapter.compose.puzzle.PuzzlePicture
import com.github.zev88.juneygift.engine.adapter.compose.title.TitlePicture
import com.github.zev88.juneygift.engine.adapter.compose.world.GameWorld
import com.github.zev88.juneygift.engine.api.Console
import com.github.zev88.juneygift.engine.api.GameShown
import com.github.zev88.juneygift.engine.api.PuzzleShown
import com.github.zev88.juneygift.engine.api.TitleShown

@Composable
fun ConsoleScreen(console: Console, images: ImageLibrary, style: GameStyle, touchScreen: TouchScreen) {
    val view by rememberRunning(console, console::advance, console::view)

    ControlledScreen(console, touchScreen) { screen ->
        when (val shown = view) {
            is TitleShown -> TitlePicture(shown.title, images, style, screen)
            is GameShown -> GameWorld(shown.game, images, style, screen)
            is PuzzleShown -> PuzzlePicture(shown.puzzle, images, style, screen)
        }
    }
}
