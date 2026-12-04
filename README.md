# Life

An Android implementation of [Conway's Game of Life](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life), originally written in 2013.

<img src="screenCapture/device-2014-11-24-180819.png" alt="Screenshot" width="300">

## Features

- Tap grid cells to toggle them on or off
- Drag to pan and pinch to zoom the unbounded board, also while running
- **Step** – advance one generation
- **Run / Stop** – evolve continuously, at 1–30 generations per second or as
  fast as the display refreshes (speed slider; the setting is remembered)
- **Clear** – empty the board
- Live counters for cells on the board, births (red) and deaths (blue)
- Localized in English, Russian and Ukrainian

## Rules

Each generation, on an unbounded grid:

- A live cell with 2 or 3 live neighbours survives.
- A dead cell with exactly 3 live neighbours becomes alive.
- All other live cells die.

## Building

Requires JDK 17+ and the Android SDK (platform 37). Open the folder in Android
Studio, or from the command line:

```
gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

The original 2013 IntelliJ/ADT version of the code is the first commit in the
history.

## Layout

```
app/src/main/AndroidManifest.xml
app/src/main/java/ua/com/b/Life/   Java sources (Activity, SurfaceView, drawing/simulation thread)
app/src/main/res/                  Layout, icons, strings (en, ru, uk)
screenCapture/                     Screenshot and icon sources (.psd)
```

## License

[MIT](LICENSE)
