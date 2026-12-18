package com.github.zev88.juneygift.engine.adapter.i18n

import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.SceneProblem
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class JsonPhrasebookSourceTest {
    @Test
    fun readsTheTitleAndTheLinesOfALanguage() = runTest {
        val book = sourceWith("files/texts/nl.json" to DUTCH).load(Language.Dutch).getOrNull()

        assertEquals("Verder", book?.title?.resume)
        assertEquals("Muziek: uit", book?.title?.music?.labelFor(false))
        assertEquals(mapOf("street.sign" to "Hallo"), book?.lines)
    }

    @Test
    fun reportsAMissingTitleText() = runTest {
        val problem = sourceWith("files/texts/en.json" to WITHOUT_START).load(Language.English).leftOrNull()

        assertIs<SceneProblem.UnreadableTexts>(problem)
    }

    @Test
    fun reportsAMissingFile() = runTest {
        assertIs<SceneProblem.UnreadableTexts>(sourceWith().load(Language.English).leftOrNull())
    }

    private fun sourceWith(vararg files: Pair<String, String>): JsonPhrasebookSource {
        val contents = files.toMap()
        return JsonPhrasebookSource { path -> contents.getValue(path).encodeToByteArray() }
    }

    private companion object {
        const val DUTCH = """
            {
              "title": {
                "title": "Juney's", "subtitle": "Sinterklaas", "year": "2026", "start": "Start", "startOver": "Opnieuw starten", "resume": "Verder",
                "musicOn": "Muziek: aan", "musicOff": "Muziek: uit", "instructions": "Instructies",
                "language": "Taal: NL", "instructionsText": "Loop rond."
              },
              "puzzle": { "instructions": "Leg de stukjes." },
              "lines": { "street.sign": "Hallo" }
            }
        """

        const val WITHOUT_START = """
            {
              "title": {
                "title": "Juney's", "subtitle": "Sinterklaas", "year": "2026", "startOver": "Start over", "resume": "Continue",
                "musicOn": "Music: on", "musicOff": "Music: off", "instructions": "Instructions",
                "language": "Language: EN", "instructionsText": "Walk around."
              },
              "puzzle": { "instructions": "Place the pieces." },
              "lines": {}
            }
        """
    }
}
