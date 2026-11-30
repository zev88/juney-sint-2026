package com.github.zev88.juneygift.game.api

interface GameLauncher {
    suspend fun launch(): Game
}
