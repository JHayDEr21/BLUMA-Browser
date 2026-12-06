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
| **Current Version** | `v3.0.0` (`versionCode = 300`, `versionName = "3.0.0"`) |
| **Application ID** | `com.frostbrowser.app` *(locked for seamless OTA/APK updates)* |
| **Distribution** | Split Release APKs (`arm64-v8a`, `armeabi-v7a`, `x86_64` & `x86`, under 5 MB each) with persistent release signing (`kiri-release.jks` via `KEYSTORE_BASE64`, fallback to `debug`) |

---

## 2. Visual System & Color Palette (Material 3 Expressive + Frosted Glass)

### Core Atmospheric Palette
| Role | Hex / Token | Usage |
|---|---|---|
| **Core Canvas** | Dark `#12100E` / AMOLED `#000000` / Pergamino `#F5F3EE` | Distinct dark and light editorial canvases |
| **Elevated Mist** | `#161210` (Dark glass) / `#FAF9F5` (Light glass) | Floating capsules, cards, sheets, and menus |
| **Terracota Primary** | `#D97757` *(Light: `#C15F3C`)* | Primary accent, integrated `2dp` pill progress, CTAs |
| **Ámbar Miel** | `#E8A87C` | Secondary warm highlight and borders |
| **Text Ivory / Ink** | `#F4F1EA` *(Dark)* / `#1C1B19` *(Light)* | Primary typography (`Newsreader`, `Inter`, `Plus Jakarta Sans`) |
| **Dynamic Color Engine** | `Classic` (Terracota Etérea), `Wallpaper` (Material You), `Custom` (2D HSV + curated tone snap) | Calibrated for Bluma's editorial palette |

### Frosted Glass & Expressive Motion Rules
- **Edge-to-Edge Canvas:** Always render content edge-to-edge (`enableEdgeToEdge()`) behind translucent navigation surfaces.
- **Real-Time Blur & AGSL Refraction:** `Haze` + custom AGSL `RuntimeShader` optical Fresnel border refraction (`API 33+`) across Bluma's floating chrome, sheets, and dialogs (`22.dp` default blur, `#161210` at 78% opacity with `1.dp` `#24E8A87C` border in AMOLED dark).
- **Spring Physics & Safe Layout Bounds:** Use `KiriSpring` motion tokens for transitions, and **always** use `Spring.DampingRatioNoBouncy` (`KiriSpring.noBouncy()`) + `.coerceAtLeast(0.dp)` for any animated or calculated `padding(...)` / `PaddingValues(...)`.

### Adaptive Launcher Icons — Optical Prism (4 Styles)
- **Geometry (`ic_launcher_foreground.xml` & `ic_launcher_monochrome.xml`):** Two overlapping rounded-corner prism/rhombus facets (Material 3 Expressive) with a diagonal optical refraction cut — zero clouds, zero letters, zero globes, plus monochrome layer for Android 13+ themed icons.
- **Four launcher styles, switched through `activity-alias` components:**
  - **Terracotta Etérea** — the default Bluma icon and current terracotta prism.
  - **Obsidiana AMOLED** — pure `#000000` canvas with the warm prism glyph.
  - **Pergamino Editorial** — `#F5F3EE` canvas with a deep terracotta glyph.
  - **Ámbar Solar** — amber-to-copper gradient with an ivory glyph.
- Every style is an adaptive vector icon with background, foreground, and a monochrome Android 13+ themed-icon layer. Exactly one exported launcher alias is enabled at a time; the selected style is persisted without restarting the app.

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
   - **uBlock Origin Lite (`UBOLiteEngine`):** $O(1)$ in-memory `HashSet` domain interception in `shouldInterceptRequest`, updatable static filter lists (`filesDir/filters/`), **Low / Medium / High** levels with cosmetic CSS element hiding, per-site whitelist, HTTPS-Only mode, third-party cookie blocking, DNT header, and Data Saver (*No Images*).
   - Interactive SSL/Security Site Info sheet (lock button), **"Mist" / "Niebla" Reader Mode**, native *Listen* (`TextToSpeech`), native *Print / PDF* (`PrintManager`), Floating Frosted text-selection toolbar, Long-press context menu, persistent History (never recording private tabs), Bookmarks, Download Manager, Tab Switcher with swipe-to-close + Undo, and custom User-Agent profiles.
4. **Localization, Onboarding & Diagnostics:**
   - **100% Built-in English Base:** Compiled solely with `app/src/main/res/values/strings.xml` (no `values-es` or hardcoded UI text).
   - **OTA GitHub Language Packs:** Live downloadable XML packs from `locales/manifest.json` (`en`, `es`, `ru`, `ja`, `pt`) with exact 1:1 key parity.
   - **Three-step MD3E Onboarding:** Morphing organic Canvas shapes + Frosted Glass setup cards, persisted completion state, privacy and translation guidance, and direct contribution links.
   - **In-page Translation:** Visible DOM text nodes are translated asynchronously and can switch between translated and original text without navigating away.
   - **Developer Mode (`KiriLogger`) & Contribute Hub:** Circular in-memory/disk diagnostic logger (crash stacktraces, WebView & network errors) with Copy/Clear/pre-filled GitHub Issue reporting, plus dedicated **Contribute** settings page.

---

## 5. Bluma Design Identity (*Terracota Etérea*)

> **Original Identity Only (Strict Product Rule):** Bluma is an original, lightweight browser design (*Terracota Etérea*) and **must never imitate Chrome, Safari, or other browsers**. There is no multi-browser style switcher or style-selection onboarding; the app boots directly into Bluma's clean home page.

- **Floating Capsule:** `RoundedCornerShape(24.dp)`, centered bottom `widthIn(max = 540.dp)`, `Haze` + AGSL Liquid Glass refraction, and integrated `2.dp` Terracotta progress bar along the bottom edge.
- **Editorial Typography (`themes/fonts/`):** `Newsreader` (Display, titles, idle omnibox, and Reader Mode), `Inter` (URL editing and tabular counters), and `Plus Jakarta Sans` (controls and tabs).
- **Gestures & Ergonomics:** Horizontal swipe on the pill to switch tabs, swipe up = Tab Switcher, swipe down = Omnibox/Search with `KiriSpring`, strict `scrollY == 0` pull-to-refresh, edge-swipe back/forward, and long-press uBO Lite `HIGH ↔ LOW` quick toggle.
- **Settings & Productivity:** Static clean blur Settings headers (`clipToBounds()`), Color Source (`Classic` / `Wallpaper` / `Custom` with an HSV picker and curated tone snap), Glass controls & Home modules, clipboard paste chip, pre-download rename dialog, Grid (default) / List Downloads with native image, video, APK, and PDF previews, and 6-minute idle RAM tab suspension when `tabs.size >= 3`.
- **Download Handling:** Data and blob image URLs are saved as real files; extensionless or generic downloads use file signatures to select their final type and filename.
- **90/120 Hz Composition Hygiene:** Defer scroll/progress state reads inside modifier lambdas (`Modifier.offset { ... }`, `graphicsLayer { ... }`) so WebView scrolling never triggers full-tree recomposition, and reuse `FrostedIcons` vector paths and `material-icons-core`.
