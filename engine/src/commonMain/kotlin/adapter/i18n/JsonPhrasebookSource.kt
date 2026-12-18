package com.github.zev88.juneygift.engine.adapter.i18n

import arrow.core.Either
import arrow.core.raise.catch
import arrow.core.raise.either
import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.SceneProblem
import com.github.zev88.juneygift.engine.spi.Phrasebook
import com.github.zev88.juneygift.engine.spi.PhrasebookSource
import kotlinx.serialization.json.Json

class JsonPhrasebookSource(private val readFile: suspend (String) -> ByteArray) : PhrasebookSource {
    override suspend fun load(language: Language): Either<SceneProblem, Phrasebook> = either {
        val path = "$TEXTS_DIRECTORY/${language.code}.json"
        val content = catch({ readFile(path).decodeToString() }) { failure ->
            raise(SceneProblem.UnreadableTexts(path, failure.message ?: "the file is missing"))
        }
        catch({ json.decodeFromString<PhrasebookFile>(content).toPhrasebook() }) { failure ->
            raise(SceneProblem.UnreadableTexts(path, failure.message ?: "the texts are not valid JSON"))
        }
    }

    private companion object {
        const val TEXTS_DIRECTORY = "files/texts"
        val json = Json
    }
}
