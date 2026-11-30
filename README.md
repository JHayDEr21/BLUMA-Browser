# Kiri — Weightless browsing

> **Navega sin peso.**

[![Build APK](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/JHayDEr21/KIRI-Browser?label=release&color=6c5ce7)](https://github.com/JHayDEr21/KIRI-Browser/releases)

**Kiri** (*mist* in Japanese / *niebla* en japonés) is an ultra-lightweight Android browser (< 3 MB per ABI) built on **Android System WebView** and **Jetpack Compose** with **Material 3 Expressive** motion and real-time **Frosted Glass** surfaces.

---

## Key Features

- **Real-time Frosted Glass & Material You:** `dev.chrisbanes.haze` progressive blur (`HazeProgressive.verticalGradient`), Light/Dark/System/**AMOLED Black** themes, Material You dynamic colors, and **5 selectable launcher icon styles**.
- **Adaptive Top & Bottom Navigation:** Floating pill or classic bar at top or bottom, Chameleon status bar tinting, scroll-aware compaction with progressive top blur, and swipe gestures.
- **uBlock Origin Lite Engine (`UBOLiteEngine`):** O(1) in-memory `HashSet` filtering, updatable static host lists (`filesDir/filters/`), **Basic / Balanced / Strict** levels with cosmetic CSS ad & cookie-banner hiding, and per-site whitelist.
- **Built-in English + OTA Language Packs:** Compiled cleanly with English (`values/strings.xml`) offline and 1:1 OTA language packs (`es`, `ru`, `ja`, `pt`) fetched directly from GitHub (`locales/`) without restarting.
- **Material 3 Expressive Onboarding:** Animated organic morphing Canvas blobs behind Frosted Glass cards for language selection, layout, search engine, privacy shields, default-browser setup, and open-source contribution links.
- **Modular Frosted Menu & Site Info Panel:** Forward, Reload/Stop, Bookmark, Share, Find in page, Reader Mode, Listen to page (`TextToSpeech`), Print / PDF (`PrintManager`), Desktop mode, Immersive fullscreen, Translate, Add to Kiri Home / Android Launcher, View source, and interactive SSL/permissions lock sheet.
- **Developer Mode & Diagnostics (`KiriLogger`):** Opt-in Developer Mode in **Settings > Advanced** capturing uncaught crash stacktraces, WebView errors, and network/filter errors in a local circular log viewer with one-tap Copy, Clear, and pre-filled GitHub issue reporting.
- **Persistent History, Bookmarks & Downloads:** Date-grouped history (never logs private tabs), bookmark manager with HD favicons, live URL suggestions, internal downloads list, tab session restore, and custom User-Agent profiles.

---

## Download (`v2.0.0`)

All APKs are built in the cloud via GitHub Actions with R8 minification and resource shrinking enabled. Full changelog: [RELEASE_NOTES.md](RELEASE_NOTES.md).

| Architecture | Download |
|---|---|
| **ARM64** (most Android devices) | [Kiri-v2.0.0-arm64-v8a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v2.0.0/Kiri-v2.0.0-arm64-v8a.apk) |
| **ARM32** (legacy devices) | [Kiri-v2.0.0-armeabi-v7a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v2.0.0/Kiri-v2.0.0-armeabi-v7a.apk) |

---

## Contribute

Kiri is open source and welcomes bug reports, feature requests, code contributions, and new OTA language packs in `locales/`:

1. Fork this repository and copy `locales/en.xml` to `locales/<code>.xml` with translated string values keeping exact 1:1 key names.
2. Register the language in `locales/manifest.json` (`code`, `name`, `nativeName`, `file`, `author`).
3. Open a [Pull Request](https://github.com/JHayDEr21/KIRI-Browser/pulls) or submit feedback via [GitHub Issues](https://github.com/JHayDEr21/KIRI-Browser/issues).

---

## Resumen en Español

**Kiri** (*"Navega sin peso"*) es un navegador Android ultraligero basado en System WebView y Jetpack Compose. Incluye motor **uBlock Lite** con filtros actualizables y ocultamiento cosmético, tema **Negro AMOLED**, 5 variantes de ícono, historial, marcadores, panel SSL al tocar el candado, menú modular Frosted Glass (leer página, imprimir PDF, pantalla completa, ver código fuente), paquetes de idioma OTA desde GitHub, modo desarrollador con visor de logs (`KiriLogger`) y sección dedicada para contribuir en GitHub.

---

## Author & Credits

Created by **Jhayder** ([@JHayDEr21](https://github.com/JHayDEr21))

- [Jetpack Compose](https://developer.android.com/compose) & [Material 3 Expressive](https://m3.material.io/)
- [dev.chrisbanes.haze](https://github.com/chrisbanes/haze)
- [androidx.webkit](https://developer.android.com/reference/androidx/webkit/package-summary)
