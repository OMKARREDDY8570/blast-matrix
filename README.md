# BLAST MATRIX

**Place. Blast. Chain. Dominate.**

A premium neon crystal block-puzzle built with a lightweight HTML5 Canvas engine and an Android WebView shell. Designed for portrait phones and offline-first play.

## Features
- 10×10 board, three-piece tray, tap-to-place and drag-to-drop controls
- Simultaneous row/column clears, combo chains and score multipliers
- Bomb, lightning, rainbow and score-multiplier power-ups
- Rotating daily objective, basic achievements, crystal palettes and personal best
- Local stats and save data; works offline
- Original procedural home-screen and gameplay synth music, plus arcade sound effects
- Animated crystal particles, combo impacts, screen shake and native Android vibration
- Seven-day local login streak gifts and a gem wallet/store for power-ups
- Google Play Billing integration scaffold for one-time gem packs
- Custom crystal launcher icon and offline SVG app icon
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

## Store and publishing setup
- Create one-time in-app products in Play Console with IDs `bm_gem_pack_small` and `bm_gem_pack_large` before real-money purchases can work.
- The app uses Google Play Billing; Play Store gift-card/redeem codes are redeemed in Google Play, not entered as custom game codes.
- The daily login streak and gem wallet currently use local device storage. They are not server-verified and can reset if app data is cleared.
- Rewarded ads are not connected. Do not advertise ad rewards until an ad network SDK, placements, consent flow, and server-side reward verification are configured.
- The music is synthesised procedurally with Web Audio; it is an original prototype soundtrack, not a mastered audio soundtrack.
