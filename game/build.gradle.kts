
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

abstract class EmbedFiles : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val files: DirectoryProperty

    @get:Input
    abstract val extension: Property<String>

    @get:Input
    abstract val resourceDirectory: Property<String>

    @get:Input
    abstract val variable: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun embed() {
        val found = files.get().asFile.listFiles { file -> file.extension == extension.get() }.orEmpty().sortedBy { it.name }
        val entries = found.joinToString(",\n") { file ->
            val pieces = file.readText().chunked(PIECE_LENGTH).joinToString(", ") { "\"${it.escaped()}\"" }
            "    \"${resourceDirectory.get()}/${file.name}\" to listOf($pieces).joinToString(\"\")"
        }
        val name = variable.get()
        output.get().file("${name.replaceFirstChar(Char::uppercaseChar)}.kt").asFile.writeText(
            "package com.github.zev88.juneygift.game\n\ninternal val $name: Map<String, String> = mapOf(\n$entries,\n)\n",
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

val embedScenes = tasks.register<EmbedFiles>("embedScenes") {
    description = "Embeds the Tiled scenes as Kotlin code so tests can read the real maps."
    files = layout.projectDirectory.dir("src/commonMain/composeResources/files/scenes")
    extension = "tmj"
    resourceDirectory = "files/scenes"
    variable = "embeddedScenes"
    output = layout.buildDirectory.dir("generated/embeddedScenes/kotlin")
}

val embedTexts = tasks.register<EmbedFiles>("embedTexts") {
    description = "Embeds the translated texts as Kotlin code so tests can read the real texts."
    files = layout.projectDirectory.dir("src/commonMain/composeResources/files/texts")
    extension = "json"
    resourceDirectory = "files/texts"
    variable = "embeddedTexts"
    output = layout.buildDirectory.dir("generated/embeddedTexts/kotlin")
}

abstract class ListFiles : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val files: DirectoryProperty

    @get:Input
    abstract val variable: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun list() {
        val names = files.get().asFile.listFiles().orEmpty().map { it.name }.sorted().joinToString(", ") { "\"$it\"" }
        val name = variable.get()
        output.get().file("${name.replaceFirstChar(Char::uppercaseChar)}.kt").asFile.writeText(
            "package com.github.zev88.juneygift.game\n\ninternal val $name: Set<String> = setOf($names)\n",
        )
    }
}

val listMusic = tasks.register<ListFiles>("listMusic") {
    description = "Lists the music files so tests can check that every scene's music exists."
    files = layout.projectDirectory.dir("src/commonMain/composeResources/files/music")
    variable = "musicFiles"
    output = layout.buildDirectory.dir("generated/musicFiles/kotlin")
}

kotlin {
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
            kotlin.srcDir(embedTexts)
            kotlin.srcDir(listMusic)
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
