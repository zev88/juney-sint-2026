package com.github.zev88.juneygift.game.adapter.compose

import androidx.compose.ui.graphics.Color
import com.github.zev88.juneygift.engine.adapter.compose.GameStyle
import com.github.zev88.juneygift.engine.adapter.compose.PixelArt
import com.github.zev88.juneygift.engine.adapter.compose.letter.LetterStyle
import com.github.zev88.juneygift.engine.adapter.compose.puzzle.PuzzleStyle
import com.github.zev88.juneygift.engine.adapter.compose.text.BitmapFont
import com.github.zev88.juneygift.engine.adapter.compose.text.BitmapFont.Companion.UNUSED_CELL
import com.github.zev88.juneygift.engine.adapter.compose.text.PixelFrame
import com.github.zev88.juneygift.engine.adapter.compose.title.TitleStyle
import com.github.zev88.juneygift.engine.adapter.compose.world.Bubble
import com.github.zev88.juneygift.engine.adapter.compose.world.CharacterSprite
import com.github.zev88.juneygift.engine.adapter.compose.world.ColorKey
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

    val style = GameStyle(
        playerSprite = sprite,
        alert = Bubble("files/sprites/alert.png", sprite.colorKey),
        giftMark = Bubble("files/sprites/gift-mark.png", ColorKey(Color(0xFF22B14C))),
        dialogFont = font,
        dialogFrame = frame,
        title = TitleStyle(
            logo = "files/images/awesome-space-logo.png",
            sky = Color(0xFF2040A8),
            horizon = listOf(Color(0xFF006078), Color(0xFF285058)),
            ground = Color.Black,
            stars = listOf(9 to 6, 27 to 14, 140 to 5, 151 to 18, 14 to 40, 146 to 38, 120 to 49, 36 to 50, 70 to 21, 103 to 9),
        ),
        puzzle = PuzzleStyle(
            picture = "files/images/puzzle-logo.png",
            backdrop = Color(0xFF181830),
            ring = listOf(Color(0xFF8A2A36), Color(0xFF6A1E2A)),
            slot = Color(0xFF101848),
            seam = Color(0xFF2A3A78),
            cursor = Color(0xFFF8F8F8),
            loose = Color(0xFFF8C040),
            shadow = Color(0x80000000),
        ),
        letter = LetterStyle(
            paper = Color(0xFFF8F0D8),
            border = Color(0xFFB82838),
            trim = Color(0xFFF0C040),
            cookie = Color(0xFF9C5A2C),
            mitre = PixelArt(
                rows = listOf(
                    "....R....",
                    "...RRR...",
                    "..RRGRR..",
                    ".RRRGRRR.",
                    ".RGGGGGR.",
                    ".RRRGRRR.",
                    ".RRRGRRR.",
                    ".GGGGGGG.",
                    ".WWWWWWW.",
                ),
                colors = mapOf('R' to Color(0xFFB82838), 'G' to Color(0xFFF0C040), 'W' to Color(0xFFF8F8F8)),
            ),
        ),
    )
}
