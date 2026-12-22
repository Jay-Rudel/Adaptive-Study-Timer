# Study Timer

## DISCLAIMER

This entire app was created with AI. I as the contributor only prompt engineered it and asked it to run in a blank folder. I manually reviewed every line that was created.

## Project Information

This project was created as a personal productivity tool to help manage study sessions and maintain focus. The goal was to create a simple, distraction-free timer with a clean interface.

## Description

A quiet, dark-themed JavaFX countdown timer for study sessions.

## Running

- **From source:** double-click `timer.bat` (or run `timer` in this folder). It uses the bundled Maven Wrapper, so you don't need Maven installed. The first run downloads dependencies.
- **Standalone app:** run `package.bat` once. It builds `dist\Timer\Timer.exe`, which runs with no Maven, JDK, or terminal. Keep the whole `dist\Timer` folder together because the exe needs its `app` and `runtime` folders.

Requires JDK 17+ for building (`package.bat` also needs `jpackage`, which ships with the JDK).

### Desktop shortcut / taskbar

1. Run `package.bat`.
2. Right-click `dist\Timer\Timer.exe` and choose **Send to > Desktop (create shortcut)**. Or choose **Show more options > Pin to taskbar**.
3. If you rebuild, the shortcut still works because the path stays the same.

## Features

- Start time presets (5, 10, 25, 60 min) or a manual value (`25` or `1:30`). Defaults to 1 hour. These are locked while the timer runs.
- Start / Pause / Resume and Reset (back to the chosen start time).
- Quick adjust: -5, -1, +1, +5 minutes, which work at any time.
- Custom adjust: type `3` and the button says **Add 3 min**, type `-3` and it says **Remove 3 min**. Press Enter to apply.
- Removing more time than remains clamps to 00:00:00.
- At zero, a red **TIME'S UP** screen fills the window, with +1, +5 and Reset buttons. There's no sound.
- **Always on top** toggle (top-right), off by default.

## Development

```
mvnw test      # run unit tests
mvnw package   # build jar + copy JavaFX libs to target\libs
```

Logic (`TimerModel`, `AmountParser`, `TimeFormat`) has no JavaFX dependency and is fully unit tested. `TimerApp` is the UI.
