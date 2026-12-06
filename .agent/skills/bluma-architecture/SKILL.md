---
name: bluma-architecture
description: >-
  Project-specific architecture, Bluma Design (Terracota Eterea) UI blueprint, and
  strict build guardrails for Bluma (KIRI-Browser). Use before writing or refactoring
  any Kotlin, Jetpack Compose, WebView, resource, localization, or CI/CD code so global
  skills align with Bluma's < 5 MB APK budget, cloud-only GitHub Actions builds, and OTA locales.
---

# Bluma Architecture & Guardrails

Always read [`BRAND.md`](../../../BRAND.md) as the single source of truth before implementing features or modifying UI, branding, or architecture.

## 1. Connecting Global Skills to Bluma

Combine the globally installed skills (`~/.gemini/antigravity/skills/` and `.github/skills/`) with Bluma's constraints:

| Domain | Global Skills to Apply | Bluma Constraint |
|---|---|---|
| Liquid Glass, Glassmorphism & Gestures | `apple-design`, `liquid-glass-design`, `gestures` | Powers **Bluma Design** translucent frosted/Liquid Glass capsule, 1:1 finger-tracking horizontal tab swipes, swipe-down search, swipe-up tabs, and smooth sheets using `Haze` + AGSL refraction + Compose physics |
| Jetpack Compose & 90/120 Hz Performance | `compose-performance`, `jetpack-compose-performance`, `compose-state-and-effects`, `compose-component-design`, `compose-animations` | Smooth 90/120 Hz rendering over `WebView`, strict state hoisting, deferred reads, and `KiriSpring.noBouncy()` + `.coerceAtLeast(0.dp)` on animated paddings |
| Material 3 & Edge-to-Edge | `material-3`, `edge-to-edge` | Dynamic Material You (`dynamicDarkColorScheme` / `dynamicLightColorScheme`), AMOLED Black, `enableEdgeToEdge()`, and safe `WindowInsets` |
| APK Size & Cloud CI/CD | `r8-analyzer`, `github-actions-templates` | Strict **< 5 MB** split Release APK budget (`isMinifyEnabled = true`, `isShrinkResources = true`), cloud-only builds in `.github/workflows/build-apk.yml` |

## 2. Non-Negotiable Technical Rules

1. **Ultra-Lightweight Budget (< 5 MB APK):**
   - Core stack: Kotlin, Jetpack Compose, Material 3 (`1.5.0+` Expressive), `android.webkit.WebView` / `androidx.webkit`, and `dev.chrisbanes.haze`.
   - **Forbidden:** Coil, Glide, Retrofit, Room, AppCompat, GeckoView, bundled Chromium binaries, and `material-icons-extended`.
   - Use Android built-in APIs (`HttpURLConnection`, `BitmapFactory`, `XmlPullParser`, `TextToSpeech`, `PrintManager`, `SharedPreferences`, `org.json`) and custom vector paths (`FrostedIcons` / `material-icons-core`).
   - Keep `applicationId = "com.frostbrowser.app"` locked for seamless updates.

2. **Cloud-Only Compilation (GitHub Actions):**
   - **Never** run `gradle` or `./gradlew` locally.
   - All compilation, R8 shrinking, and releases happen exclusively in `.github/workflows/build-apk.yml` upon `git push origin main` (or `v*` tags).

3. **100% English Base + OTA Language Packs (`locales/`):**
   - Compile only `app/src/main/res/values/strings.xml` (no `values-es` or hardcoded UI strings).
   - Keep downloadable XML packs in `locales/` (`locales/manifest.json`: `en`, `es`, `ru`, `ja`, `pt`) with exact 1:1 string-key parity.

## 3. Bluma Design Identity (*Terracota Etérea*)

Bluma uses a single, original visual identity (**Bluma Design — Terracota Etérea**) paired with a lightweight core engine (`WebView`, `UBOLiteEngine`, `YouTubeAdShield`, tab manager, history, bookmarks, downloads, and OTA `locales/`):

- **Prohibited:** Never imitate Chrome, Safari, or any other browser's UI, and never reintroduce a multi-browser style switcher or style-selection onboarding.
- **Visual System:** AMOLED `#000000` / Pergamino `#F5F3EE`, `#161210` glass surface with `1.dp` `#24E8A87C` border, `#D97757` Terracotta, `#E8A87C` Honey Amber, `Newsreader` + `Inter` + `Plus Jakarta Sans` typography, `Haze` + AGSL Liquid Glass refraction, and `Classic` / `Wallpaper` / `Custom (Pantone)` color sources.

## 4. Mandatory MCP Workflow Before Coding

1. Query `context7` for up-to-date Jetpack Compose, Material 3, `Haze`, and `androidx.webkit` APIs.
2. Use `sequential-thinking` to plan multi-file architectural refactors cleanly.
3. Use `github` to inspect GitHub Actions workflow runs, build logs, and releases.
