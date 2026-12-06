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
| **Core Canvas** | AMOLED `#000000` (Dark) / Pergamino `#F5F3EE` (Light) | Editorial canvas backgrounds |
| **Elevated Mist** | `#161210` (Dark glass) / `#FAF9F5` (Light glass) | Floating capsules, cards, sheets, and menus |
| **Terracota Primary** | `#D97757` *(Light: `#C15F3C`)* | Primary accent, integrated `2dp` pill progress, CTAs |
| **Ámbar Miel** | `#E8A87C` | Secondary warm highlight and borders |
| **Text Ivory / Ink** | `#F4F1EA` *(Dark)* / `#1C1B19` *(Light)* | Primary typography (`Newsreader`, `Inter`, `Plus Jakarta Sans`) |
| **Dynamic Color Engine** | `Classic`, `Wallpaper` (Material You), `Custom` (HSV + Pantone snap) in `Bluma` & `Material Classic`; strictly neutral in `Saferi` | No Material You leaks in `Saferi` |

### Frosted Glass & Expressive Motion Rules
- **Edge-to-Edge Canvas:** Always render content edge-to-edge (`enableEdgeToEdge()`) behind translucent navigation surfaces.
- **Real-Time Blur & AGSL Refraction:** `Haze` + custom AGSL `RuntimeShader` optical Fresnel border refraction (`API 33+`) on `Bluma` and `Saferi` floating chrome, with strictly **`0.dp` blur** opaque Material You surfaces across all `Material Classic` chrome, menus, sheets, and dialogs.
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

## 5. Hybrid 3-Theme Visual Architecture (`BrowserStyleMode`)

> All 3 visual themes share a single core engine (`WebView`, `UBOLiteEngine`, tab state + 6-min idle tab suspension when `tabs.size >= 3`, history, bookmarks, pre-download rename & theme-aware Downloads grid/list, clipboard paste chip, and OTA `locales/` strings) while swapping only the stateless Compose chrome shell within the strict **< 5 MB APK** budget and **90/120 Hz** smoothness targets.

| `BrowserStyleMode` | Chrome Placement & Geometry | Material & Visual Surface | Navigation, Gestures & Modals |
|---|---|---|---|
| **1. `Bluma`** *(Default — Terracota Etérea)* | **Floating Capsule** (`24dp`, bottom `widthIn(max = 540dp)`) | `#000000` AMOLED / `#F5F3EE` Pergamino, Color Engine (`Classic` Terracota, `Wallpaper`, `Custom` + Pantone), `Newsreader` + `Inter` + `Plus Jakarta Sans`, `Haze` + AGSL Liquid Glass | `2dp` primary progress, swipe up = Tabs, swipe down = Omnibox, horizontal = switch tab (`1.5×` axis lock), menu progressive scroll fade + long-press uBO `HIGH ↔ LOW`, Grid/List Downloads |
| **2. `Material Classic`** *(Chrome Android)* | **Fixed Top Bar** + compact **Omnibox** + `[N]` square counter | Crisp opaque Material 3 surfaces (**0.dp blur** everywhere) + Color Engine (`Classic`, `Wallpaper` Material You, `Custom` + Pantone) | Top 5-icon action row + pure vertical overflow list (`Settings`-only footer), 2×N tab grid + FAB, Classic List Downloads |
| **3. `Saferi`** *(Apple iOS 26 Liquid Glass)* | **Separated Floating Elements** (detached capsule + circular side buttons) | Pure neutral Apple aesthetics (**NO Material You**), GPU AGSL optical Fresnel `Liquid Glass` (`API 33+`) or soft `Blur` | Horizontal swipe tab switch, swipe up = Tabs, swipe down = Omnibox, dynamic scroll minimization, iOS label-left/icon-right sheets with fading scroll edge, Grid/List Downloads |

### Architectural Decoupling Rules (When Implementing)
- **Stateless Chrome Shells:** `BrowserThemeStyle` selects the presentation shell only; URL, progress, SSL status, tab count, and callbacks come from a single hoisted state holder (`state hoisting`).
- **90/120 Hz Composition Hygiene:** Defer scroll/progress state reads inside modifier lambdas (`Modifier.offset { ... }`, `graphicsLayer { ... }`) so WebView scrolling never triggers full-tree recomposition.
- **Zero Extra Assets:** Reuse `FrostedIcons` vector paths and `material-icons-core` across all 3 themes.
