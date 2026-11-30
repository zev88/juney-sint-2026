# Juney's Sinterklaas game

A small top-down, Game Boy–style game: Juney walks down the street, enters Awesome Space (Hilversum)
and searches for her Sinterklaas gift. Where she finds it in the game is where it is hidden in real life.

Built with Kotlin Multiplatform + Compose Multiplatform, compiled to WebAssembly (Kotlin/Wasm).

## Project layout

- [shared](./shared/src/commonMain/kotlin) – the game, organised by feature with hexagonal layers inside
  (`game/api`, `game/application`, `game/spi`, `game/adapter/tiled`, `game/adapter/compose`).
- [composeResources/files](./shared/src/commonMain/composeResources/files) – maps (Tiled `.tmj`), tilesets, sprites, fonts.
- [webApp](./webApp/src/webMain) – the web entry point (`main.kt`, `index.html`).

## Running (IntelliJ IDEA run configurations in `.run/`)

- **webApp live reload** – dev server on http://localhost:8080 that rebuilds and reloads on every save
  (`./gradlew :webApp:wasmJsBrowserDevelopmentRun --continuous`).
- **shared tests** – unit tests in headless Chrome (`./gradlew :shared:wasmJsBrowserTest`).
- Release build (static files to host anywhere): `./gradlew :webApp:wasmJsBrowserDistribution`

Stop the live reload server before running another Gradle build on the project: two builds writing
`build/` at the same time corrupt the compiler output.

## Dialog font

Dialogs use a bitmap font when `files/fonts/dialog-font.png` exists, otherwise a system font.
The sheet is a grid of 8×8 glyphs with 1 px spacing; the character order is configured in
`BitmapFont.Dialog`.
