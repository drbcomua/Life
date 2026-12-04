# Life

An Android implementation of [Conway's Game of Life](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life), originally written in 2013.

<img src="screenCapture/device-2014-11-24-180819.png" alt="Screenshot" width="300">

## Features

- Tap grid cells to toggle them on or off
- **Step** – advance one generation
- **Run / Stop** – evolve continuously
- **Clear** – empty the board
- Live counters for cells on the board, births (red) and deaths (blue)
- Localized in English, Russian and Ukrainian

## Rules

Each generation, on an unbounded grid:

- A live cell with 2 or 3 live neighbours survives.
- A dead cell with exactly 3 live neighbours becomes alive.
- All other live cells die.

## Project status

This is the original 2013–2015 code, kept as-is for history. It is a pre-Gradle
IntelliJ IDEA / ADT project (`target=android-18`, `minSdkVersion 16`) and will
not open in current Android Studio without migration. Modernization is planned.

## Layout

```
AndroidManifest.xml
src/ua/com/b/Life/   Java sources (Activity, SurfaceView, drawing/simulation thread)
res/                 Layout, icons, strings (en, ru, uk)
screenCapture/       Screenshot and icon sources (.psd)
```

## License

[MIT](LICENSE)
