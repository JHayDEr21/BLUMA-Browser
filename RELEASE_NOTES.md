# Kiri v2.0.0 — Weightless Browsing

**Kiri** (*mist* in Japanese) is an ultra-lightweight Android browser built with **Android System WebView**, **Jetpack Compose**, **Material 3 Expressive**, and real-time **Frosted Glass** surfaces via `Haze` — engineered to stay nimble while delivering a complete everyday browsing experience.

---

## Highlights of Kiri v2.0.0

- **Seamless App Updates:** Persistent release signing support (`kiri-release.jks`) with a locked `applicationId` and strict monotonic versioning (`versionCode = 200`, `versionName = "2.0.0"`), enabling future releases to install directly over existing installations without losing user data.
- **Architecture & Performance:** Ultra-lightweight split APKs (~1.8–4 MB for `arm64-v8a` and `armeabi-v7a`) powered by Android System WebView, Jetpack Compose, and R8 minification & resource shrinking.
- **Material 3 Expressive & Real-Time Frosted Glass:** Dynamic Material You wallpaper theming on Android 12+, AMOLED Black theme, live blur radius and glass opacity sliders via `dev.chrisbanes.haze`, Chameleon adaptive status bar tinting, 5 selectable launcher icons, and dual navigation layouts (Floating Pill or Classic top/bottom bar with smart scroll collapse).
- **Customizable Home Playground ("Patio"):** Gallery background wallpapers with dim/blur controls, **Quick Access** horizontal card carousel with edge fade and HD cached favicons, drag-and-drop interactive clock, custom text widgets, PNG stickers, and custom `.ttf`/`.otf` font import support.
- **Full Browser Experience:** Persistent date-grouped History, Bookmarks manager, Download Manager, Tab Switcher with swipe-to-close and Undo snackbar, Frosted Glass floating text-selection menu, Long-press context menu, **"Mist"** Reader Mode, native Text-to-Speech (*Listen*), native PDF/Print export, interactive SSL Site Info panel, custom User-Agent profiles, and full Android default browser integration.
- **uBlock Origin Lite Engine:** In-memory $O(1)$ domain `HashSet` and updatable static filter lists with **Basic**, **Balanced**, and **Strict** levels, cosmetic CSS ad & cookie-banner hiding, per-site shield toggles, HTTPS-Only mode, third-party cookie blocking, DNT header, and Data Saver (*No Images*).
- **OTA Language Packs & MD3E Onboarding:** Clean built-in English base APK (`values/strings.xml`) with live downloadable `.xml` language packs (`es`, `ru`, `ja`, `pt`) directly from GitHub (`locales/`), animated Material 3 Expressive onboarding with organic morphing Canvas shapes, Developer Mode diagnostic logger (`KiriLogger`), and dedicated **Contribute** hub.
- **Stability Fix in v2.0.0:** Fixed `java.lang.IllegalArgumentException: Padding must be non-negative` caused by bouncy `animateDpAsState` transitions reaching negative `Dp` values on scroll/bar compaction, clamped all dynamic `padding` / `PaddingValues` offsets with `.coerceAtLeast(0.dp)`, and enabled `-keepattributes SourceFile,LineNumberTable` in ProGuard/R8 for readable crash stacktraces in Developer Mode.

---

## Downloads

| Architecture | File | Recommended For |
|---|---|---|
| **ARM64** | `Kiri-v2.0.0-arm64-v8a.apk` | Most modern Android devices |
| **ARM32** | `Kiri-v2.0.0-armeabi-v7a.apk` | Older 32-bit Android devices |
