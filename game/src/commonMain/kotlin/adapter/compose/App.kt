package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import arrow.core.Either
import com.github.zev88.juneygift.engine.adapter.compose.GameScreen
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.GameLauncher
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.game.adapter.koin.juneyModule
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration { modules(juneyModule) }) {
        JuneyGame()
    }
}

@Composable
private fun JuneyGame(
    launcher: GameLauncher = koinInject(),
    images: ImageLibrary = koinInject(),
    style: GameStyle = koinInject(),
) {
    val launch by produceState<Either<SceneProblem, Game>?>(initialValue = null) { value = launcher.launch() }

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        launch?.fold(
            ifLeft = { problem -> BasicText(problem.description, style = TextStyle(color = Color.Red)) },
            ifRight = { game -> GameScreen(game, images, style) },
        )
    }
}
