# Painting scenes in Tiled

Scenes live in `game/src/commonMain/composeResources/files/scenes/*.tmj` and are edited with
[Tiled](https://www.mapeditor.org/).

## How the engine reads a map

| Map part | Meaning |
|---|---|
| Tile size (8×8) | What you paint. All tilesets in a map use the map's tile size. |
| `cellSize` map property (16) | The grid the player walks on. Must be a multiple of the tile size. Defaults to the tile size. Characters are always 16×16 px and walk at the same speed: with `cellSize` 8 (as in `corridor.tmj` and `awesome-space.tmj`) they move in 8 px steps and only their feet (the bottom 16×8 px) need free cells, so they can walk right up to walls that are only 8 px thick and their head can overlap whatever is above them. |
| `music` map property | Required: the loop that plays in this scene, a file name in `files/music/` with its extension (`outside.mp3`, `inside.mp3`); MP3, WAV, M4A and OGG work. "check maps" fails when the file is missing. Scenes with the same music keep it playing through the door. |
| Tilesets | As many as you like, all **embedded** in the map. |
| Tile layers (`ground`, `decor`, …) | Drawn from top to bottom of the layer list. |
| `collision` tile layer | Not drawn. A cell is blocked when any tile inside it is painted, with any tileset. Paint it with the one-tile `collision` tileset (`tilesets/collision.png`, a red X). |
| `objects` object layer | `spawn` points (`start`), optionally with a `facing` property (`up`, `down`, `left`, `right`). `inspect` rectangles with a `text` property; blank lines in `text` split pages, and every page shows at most 2 lines of 17 characters: longer text is wrapped between words and continues on the next page. `exit` rectangles with `scene` and `spawn` properties: stepping on them fades to black and moves Juney to that spawn point of that scene. Exit cells must stay free in `collision`. `event` rectangles with an `event` property: the first time Juney steps on them the story runs that event once (`puzzle` opens the logo jigsaw). `visit` rectangles with `visitor` (the name of an `npc`), `letter`, `event`, `farewell`, `leaveBy` (the name of an `exit`), `reveals` (the name of an `inspect` object) and `hint` (an extra page that object shows once revealed): the first time Juney steps on them the visitor shows a `!`, walks up to her, says its `text`, hands over the `letter` (blank lines split stanzas, two stanzas per page), the story runs the `event`, the visitor says the `farewell`, walks out through that exit and is gone, and from then on a bobbing "?" bubble (`sprites/gift-mark.png`) hangs over the revealed object. Leave room around the spot so the visitor can walk past Juney; "check maps" reports a visit that can't play out. |

Image layers are ignored by the game, so they work as tracing references.

## Texts in two languages

Maps never hold the words themselves. Every `text`, `letter` and `farewell` property holds a **key**,
such as `street.green-bin`, and the words for that key live in one file per language:

- `game/src/commonMain/composeResources/files/texts/en.json`
- `game/src/commonMain/composeResources/files/texts/nl.json`

Each file has a `title` part (the title menu, with a fixed set of fields) and a `lines` part (key → text).
To add a text: put the key in the map, then add the same key with its words to **both** files.
The game shows the words of the language chosen on the title screen and switches at once.

How it stays safe without typing every key in Kotlin:

- The `title` part is read into a Kotlin class, so a missing or misspelled field makes the tests fail.
- **check maps** fails when a map uses a key that a language doesn't have, and when a file has a key that no map uses.

## Adding characters that turn and talk

A standing character that turns towards Juney when she talks to it is an `npc` **point** object in the
`objects` layer:

| Property | Meaning |
|---|---|
| name | Its nickname. The dialog starts with it, e.g. `diggie: Just taking out the trash.` |
| position | The top-left corner of the character's 16×16 px body, like a `spawn` point. Its feet (the bottom 16×8 px) block walking. |
| `sprite` | Its sprite sheet, relative to the map, e.g. `../sprites/baker.png`. Same layout as `sprites/juney.png`: 10 frames of 16×16 px with 1 px between them (down ×3, up ×3, left ×2, right ×2), background `#FF7F27`. A standing character only shows frames 2 (down), 5 (up), 7 (left) and 9 (right), counting from 1; the other frames can be copies. |
| `text` | The key of what it says, with the same page rules as `inspect` (see "Texts in two languages"). |
| `facing` | Optional: the direction it faces when nobody talks to it (`up`, `down`, `left`, `right`; default `down`). |
| `dancing` | Optional `bool`: when `true` it spins down, left, up, right on the beat, starting from `facing`, and stops while it talks. |

When Juney presses A in front of it, it turns to face her, talks, and goes back to its `facing`
when the dialog closes. To turn one of the characters drawn in `awesome-space-drawing.png` into
an `npc`, erase it from the drawing, remove the `collision` under it, and place the `npc` object
where it stood. **check maps** reports an `npc` that can't be reached like any other object.

`awesome-space.tmj` is drawn straight from the friend's drawing: its `ground` layer shows
`tilesets/awesome-space-drawing.png` (256×400 px, one drawing pixel per game pixel) tile by tile in
the same place. To change the room, edit that PNG and keep its size; the map follows. If walls or
furniture move, adjust `collision` to match. The original scan, `game/reference/awesome-space-center.png`, is
only in the git history (commit 6a347d9).

## Animating tiles

Tiles animate the way Tiled shows them: select a tile in the tileset, open **Tile Animation Editor**
and drag in the frames with their durations. Paint the first tile in a layer and the game plays the
loop. The fireplace in the green room uses `tilesets/fireplace.png`: four 16×16 frames side by side,
so each of its four 8×8 tiles steps two tiles to the right every 150 ms.

## Preparing a tileset sheet

The sheet has to be a clean grid. If it has separator bands between blocks, join the blocks first:

```powershell
./tools/remove-sheet-gaps.ps1 -Source path/to/sheet.png -Destination game/src/commonMain/composeResources/files/tilesets/world-tiles.png -BlockHeight 48 -GapHeight 10
```

## Repainting a scene

1. Open `files/scenes/street.tmj` in Tiled.
2. **Map → New Tileset…** → *Based on Tileset Image*, pick the tileset PNG, tile width/height `8`,
   margin `0`, spacing `0`, tick **Embed in map**.
3. Paint the visual layers (`ground`, `decor`, or new tile layers) with the new tileset.
   Keep the `collision` tileset: the `collision` layer uses it, and it is never drawn.
4. Adjust `collision` and `objects` if the new art changes where walls, doors or signs are.
5. **Save** (JSON format, `.tmj`, tile layer format *CSV*). The live reload server rebuilds and the
   browser shows the change.
6. Run the **check maps** configuration (`./gradlew :game:wasmJsBrowserTest`). It walks every scene
   the way the player can and fails with a list of problems, one per line:

   | Problem | What to fix in Tiled |
   | --- | --- |
   | Exit '…' can't be reached by walking from the start | Free a path to the exit in `collision`, or move the exit. |
   | '…' can't be inspected | Leave at least one free cell next to the object so the player can face it. |
   | Spawn point '…' is on a blocked cell | Move the spawn point onto a free cell. |
   | Spawn point '…' is on an exit | Move the spawn point next to the exit, so arriving doesn't send the player back. |
   | After arriving at spawn point '…', the player can't walk back to the start | Check the exits around that spawn point: one of them must lead back towards the street. |
