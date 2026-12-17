package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import arrow.core.Either
import com.github.zev88.juneygift.engine.adapter.compose.ConsoleScreen
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.engine.api.Game
import com.github.zev88.juneygift.engine.api.GameLauncher
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.api.TitleScreen
import com.github.zev88.juneygift.engine.application.ConsoleSession
import com.github.zev88.juneygift.game.adapter.koin.juneyModule
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.koinConfiguration
import kotlin.random.Random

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
    title: TitleScreen = koinInject(),
) {
    val launch by produceState<Either<SceneProblem, Game>?>(initialValue = null) { value = launcher.launch() }

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        launch?.fold(
            ifLeft = { problem -> BasicText(problem.description, style = TextStyle(color = Color.Red)) },
            ifRight = { game ->
                val console = remember(game) { ConsoleSession(title, game, Random.Default) }
                ConsoleScreen(console, images, style)
            },
        )
    }
}
