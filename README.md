# BLAST MATRIX

**Place. Blast. Chain. Dominate.**

A premium neon crystal block-puzzle built with a lightweight HTML5 Canvas engine and an Android WebView shell. Designed for portrait phones and offline-first play.

## Features
- 10×10 board, three-piece tray, tap-to-place and drag placement
- Simultaneous row/column clears, combo chains and score multipliers
- Bomb, lightning, rainbow and score-multiplier power-ups
- Daily objectives, streak rewards, achievements, themes and personal best
- Local stats and save data; works offline
- Synthesised original audio, adaptive music layers, independent volume and haptics
- Reduced motion and screen-shake controls
- Android APK built by GitHub Actions

## Build an APK
1. Open **Actions** and enable workflows if GitHub prompts you.
2. Run **Android APK** with **Run workflow**, or push a change to `main`.
3. Download the `blast-matrix-debug-apk` artifact from the completed run.
4. Install the APK on your Android phone (allow installation from your browser/files app if prompted).

The workflow uses JDK 17 and Gradle. No local Android Studio installation is required.

## Run the web game
Open `app/src/main/assets/index.html` in a modern browser, or use the Android build.

## Online leaderboard
The first build is fully playable offline. A secure online leaderboard requires a separately configured backend; no private API keys are included in this repository.

## Project status
This repository contains the first playable implementation. Test on physical devices and tune balance/performance before publishing a store release.

## License
MIT. See [LICENSE](LICENSE).
