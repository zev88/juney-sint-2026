# Painting scenes in Tiled

Scenes live in `game/src/commonMain/composeResources/files/scenes/*.tmj` and are edited with
[Tiled](https://www.mapeditor.org/).

## How the engine reads a map

| Map part | Meaning |
|---|---|
| Tile size (8×8) | What you paint. All tilesets in a map use the map's tile size. |
| `cellSize` map property (16) | The grid the player walks on. Must be a multiple of the tile size. Defaults to the tile size. Characters are always 16×16 px and walk at the same speed: with `cellSize` 8 (as in `corridor.tmj` and `awesome-space.tmj`) they move in 8 px steps and only their feet (the bottom 16×8 px) need free cells, so they can walk right up to walls that are only 8 px thick and their head can overlap whatever is above them. |
| Tilesets | As many as you like, all **embedded** in the map. |
| Tile layers (`ground`, `decor`, …) | Drawn from top to bottom of the layer list. |
| `collision` tile layer | Not drawn. A cell is blocked when any tile inside it is painted, with any tileset. Paint it with the one-tile `collision` tileset (`tilesets/collision.png`, a red X). |
| `objects` object layer | `spawn` points (`start`), optionally with a `facing` property (`up`, `down`, `left`, `right`). `inspect` rectangles with a `text` property; blank lines in `text` split pages. `exit` rectangles with `scene` and `spawn` properties: stepping on them fades to black and moves Juney to that spawn point of that scene. Exit cells must stay free in `collision`. |

Image layers are ignored by the game, so they work as tracing references.

`awesome-space.tmj` is drawn straight from the friend's drawing: its `ground` layer shows
`tilesets/awesome-space-drawing.png` (256×400 px, one drawing pixel per game pixel) tile by tile in
the same place. To change the room, edit that PNG and keep its size; the map follows. If walls or
furniture move, adjust `collision` to match. The original scan is `game/reference/awesome-space-center.png`.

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
