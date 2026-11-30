#  Kiri — Weightless browsing

> **Navega sin peso.**

[![Build APK](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/KIRI-Browser/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/JHayDEr21/KIRI-Browser?label=release&color=6c5ce7)](https://github.com/JHayDEr21/KIRI-Browser/releases)
[![APK size](https://img.shields.io/badge/APK%20size-~1.5%20MB-brightgreen)](#download)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

**Kiri** (*mist* in Japanese / *niebla* en japonés) es un navegador Android ultraligero (~1.5 MB por ABI) construido sobre **Android System WebView** y **Jetpack Compose** con estética **Material 3 Expressive** y superficies **Frosted Glass** en tiempo real.

---

## ✨ Features / Características

| Feature | Detail |
|---------|--------|
| 🌫️ **Real-time Frosted Glass** | `dev.chrisbanes.haze` with `HazeProgressive.verticalGradient` on all bars and menus |
| 🎨 **Material You 2027** | Dynamic colors from wallpaper · Light/Dark/System themes |
| 🛡️ **Native O(1) AdBlock** | `HashSet` in memory, intercepted via `shouldInterceptRequest` |
| 📖 **Reader Mode "Niebla"** | Glass · AMOLED Dark · Sepia · adjustable font size · custom `.ttf` |
| 🌐 **OTA Language Packs** | Download & apply languages at runtime from `locales/` — no restart needed |
| 🎉 **Interactive Onboarding** | Frosted Glass 4-page HorizontalPager · spring() physics |
| 🔒 **HTTPS-Only** | Auto-redirects HTTP→HTTPS |
| 🗂️ **Multi-Tab Manager** | Grid/List · 4-second Undo-close pill |
| ✍️ **Frosted Text Selection** | Copy · Search · Share · Select All · Read Aloud (TextToSpeech) |
| ⚙️ **Hierarchical Settings** | 6 categories with sub-screens · real-time search bar |
| 🏠 **Kiri Playground** | Draggable clock, text & sticker widgets on the home screen |
| 📱 **Split APK** | arm64-v8a + armeabi-v7a — ~1.5 MB each |

---

## 📥 Download / Descargar {#download}

> All APKs are compiled in the cloud via GitHub Actions. Never built locally.

| Architecture | Download |
|---|---|
| **ARM64** (most modern phones) | [Kiri-v1.1.0-arm64-v8a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v1.1.0/Kiri-v1.1.0-arm64-v8a.apk) |
| **ARM32** (older devices) | [Kiri-v1.1.0-armeabi-v7a.apk](https://github.com/JHayDEr21/KIRI-Browser/releases/download/v1.1.0/Kiri-v1.1.0-armeabi-v7a.apk) |

Install directly on any Android device (signed with debug key — no Play Store needed).

---

## 🌐 OTA Language Packs

Kiri ships with **English** as the built-in offline base. Additional languages are hosted in [`locales/`](locales/) and downloaded at runtime — zero APK size impact.

### Currently available

| Code | Language | Native | Author |
|------|----------|--------|--------|
| `en` | English | English | Kiri Team (built-in) |
| `es` | Spanish | Español | @JHayDEr21 |
| `ru` | Russian | Русский | Community |
| `ja` | Japanese | 日本語 | Community |
| `pt` | Portuguese | Português | Community |

### Add a new language in 3 steps

1. **Fork** this repository.
2. Create `locales/<code>.xml` using [`locales/en.xml`](locales/en.xml) as the template — same key names, translated values.
3. Add your entry to [`locales/manifest.json`](locales/manifest.json) with your `code`, `name`, `nativeName`, `file`, and `author`.
4. Open a **Pull Request** — that's it! Kiri will offer your language as a downloadable pack for all users.

---

## 🏗️ Architecture

```
app/src/main/
├── java/com/frostbrowser/app/
│   ├── MainActivity.kt            — Entry point, onboarding gate, LocaleManager
│   ├── browser/
│   │   ├── BrowserTab.kt          — ObservableWebView, custom ActionMode
│   │   ├── TabManager.kt          — Multi-tab engine, AdBlock, undo-close
│   │   └── FaviconLoader.kt       — Favicon + GitHub avatar cache
│   ├── i18n/
│   │   └── LocaleManager.kt       — OTA language pack engine (XmlPullParser, 0 deps)
│   ├── settings/
│   │   └── BrowserSettings.kt     — Reactive SharedPreferences store
│   └── ui/
│       ├── BrowserScreen.kt        — Main browser composable
│       ├── onboarding/
│       │   └── OnboardingScreen.kt — 4-page first-run welcome
│       ├── components/
│       │   ├── FrostedFloatingToolbar.kt — Dual-mode nav bar (Pill / Classic)
│       │   ├── FrostHomePage.kt    — Kiri Home / Playground
│       │   ├── TabSwitcherSheet.kt — Tab grid with undo-close
│       │   ├── SettingsScreen.kt   — Hierarchical settings hub
│       │   ├── LanguageSettingsSection.kt — OTA language UI
│       │   ├── ReaderModeSheet.kt  — Reader Mode "Niebla"
│       │   ├── FrostedPopupMenu.kt — Frosted contextual menu
│       │   └── FrostedFloatingToolbar.kt — Navigation bar
│       └── theme/
│           ├── Theme.kt            — MaterialTheme + dynamic colors
│           └── KiriSpring.kt       — Unified spring() constants
├── res/
│   ├── values/strings.xml          — English base strings (offline fallback)
│   └── drawable/
│       ├── ic_launcher_background.xml
│       ├── ic_launcher_foreground.xml
│       └── ic_launcher_monochrome.xml
└── AndroidManifest.xml
locales/                            — OTA language XML packs
├── manifest.json
├── en.xml  es.xml  ru.xml  ja.xml  pt.xml
.github/workflows/build-apk.yml     — Cloud build (GitHub Actions)
```

---

## ☁️ Build in the Cloud

> **Never run Gradle locally.** All compilation happens on GitHub Actions.

```bash
# After editing files:
git add .
git commit -m "your change"
git push origin main
# GitHub Actions compiles and uploads the APK automatically.

# To create a release:
git tag v1.x.x
git push origin v1.x.x
# GitHub Actions publishes the Release with the split APKs.
```

---

## 👤 Author / Créditos

Made with ☕ and mist by **Jhayder** ([@JHayDEr21](https://github.com/JHayDEr21))

Built on:
- [Jetpack Compose](https://developer.android.com/compose) · [Material 3](https://m3.material.io/)
- [dev.chrisbanes.haze](https://github.com/chrisbanes/haze) — Frosted Glass
- [androidx.webkit](https://developer.android.com/reference/androidx/webkit/package-summary) — Advanced WebView APIs
- Android System WebView — zero bundled engine overhead

---

*Kiri — niebla sin peso.*
