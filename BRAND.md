# Bluma — Official Brand, Design & Architecture Master Sheet

> Single source of truth for **Bluma** (*Weightless browsing*), shared across coding assistants (Antigravity / Gemini) and design tools (Pomelli).

---

## 1. Brand Identity

| Attribute | Value |
|---|---|
| **App Name** | **Bluma** |
| **Official Slogans** | *"Weightless browsing"* · *"Navega sin peso"* |
| **Creator & Maintainer** | **Jhayder** ([`@JHayDEr21`](https://github.com/JHayDEr21)) |
| **Repository** | `https://github.com/JHayDEr21/KIRI-Browser` |
| **Current Version** | `v2.1.0` (`versionCode = 210`, `versionName = "2.1.0"`) |
| **Application ID** | `com.frostbrowser.app` *(locked for seamless OTA/APK updates)* |
| **Distribution** | Split Release APKs (`arm64-v8a`, `armeabi-v7a`, `x86_64` & `x86`, ~1.8–4 MB each) with persistent release signing (`kiri-release.jks` via `KEYSTORE_BASE64`, fallback to `debug`) |

---

## 2. Visual System & Color Palette (Material 3 Expressive + Frosted Glass)

### Core Atmospheric Palette
| Role | Hex / Token | Usage |
|---|---|---|
| **Deep Mist Dark** | `#0D1117` | Primary atmospheric canvas background |
| **Surface Mist** | `#161B22` | Elevated cards, sheets, and dark containers |
| **Mist Cyan** | `#38BDF8` *(and `#7DD3FC` / `#BAE6FD`)* | Brand highlights, refractive accents, active badges |
| **Slate Glass** | `#1E293B` *(with `#0F172A` deep base)* | Frosted overlays and dark surfaces |
| **Dynamic Material You** | `dynamicDarkColorScheme` / `dynamicLightColorScheme` | Wallpaper-derived system tinting on Android 12+, plus **AMOLED Black** mode |

### Frosted Glass & Expressive Motion Rules
- **Edge-to-Edge Canvas:** Always render content edge-to-edge (`enableEdgeToEdge()`) behind translucent navigation surfaces.
- **Real-Time Blur (`Haze`):** Use `dev.chrisbanes.haze:haze` with `HazeProgressive.verticalGradient` on top/bottom navigation bars, menus, and bottom sheets; user-adjustable `blurRadius` and `glassOpacity` with fine borders (`0.5.dp`–`1.dp`).
- **Spring Physics & Safe Layout Bounds:** Use `KiriSpring` motion tokens for transitions, and **always** use `Spring.DampingRatioNoBouncy` (`KiriSpring.noBouncy()`) + `.coerceAtLeast(0.dp)` for any animated or calculated `padding(...)` / `PaddingValues(...)`.

### Adaptive Launcher Icon — Optical Prism (5 Color Variants)
- **Geometry (`ic_launcher_foreground.xml` & `ic_launcher_monochrome.xml`):** Two overlapping rounded-corner prism/rhombus facets (Material 3 Expressive) with a diagonal optical refraction cut — zero clouds, zero letters, zero globes, plus monochrome layer for Android 13+ themed icons.
- **5 Selectable Color Variants:**
  - **Mist Cyan** (`#38BDF8`)
  - **Emerald** (`#10B981`)
  - **Amethyst** (`#A855F7`)
  - **Coral** (`#F43F5E`)
  - **Amber** (`#F59E0B`)

---

## 3. Technical Stack & Strict Development Rules

- **Core Stack:** **Kotlin** + **Jetpack Compose** + **Material 3 Expressive** + **Android System WebView** (`android.webkit.WebView` & `androidx.webkit`) + `dev.chrisbanes.haze`.
- **Ultra-Lightweight Budget (< 5 MB APK):**
  - **Forbidden:** Heavy third-party libraries including **Coil**, **Glide**, **Retrofit**, **Room**, **AppCompat**, **GeckoView**, bundled **Chromium** binaries, and `material-icons-extended`.
  - **Sanctioned Native APIs:** Use Android's built-in `HttpURLConnection`, `BitmapFactory`, `XmlPullParser`, `TextToSpeech`, `PrintManager`, `SharedPreferences`, and `org.json`.
  - Use custom vector paths in `FrostedIcons` or `material-icons-core`.
- **Cloud-Only Builds (CRITICAL):**
  - **Never** run `gradle`, `./gradlew`, `adb`, or download Android SDK tools locally on the workstation.
  - All compilation, R8 minification (`isMinifyEnabled = true`, `isShrinkResources = true`), and GitHub Releases happen exclusively in GitHub Actions via `.github/workflows/build-apk.yml`.
- **Crash Traceability & Resource Hygiene:**
  - Keep `-keepattributes SourceFile,LineNumberTable` in `app/proguard-rules.pro`.
  - Properly release every closed `WebView` (`stopLoading()`, `removeAllViews()`, `destroy()`).

---

## 4. Core Modules & Feature Inventory

1. **Dual Adaptive Navigation:**
   - Switchable **Floating Pill** or **Classic** bar at top or bottom, Chameleon adaptive status-bar tinting, smart scroll compaction, swipe-on-bar tab switching, and edge swipe gestures.
2. **Customizable Home Playground ("Patio"):**
   - Gallery wallpaper background with blur and dim sliders, drag-and-drop canvas widgets (clock, custom text, PNG stickers), custom `.ttf`/`.otf` font import, and **Quick Access** horizontal card carousel with edge fade and HD cached favicons (`FaviconLoader`).
3. **Privacy, Filtering & Browsing Tools:**
   - **uBlock Origin Lite (`UBOLiteEngine`):** $O(1)$ in-memory `HashSet` domain interception in `shouldInterceptRequest`, updatable static filter lists (`filesDir/filters/`), **Basic / Balanced / Strict** levels with cosmetic CSS element hiding, per-site whitelist, HTTPS-Only mode, third-party cookie blocking, DNT header, and Data Saver (*No Images*).
   - Interactive SSL/Security Site Info sheet (lock button), **"Mist" / "Niebla" Reader Mode**, native *Listen* (`TextToSpeech`), native *Print / PDF* (`PrintManager`), Floating Frosted text-selection toolbar, Long-press context menu, persistent History (never recording private tabs), Bookmarks, Download Manager, Tab Switcher with swipe-to-close + Undo, and custom User-Agent profiles.
4. **Localization, Onboarding & Diagnostics:**
   - **100% Built-in English Base:** Compiled solely with `app/src/main/res/values/strings.xml` (no `values-es` or hardcoded UI text).
   - **OTA GitHub Language Packs:** Live downloadable XML packs from `locales/manifest.json` (`en`, `es`, `ru`, `ja`, `pt`) with exact 1:1 key parity.
   - **MD3E Onboarding:** Morphing organic Canvas shapes + Frosted Glass setup cards, default-browser prompt, and direct GitHub contribution links.
   - **Developer Mode (`KiriLogger`) & Contribute Hub:** Circular in-memory/disk diagnostic logger (crash stacktraces, WebView & network errors) with Copy/Clear/pre-filled GitHub Issue reporting, plus dedicated **Contribute** settings page.

---

## 5. Hybrid 3-Theme Visual Architecture (`BrowserThemeStyle`)

> Blueprint for the upcoming UI refactor. All 3 visual themes share a single core engine (`WebView`, `UBOLiteEngine`, tab state, history, bookmarks, downloads, and OTA `locales/` strings) while swapping only the stateless Compose chrome shell (`BrowserThemeStyle`) within the strict **< 5 MB APK** budget and **90/120 Hz** smoothness targets.

| `BrowserThemeStyle` | Chrome Placement & Geometry | Material & Visual Surface | Navigation, Gestures & Modals |
|---|---|---|---|
| **1. `Bluma Design`** *(Default)* | **Floating Capsule** (adaptive bottom/top pill) | **Material 3 Expressive** + real-time `Haze` blur (`HazeProgressive.verticalGradient`), translucent `surfaceContainerHigh`, fine refractive border (`0.5.dp`–`1.dp`), Dynamic Material You / AMOLED Black | `KiriSpring` physics (`noBouncy()` on animated paddings + `.coerceAtLeast(0.dp)`), Chameleon status bar, swipe-on-bar tab switching, expressive bottom sheets |
| **2. `Chromium Classic`** | **Fixed Top Bar** + compact rounded **Omnibox** | Crisp tonal/solid Material 3 surfaces (`surfaceContainer` / `surfaceContainerHigh`), minimal blur overhead for high contrast and zero GPU cost | Classic top toolbar: Home, compact URL/search omnibox, **numeric tab-counter badge (`[N]`)**, and **classic dropdown overflow menu** |
| **3. `Safari Glass`** *(Apple Theme)* | **Unified Translucent Bottom Capsule** anchored above navigation insets | High-clarity Frosted Glass (`Haze` blur + fine specular highlight rim), adaptive light/dark legibility tinting over edge-to-edge web canvas | **Horizontal swipe gesture on the bar** for 1:1 finger-tracked tab switching, **dynamic scroll-driven minimization** into a compact domain pill, and **iOS-style modal sheets** (rounded top corners, drag handle, stacked grouped cards) |

### Architectural Decoupling Rules (When Implementing)
- **Stateless Chrome Shells:** `BrowserThemeStyle` selects the presentation shell only; URL, progress, SSL status, tab count, and callbacks come from a single hoisted state holder (`state hoisting`).
- **90/120 Hz Composition Hygiene:** Defer scroll/progress state reads inside modifier lambdas (`Modifier.offset { ... }`, `graphicsLayer { ... }`) so WebView scrolling never triggers full-tree recomposition.
- **Zero Extra Assets:** Reuse `FrostedIcons` vector paths and `material-icons-core` across all 3 themes.
