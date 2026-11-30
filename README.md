<div align="center">

<img src="assets/hero-banner.svg" alt="Kiri — Weightless browsing" width="100%" />

<br /><br />

**Kiri** (*"Weightless browsing"*) is an ultra-lightweight (~3 MB) Android browser powered by **Android System WebView**, **Jetpack Compose**, and real-time **Frosted Glass** (`Haze`), featuring a built-in **uBlock Origin Lite** filtering engine, **OTA language packs**, and zero telemetry.

*Navegador Android ultraligero (~3 MB) con interfaz Material 3 Expressive, cristal esmerilado en tiempo real, bloqueador uBlock Origin Lite, idiomas OTA desde GitHub y cero rastreo.*

<br />

<a href="https://github.com/JHayDEr21/KIRI-Browser/releases">
  <img src="https://img.shields.io/github/downloads/JHayDEr21/KIRI-Browser/total?style=for-the-badge&labelColor=161b22&color=21262d" alt="Total Downloads" />
</a>
<a href="https://github.com/JHayDEr21/KIRI-Browser/stargazers">
  <img src="https://img.shields.io/github/stars/JHayDEr21/KIRI-Browser?style=for-the-badge&labelColor=161b22&color=21262d" alt="GitHub Stars" />
</a>
<a href="https://github.com/JHayDEr21/KIRI-Browser/network/members">
  <img src="https://img.shields.io/github/forks/JHayDEr21/KIRI-Browser?style=for-the-badge&labelColor=161b22&color=21262d" alt="Forks" />
</a>
<a href="https://github.com/JHayDEr21/KIRI-Browser/releases/latest">
  <img src="https://img.shields.io/github/v/release/JHayDEr21/KIRI-Browser?style=for-the-badge&labelColor=161b22&color=21262d" alt="Latest Release" />
</a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&labelColor=161b22&color=21262d" alt="Android 8.0+" />
<a href="LICENSE">
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge&labelColor=161b22&color=21262d" alt="License GPL-3.0" />
</a>

</div>

---

> [!TIP]
> Download **Kiri** exclusively from the official [GitHub Releases](https://github.com/JHayDEr21/KIRI-Browser/releases) page to receive consistently signed APKs that install cleanly over previous versions without losing your history, bookmarks, or Playground layout.

> [!NOTE]
> **Kiri** runs on **Android 8.0 (Oreo) and above**, with **Material You** wallpaper dynamic theming enabled automatically on **Android 12+**.

---

## How to install

1. Open the [Releases](https://github.com/JHayDEr21/KIRI-Browser/releases/latest) page and download the APK that matches your device architecture.
2. Tap the downloaded `.apk` file and allow installation from your browser/file manager if prompted.
3. Launch **Kiri** and complete the quick **Onboarding** flow to pick your preferred **OTA language pack**, bar style (*Floating Pill* or *Classic*), theme (*System*, *Light*, *Dark*, or *AMOLED Black*), and search engine.
4. Optionally set **Kiri** as your default browser on the final onboarding screen or in Android System Settings.

### Choosing the right APK

| Build | Use it when |
|---|---|
| **`Kiri-v2.0.0-arm64-v8a.apk`** | Recommended for almost all modern 64-bit Android smartphones and tablets. |
| **`Kiri-v2.0.0-armeabi-v7a.apk`** | Needed only for older 32-bit ARM Android devices. |

---

## Preview

<p align="center">
  <img src="assets/preview-1.png" alt="Frosted Glass UI" width="100%" />
</p>
<p align="center">
  <img src="assets/preview-2.png" alt="Home Playground" width="100%" />
</p>
<p align="center">
  <img src="assets/preview-3.png" alt="Privacy &amp; Tabs" width="100%" />
</p>
<p align="center">
  <img src="assets/preview-4.png" alt="OTA Languages" width="100%" />
</p>

*(Maintainers can generate updated 1280×640 gallery cards offline using [tools/preview-studio.html](tools/preview-studio.html).)*

---

## FAQ

<details>
<summary><strong>Does Kiri collect any analytics, telemetry, or personal data?</strong></summary>

No. Kiri has **zero telemetry**, no user accounts, and no analytics SDKs. History, bookmarks, downloads, and Playground layouts stay locally on your device. Private tabs never write to persistent browsing history.

</details>

<details>
<summary><strong>How does the built-in uBlock Origin Lite engine work?</strong></summary>

`UBOLiteEngine` intercepts requests inside `shouldInterceptRequest` using an $O(1)$ in-memory `HashSet` combined with updatable static host lists cached in `filesDir/filters/`. You can switch between **Basic**, **Balanced**, and **Strict** (including cosmetic CSS ad and cookie-banner hiding) or whitelist individual domains directly from the SSL lock panel or menu.

</details>

<details>
<summary><strong>How do OTA Language Packs work without inflating the APK?</strong></summary>

Only **English** (`app/src/main/res/values/strings.xml`) is compiled into the APK. Other languages (`es`, `ru`, `ja`, `pt`, and community additions) live as standard Android `.xml` files in [`locales/`](locales/) and are downloaded on demand from GitHub and applied live without restarting Kiri. See [`CONTRIBUTING.md`](CONTRIBUTING.md) to add a new language.

</details>

<details>
<summary><strong>Can I customize the Home Playground ("Patio") and typography?</strong></summary>

Yes. You can set a custom wallpaper with adjustable blur and dimming, rearrange **Quick Access** shortcuts in a horizontal carousel or grid, drag and drop clock/text widgets or PNG stickers on the canvas, and import custom `.ttf` / `.otf` fonts from **Settings > Appearance**.

</details>

<details>
<summary><strong>How can I improve performance on older or modest GPUs?</strong></summary>

Open **Settings > Appearance** and reduce the **Glass Blur Radius** slider or switch the theme to **AMOLED Black**. You can also enable **Data Saver (No Images)** in **Settings > Privacy** or the popup menu for ultra-fast loading on slow connections.

</details>

---

## How to build it yourself

### Option A — Cloud Build via GitHub Actions (No local SDK needed)
1. **Fork** `JHayDEr21/KIRI-Browser`.
2. Push changes to `main` (or push a version tag like `v2.0.0`).
3. GitHub Actions automatically runs [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) on `ubuntu-latest`, compiles minified split APKs (`arm64-v8a` and `armeabi-v7a`), and uploads them as build artifacts (or publishes a GitHub Release on `v*` tags).
4. *(Optional)* Add a `KEYSTORE_BASE64` repository secret to sign releases with your persistent release keystore.

### Option B — Local Build with Android Studio / Gradle
1. Clone the repository:
   ```bash
   git clone https://github.com/JHayDEr21/KIRI-Browser.git
   cd KIRI-Browser
   ```
2. Open the project in **Android Studio** (or ensure **JDK 21** and Android SDK Platform `35` are installed).
3. Build release split APKs:
   ```bash
   ./gradlew assembleRelease
   ```
   Outputs will be placed in `app/build/outputs/apk/release/`.

---

## Credits & Open-Source Acknowledgments

### Creator & Maintainer
- **Jhayder ([`@JHayDEr21`](https://github.com/JHayDEr21))** — Original concept, visual design, architecture, and development of **Kiri**.

### Core Libraries & Engine
- **Chris Banes ([`@chrisbanes`](https://github.com/chrisbanes))** — [`Haze`](https://github.com/chrisbanes/haze) for the real-time Frosted Glass and progressive blur rendering engine.
- **Android Jetpack & AndroidX WebKit Team (Google)** — Jetpack Compose, Material 3 Expressive, `androidx.webkit`, and Android System WebView.

### Filtering, Design & Browser Inspirations
- **Raymond Hill ([`@gorhill`](https://github.com/gorhill))** — [`uBlock Origin Lite`](https://github.com/gorhill/uBlock) for the lightweight static & cosmetic filtering architecture.
- **Arcbase Project ([`@arcbaseproject`](https://github.com/arcbaseproject))** — [`Eddy`](https://github.com/arcbaseproject/Eddy) for clean modular menu organization and lightweight WebView browser patterns.
- **Miguel Ángel Rodríguez ([`@marodriguezd`](https://github.com/marodriguezd))** — [`material-3-frosted`](https://github.com/marodriguezd/material-3-frosted) for Frosted Glass Material 3 surface guidelines.
- **Meticha ([`@meticha`](https://github.com/meticha))** — [`material-3-expressive-catalog`](https://github.com/meticha/material-3-expressive-catalog) for Material 3 Expressive segmented components and motion patterns.
- **realidkroo ([`@realidkroo`](https://github.com/realidkroo))** — [`Mochy-Music`](https://github.com/realidkroo/Mochy-Music) for inspiration in the hierarchical Settings Hub layout and README presentation.

### Community Translators
Open to everyone contributing `.xml` language packs in [`locales/`](locales/)! Submit a Pull Request to see your language and credit listed here.

---

## Star History

<a href="https://www.star-history.com/#JHayDEr21/KIRI-Browser&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=JHayDEr21/KIRI-Browser&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=JHayDEr21/KIRI-Browser&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=JHayDEr21/KIRI-Browser&type=Date" width="100%" />
  </picture>
</a>
