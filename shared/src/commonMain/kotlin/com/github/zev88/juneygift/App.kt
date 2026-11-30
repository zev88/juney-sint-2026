package com.github.zev88.juneygift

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
import com.github.zev88.juneygift.game.adapter.compose.GameScreen
import com.github.zev88.juneygift.game.adapter.compose.ImageLibrary
import com.github.zev88.juneygift.game.adapter.tiled.TiledSceneSource
import com.github.zev88.juneygift.game.api.Game
import com.github.zev88.juneygift.game.application.SceneGameLauncher
import juney_sint_2026.shared.generated.resources.Res

@Composable
fun App() {
    val launcher = remember { SceneGameLauncher(TiledSceneSource(::readResource)) }
    val images = remember { ImageLibrary(::readResource) }
    val launch by produceState<Result<Game>?>(initialValue = null) { value = runCatching { launcher.launch() } }

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        launch?.fold(
            onSuccess = { GameScreen(it, images) },
            onFailure = { BasicText("Could not start the game: ${it.message}", style = TextStyle(color = Color.Red)) },
        )
    }
}

private suspend fun readResource(path: String): ByteArray = Res.readBytes(path)
