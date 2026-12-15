package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.graphics.Color
import com.github.zev88.juneygift.engine.adapter.compose.BitmapFont
import com.github.zev88.juneygift.engine.adapter.compose.BitmapFont.Companion.UNUSED_CELL
import com.github.zev88.juneygift.engine.adapter.compose.CharacterSprite
import com.github.zev88.juneygift.engine.adapter.compose.ColorKey
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.PixelFrame
import com.github.zev88.juneygift.engine.api.Facing

object JuneyStyle {
    val sprite = CharacterSprite(
        imagePath = "files/sprites/juney.png",
        colorKey = ColorKey(Color(0xFFFF7F27)),
        frameSize = 16,
        spacing = 1,
        columns = 10,
        poses = mapOf(
            Facing.Down to listOf(1, 0, 2),
            Facing.Up to listOf(4, 3, 5),
            Facing.Left to listOf(6, 7, 7),
            Facing.Right to listOf(8, 9, 9),
        ),
    )

    val font = BitmapFont(
        imagePath = "files/fonts/dialog-font.png",
        rows = listOf(
            "ABCDEFGHIJKLMNOP",
            "QRSTUVWXYZ():;[]",
            "abcdefghijklmnop",
            "qrstuvwxyz      ",
            "ÄÖÜäöü          ",
            "$UNUSED_CELL".repeat(7) + " ".repeat(9),
            "'$UNUSED_CELL$UNUSED_CELL-  ?!.&é ▷▶▼♂",
            "$UNUSED_CELL×./,♀0123456789",
        ),
        glyphSize = 8,
        spacing = 1,
    )

    val frame = PixelFrame(
        corner = listOf(
            "..###",
            ".#...",
            "#..##",
            "#.###",
            "#.##.",
        ),
        topEdge = "#.##.",
        leftEdge = "#.#..",
        ink = Color.Black,
        paper = Color(0xFFF8F8F8),
    )

    val style = GameStyle(playerSprite = sprite, dialogFont = font, dialogFrame = frame)
}
