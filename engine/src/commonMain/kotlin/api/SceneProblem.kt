package com.github.zev88.juneygift.engine.api

sealed interface SceneProblem {
    val description: String

    data class Unreadable(val sceneName: String, val reason: String) : SceneProblem {
        override val description get() = "Scene '$sceneName' could not be read: $reason"
    }

    data class ExternalTileset(val sceneName: String) : SceneProblem {
        override val description get() = "Scene '$sceneName' uses an external tileset. In Tiled: Map > Embed Tilesets."
    }

    data class MisalignedCellSize(val sceneName: String, val cellSize: Int, val tileSize: Int) : SceneProblem {
        override val description get() = "Scene '$sceneName' has cellSize $cellSize, which is not a multiple of its $tileSize px tiles."
    }

    data class MissingProperty(val sceneName: String, val objectName: String, val property: String) : SceneProblem {
        override val description get() = "Object '$objectName' in scene '$sceneName' needs a '$property' property."
    }

    data class UnknownFacing(val sceneName: String, val objectName: String, val facing: String) : SceneProblem {
        override val description get() = "Spawn point '$objectName' in scene '$sceneName' faces '$facing'; use Up, Down, Left or Right."
    }

    data class MissingSpawnPoint(val sceneName: String, val spawnPoint: String) : SceneProblem {
        override val description get() = "Scene '$sceneName' has no spawn point named '$spawnPoint'."
    }

    data class UnreadableTexts(val path: String, val reason: String) : SceneProblem {
        override val description get() = "The texts in '$path' could not be read: $reason"
    }
}
