import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

abstract class EmbedScenes : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val scenes: DirectoryProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun embed() {
        val maps = scenes.get().asFile.listFiles { file -> file.extension == "tmj" }.orEmpty().sortedBy { it.name }
        val entries = maps.joinToString(",\n") { map ->
            val pieces = map.readText().chunked(PIECE_LENGTH).joinToString(", ") { "\"${it.escaped()}\"" }
            "    \"files/scenes/${map.name}\" to listOf($pieces).joinToString(\"\")"
        }
        output.get().file("EmbeddedScenes.kt").asFile.writeText(
            "package com.github.zev88.juneygift.game\n\ninternal val embeddedScenes: Map<String, String> = mapOf(\n$entries,\n)\n",
        )
    }

    private fun String.escaped() = buildString {
        this@escaped.forEach { character ->
            when (character) {
                '\\', '"', '$' -> append('\\').append(character)
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(character)
            }
        }
    }

    private companion object {
        const val PIECE_LENGTH = 8_000
    }
}

val embedScenes = tasks.register<EmbedScenes>("embedScenes") {
    scenes = layout.projectDirectory.dir("src/commonMain/composeResources/files/scenes")
    output = layout.buildDirectory.dir("generated/embeddedScenes/kotlin")
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            testTask {
                useKarma { useChromeHeadless() }
            }
        }
        binaries.executable()
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":engine"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.koin.compose)
        }
        commonTest {
            kotlin.srcDir(embedScenes)
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
