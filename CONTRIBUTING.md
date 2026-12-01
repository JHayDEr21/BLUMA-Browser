# Contributing to Bluma

Thank you for your interest in improving **Bluma** (*Weightless browsing*). Contributions of bug reports, feature suggestions, translations, and code are always welcome.

---

## 1. Reporting Bugs & Suggesting Features

### Reporting a Bug
Before opening a bug report, please check [existing issues](https://github.com/JHayDEr21/KIRI-Browser/issues) to see if it has already been reported.

You can capture detailed diagnostics directly from inside Bluma:
1. Open **Settings > Advanced** and toggle **Developer Mode** on.
2. Reproduce the issue or crash.
3. Open **Settings > Advanced > Logs & Crash Reports** (or tap **Logs** in the popup menu).
4. Tap **Report on GitHub** to pre-fill a bug report with your device model, Android version, Bluma version, and recent stacktraces/WebView logs—or tap **Copy Logs** and paste them into a [new bug issue](https://github.com/JHayDEr21/KIRI-Browser/issues/new?labels=bug).

### Suggesting a Feature
Have an idea that keeps Bluma fast, clean, and lightweight? Open a [feature request](https://github.com/JHayDEr21/KIRI-Browser/issues/new?labels=enhancement) describing the use case and expected behavior.

---

## 2. Contributing OTA Language Packs (`locales/`)

Bluma ships **English** as its only compiled APK language (`app/src/main/res/values/strings.xml`) to keep the APK tiny. Additional languages are downloaded on demand over GitHub from `locales/`.

To add or update a translation:
1. Fork `JHayDEr21/KIRI-Browser` and clone your fork.
2. Copy `app/src/main/res/values/strings.xml` (or `locales/en.xml`) to `locales/<code>.xml` (for example, `locales/fr.xml` or `locales/de.xml`).
3. Translate the text inside each `<string name="...">...</string>` tag while preserving:
   - **Exact 1:1 key names** (`name="..."`).
   - **Format placeholders** such as `%1$s`, `%1$d`, `%%`, and XML escapes (`&amp;`, `&gt;`, `\'`).
4. Register your language in `locales/manifest.json`:
   ```json
   {
     "code": "fr",
     "name": "French",
     "nativeName": "Français",
     "file": "fr.xml",
     "author": "YourName"
   }
   ```
5. Open a Pull Request against `main`. Once merged, your language pack becomes immediately available OTA inside Bluma.

---

## 3. Submitting Code Pull Requests

- Keep **Bluma** ultra-lightweight: avoid heavy dependencies, native Chromium binaries, or bloated icon sets (`material-icons-extended`).
- Follow existing Jetpack Compose + Material 3 Expressive + `Haze` conventions and ensure `WebView` instances are cleanly released (`stopLoading()`, `removeAllViews()`, `destroy()`) when modified.
- All UI strings must live in `app/src/main/res/values/strings.xml` (English) and `locales/*.xml`, accessed through `kiriStr(...)` / `kiriFmt(...)`.
- Let GitHub Actions verify your PR builds cleanly (`gradle assembleRelease`). Do not commit build artifacts (`*.apk`, `kiri-release.jks`, `/build/`).

---

## Resumen en Español

Gracias por contribuir a **Bluma** (*"Navega sin peso"*):
- **Reportar errores / sugerencias:** Activa **Modo Desarrollador** en *Ajustes > Avanzado*, reproduce el fallo, entra a **Logs y reportes de fallos** y toca **Report on GitHub** para enviar la traza directamente a *Issues*.
- **Nuevos idiomas OTA:** Copia `app/src/main/res/values/strings.xml` a `locales/<codigo>.xml`, traduce los valores manteniendo intactas las claves y marcadores (`%1$s`, `%1$d`), añade tu idioma en `locales/manifest.json` y envía un **Pull Request**.
- **Pull Requests de código:** Mantén la arquitectura ligera (System WebView + Compose + Haze) y evita subir archivos compilados.
