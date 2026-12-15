# Juney's Sinterklaas game

A small top-down, Game Boy–style game: Juney walks down the street, enters Awesome Space (Hilversum)
and searches for her Sinterklaas gift. Where she finds it in the game is where it is hidden in real life.

Built with Kotlin Multiplatform + Compose Multiplatform, compiled to WebAssembly (Kotlin/Wasm).

## Modules

Each module is self-contained and keeps the same hexagonal layout inside:
`api` (what other modules may use), `application` (the rules), `spi` (what the module needs from outside)
and `adapter/*` (implementations of those needs and the UI).

```
webApp ──▶ game ──▶ engine
```

- [engine](./engine/src/commonMain/kotlin) – the generic tile engine.
  - `api`, `application`, `spi` – grid movement, scenes, collisions, inspectable objects, paged dialogs.
    Scene problems are typed errors (`Either<SceneProblem, …>` with Arrow).
  - `adapter/tiled` – reads Tiled `.tmj` maps.
  - `adapter/compose` – game loop, rendering, camera, keyboard and touch controls and the retro UI kit
    (`BitmapFont`, `PixelFrame`, `ColorKey`, `CharacterSprite`, `DialogBox`, `GameStyle`).
- [game](./game/src/commonMain/kotlin) – Juney's game.
  - `adapter/compose` – `App` and `JuneyStyle` (sprite, font, dialog frame).
  - `adapter/koin` – `juneyModule`, the dependency wiring.
  - [resources](./game/src/commonMain/composeResources/files) – maps, tilesets, sprites, fonts.
- [webApp](./webApp/src/webMain) – the web entry point (`main.kt`, `index.html`).

## Running (IntelliJ IDEA run configurations in `.run/`)

- **webApp live reload** – dev server on http://localhost:8080 that rebuilds and reloads on every save
  (`./gradlew :webApp:wasmJsBrowserDevelopmentRun --continuous`).
- **tests** – engine and game tests in headless Chrome (`./gradlew :engine:wasmJsBrowserTest :game:wasmJsBrowserTest`).
- **check maps** – only the game tests: loads the real maps and checks that every exit, inspectable and spawn point can be reached (`./gradlew :game:wasmJsBrowserTest`).
- Release build (static files to host anywhere): `./gradlew :webApp:wasmJsBrowserDistribution`

Stop the live reload server before running another Gradle build on the project: two builds writing
`build/` at the same time corrupt the compiler output.

If the browser keeps showing an old map, tileset or sprite after saving, restart **webApp live reload**:
Gradle's file watching on Windows sometimes misses files written by other programs, and a fresh start
copies every resource again.

## Assets

- Dialog font: a grid of 8×8 glyphs with 1 px spacing; path and character order in `JuneyStyle.font`.
- Player sprite: a strip of 16×16 frames with 1 px spacing; poses and transparent color in `JuneyStyle.sprite`.
