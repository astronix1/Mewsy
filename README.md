# Mewsy

A fast, open-source **Desktop Music Player** for Windows, macOS, and Linux built with **Kotlin Multiplatform** and **Compose Multiplatform**.

> Based on [Mochy Music](https://github.com/realidkroo/mochy-music) by realidkroo (GPL-3.0).

---

## Features

- **Listen Now & Personalized Mixes** — Auto-rotating Spotlight Hero Carousel, local play history, and personalized recommendations (`Jump Back In`, `Because you listened to...`, and `Recommended for you`).
- **Instant Search & Collections** — Debounced live search and full Album & Playlist views with cover-tinted ambient headers.
- **Synchronized Lyrics** — Auto-scrolling, clickable synced lyrics powered by LrcLib in both the collapsible side drawer and full-screen Immersive Stage.
- **Desktop Playback Dock** — Floating capsule control bar with morphing play/pause controls, thin interactive seek & volume bars, shuffle, repeat, and like support.
- **Cross-Platform** — Native installers for **Windows** (`.exe`, `.msi`), **macOS** (`.dmg`), and **Linux** (`.deb`) from a single Kotlin codebase.

---

## Running & Building

### Prerequisites
- **JDK 21** (no Android SDK required)

### Run locally
```bash
# macOS / Linux
./gradlew :desktop:run

# Windows
.\gradlew.bat :desktop:run
```

### Package installers
```bash
# Windows (.exe and .msi — run on Windows or via GitHub Actions)
.\gradlew.bat :desktop:packageExe :desktop:packageMsi

# macOS (.dmg)
./gradlew :desktop:packageDmg

# Linux (.deb)
./gradlew :desktop:packageDeb
```

Windows `.exe` and `.msi` installers are also built automatically via GitHub Actions in [windows-build.yml](.github/workflows/windows-build.yml) and uploaded as **`Mewsy-Windows-Installers`**.

---

## Project Structure

- `desktop/` — Compose Desktop entry point and native installer packaging (`Mewsy.exe`, `.msi`, `.dmg`, `.deb`)
- `shared/` — Kotlin Multiplatform & Compose Multiplatform UI, audio player, caching, and repository layer
- `providers/innertube/` — YouTube Music InnerTube API & stream resolution
- `providers/lrclib/` — Synchronized lyrics provider

---

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

---

## Credits

- **Mochy Music** by [realidkroo](https://github.com/realidkroo/mochy-music) — Mewsy’s original music-player foundation.
- **ViviMusic** by [vivizzz007Z](https://github.com/vivizzz007Z) ([Their repo](https://github.com/vivizzz007/vivi-music)) — Base app upstream of Mochy.
- **Metrolist** by [Mostafa Alagamy](https://github.com/mostafaalagamy) ([Repository](https://github.com/mostafaalagamy/Metrolist)) — Base framework.
- **RiMusic / InnerTube** by [fast4x](https://github.com/fast4x) ([Repository](https://github.com/fast4x/RiMusic)) — YouTube Music InnerTube API wrapper.
- **LRCLib** by [tranxuanthang](https://github.com/tranxuanthang) ([Repository](https://github.com/tranxuanthang/lrclib) / [Website](https://lrclib.net/)) — Synchronized LRC lyrics provider.
- **InnertubeX** by [nyxiereal](https://github.com/nyxiereal) ([Repository](https://github.com/metrolistGroup/innertubex)) — YouTube stream extraction library.
