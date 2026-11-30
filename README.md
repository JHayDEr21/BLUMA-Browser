# Kiri — Weightless browsing

> **Navega sin peso.**

[![Build APK](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/JHayDEr21/KIRI-Browser?label=release&color=6c5ce7)](https://github.com/JHayDEr21/KIRI-Browser/releases)

**Kiri** (*mist* in Japanese / *niebla* en japonés) is an ultra-lightweight Android browser (< 3 MB per ABI) built on **Android System WebView** and **Jetpack Compose** with **Material 3 Expressive** motion and real-time **Frosted Glass** surfaces.

---

## Key Features

- **Real-time Frosted Glass & Material You:** `dev.chrisbanes.haze` progressive blur (`HazeProgressive.verticalGradient`), Light/Dark/System/**AMOLED Black** themes, Material You dynamic colors, and **5 selectable launcher icon styles**.
- **uBlock Origin Lite Engine (`UBOLiteEngine`):** O(1) in-memory `HashSet` filtering, updatable static host lists (`filesDir/filters/`), **Basic / Balanced / Strict** levels with cosmetic CSS ad & cookie-banner hiding, and per-site whitelist.
- **OTA & Local `.xml` Language Packs:** Built-in English base with zero duplicate strings; download community packs (`es`, `ru`, `ja`, `pt`) over GitHub or import any Android `.xml` file manually via `OpenDocument` — applied live without restarting.
- **Material 3 Expressive Onboarding:** Animated organic morphing Canvas blobs behind Frosted Glass configuration cards for language, bar layout, theme, search engine, privacy shields, and default-browser prompt.
- **Modular Frosted Menu & Site Info Panel:** Forward, Reload/Stop, Bookmark, Share, Find in page, Reader Mode, Listen to page (`TextToSpeech`), Print / PDF (`PrintManager`), Desktop mode, Immersive fullscreen, Translate, Add to Kiri Home / Android Launcher, View source, plus an interactive SSL/permissions lock sheet.
- **Persistent History, Bookmarks & Downloads:** Date-grouped history (never logs private tabs), bookmark manager with HD favicons, live URL search suggestions, internal downloads list (or external downloader forwarding), tab session restore, and custom User-Agent profiles.

---

## Download (`v1.2.0`)

All APKs are built in the cloud via GitHub Actions with R8 minification and resource shrinking enabled.

| Architecture | Download |
|---|---|
| **ARM64** (most Android devices) | [Kiri-v1.2.0-arm64-v8a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v1.2.0/Kiri-v1.2.0-arm64-v8a.apk) |
| **ARM32** (legacy devices) | [Kiri-v1.2.0-armeabi-v7a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v1.2.0/Kiri-v1.2.0-armeabi-v7a.apk) |

---

## Contributing a Language Pack

Kiri ships with **English** (`app/src/main/res/values/strings.xml`) built in. You can test any custom `.xml` translation directly on your phone via **Settings > Appearance > Languages > Import .xml file**, or contribute it to `locales/`:

1. Fork this repository and copy `locales/en.xml` to `locales/<code>.xml` with translated string values.
2. Register the language in `locales/manifest.json` (`code`, `name`, `nativeName`, `file`, `author`).
3. Open a Pull Request — it will become available OTA for all Kiri users.

---

## Resumen en Español

**Kiri** (*"Navega sin peso"*) es un navegador Android ultraligero basado en System WebView y Jetpack Compose. Incluye motor **uBlock Lite** con filtros actualizables y ocultamiento cosmético, tema **Negro AMOLED**, 5 variantes de ícono, historial, marcadores, panel SSL al tocar el candado, menú modular Frosted Glass (leer página, imprimir PDF, pantalla completa, ver código fuente) e idiomas descargables o importables desde archivo `.xml` local.

---

## Author & Credits

Created by **Jhayder** ([@JHayDEr21](https://github.com/JHayDEr21))

- [Jetpack Compose](https://developer.android.com/compose) & [Material 3 Expressive](https://m3.material.io/)
- [dev.chrisbanes.haze](https://github.com/chrisbanes/haze)
- [androidx.webkit](https://developer.android.com/reference/androidx/webkit/package-summary)
