package com.github.zev88.juneygift.engine.api

sealed interface WorldProblem {
    val description: String

    data class SpawnPointInsideAWall(val sceneName: String, val spawnPoint: String) : WorldProblem {
        override val description get() =
            "Spawn point '$spawnPoint' in scene '$sceneName' is on a blocked cell, so the player would arrive inside a wall."
    }

    data class SpawnPointOnAnExit(val sceneName: String, val spawnPoint: String) : WorldProblem {
        override val description get() =
            "Spawn point '$spawnPoint' in scene '$sceneName' is on an exit; put it next to the exit instead."
    }

    data class UnreachableExit(val sceneName: String, val exit: String) : WorldProblem {
        override val description get() = "Exit '$exit' in scene '$sceneName' can't be reached by walking from the start."
    }

    data class UnreachableInspectable(val sceneName: String, val inspectable: String) : WorldProblem {
        override val description get() =
            "'$inspectable' in scene '$sceneName' can't be inspected: the player can never stand next to it facing it."
    }

    data class NoWayBack(val sceneName: String, val spawnPoint: String) : WorldProblem {
        override val description get() =
            "After arriving at spawn point '$spawnPoint' in scene '$sceneName', the player can't walk back to the start."
    }

    data class StuckVisit(val sceneName: String, val visitor: String) : WorldProblem {
        override val description get() =
            "The visit of '$visitor' in scene '$sceneName' can't play out: its exit or revealed object is missing, or from " +
                "some spot of its area the visitor can't walk up to the player and out through its exit without walking through the player."
    }

    data class MissingLine(val language: Language, val key: String) : WorldProblem {
        override val description get() = "The ${language.name} texts have no line '$key', which a map uses."
    }

    data class UnusedLine(val language: Language, val key: String) : WorldProblem {
        override val description get() = "The ${language.name} texts have a line '$key' that no map uses."
    }
}
