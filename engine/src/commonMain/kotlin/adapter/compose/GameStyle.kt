package com.github.zev88.juneygift.engine.adapter.compose

import com.github.zev88.juneygift.engine.adapter.compose.letter.LetterStyle
import com.github.zev88.juneygift.engine.adapter.compose.puzzle.PuzzleStyle
import com.github.zev88.juneygift.engine.adapter.compose.text.BitmapFont
import com.github.zev88.juneygift.engine.adapter.compose.text.PixelFrame
import com.github.zev88.juneygift.engine.adapter.compose.title.TitleStyle
import com.github.zev88.juneygift.engine.adapter.compose.world.Bubble
import com.github.zev88.juneygift.engine.adapter.compose.world.CharacterSprite

class GameStyle(
    val playerSprite: CharacterSprite,
    val alert: Bubble,
    val giftMark: Bubble,
    val dialogFont: BitmapFont,
    val dialogFrame: PixelFrame,
    val title: TitleStyle,
    val puzzle: PuzzleStyle,
    val letter: LetterStyle,
)
