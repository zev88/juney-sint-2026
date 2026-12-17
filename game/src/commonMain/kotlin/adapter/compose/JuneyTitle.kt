package com.github.zev88.juneygift.game.adapter.compose

import com.github.zev88.juneygift.engine.api.Language
import com.github.zev88.juneygift.engine.api.Switch
import com.github.zev88.juneygift.engine.api.TitleTexts

object JuneyTitle {
    val texts = mapOf(
        Language.English to TitleTexts(
            title = "Juney's",
            subtitle = "Sinterklaas",
            year = "2026",
            start = "Start",
            resume = "Continue",
            music = Switch(on = "Music: on", off = "Music: off"),
            instructions = "Instructions",
            language = "Language: EN",
            instructionsText = "A little game made just for you, Juney, for Sinterklaas at Awesome Space.\n\n" +
                "Walk into the Space, say hi to everyone and find your present!\n\n" +
                "Walk with the arrows or the pad, talk with A or Space, and open this menu again with Start or Enter.",
        ),
        Language.Dutch to TitleTexts(
            title = "Juney's",
            subtitle = "Sinterklaas",
            year = "2026",
            start = "Start",
            resume = "Verder",
            music = Switch(on = "Muziek: aan", off = "Muziek: uit"),
            instructions = "Instructies",
            language = "Taal: NL",
            instructionsText = "Een klein spelletje, speciaal voor jou gemaakt, Juney, voor Sinterklaas in Awesome Space.\n\n" +
                "Loop de Space in, zeg iedereen gedag en vind je cadeau!\n\n" +
                "Loop met de pijltjes of het pad, praat met A of spatie, en open dit menu weer met Start of Enter.",
        ),
    )
}
