# Bluma Browser — Orion Store Submission Sheet (`v3.0.0`)

Guía lista para copiar y pegar al registrar **Bluma Browser** en **Orion Store**. Todas las URLs han sido verificadas con `curl -sI` (`HTTP/2 200`, `content-type: image/png`).

---

## Sección 1 — Origen

URL canónica del repositorio en GitHub (`HTTP/2 200`):

```text
https://github.com/JHayDEr21/BLUMA-Browser
```

> Nota: `git remote get-url origin` apunta a `https://github.com/JHayDEr21/KIRI-Browser.git`, el cual redirige (`HTTP 301`) a `https://github.com/JHayDEr21/BLUMA-Browser`.

---

## Sección 2 — Detalles

- **Nombre:**

```text
Bluma Browser
```

- **Categoría:**

```text
Browsers
```

- **Autor:**

```text
Jhayder
```

- **ID de la app:**

```text
bluma-browser
```

---

## Sección 3 — Ficha en la tienda

### Descripción lista para copiar (English)

```text
Bluma Browser — Weightless browsing with editorial warmth and frosted glass.

Built with Kotlin, Jetpack Compose, and Android System WebView, Bluma delivers a calm, fast, and original browsing experience in under 5 MB—with zero accounts, zero analytics SDKs, and zero background bloat.

Key features:
• Ethereal Terracotta & Frosted Glass: Floating bottom pill with real-time blur, AGSL refraction (Android 13+), and true separation between Dark and AMOLED Black.
• Custom Tonal Engine: Choose Classic (Terracotta Etérea), Wallpaper (Material You dynamic colors), or Custom (2D HSV color picker + curated tone snap) alongside 4 adaptive launcher icons.
• uBO Lite (3 Levels): Real-time Low, Medium, and High content blocking with O(1) domain interception, cosmetic filtering, HTTPS-Only mode, and third-party cookie blocking.
• Live In-Page Translation: Translate visible page text directly in the DOM without leaving your tab, and toggle back to the original text with a single tap.
• Smart Downloads: Magic-byte file type detection (with proper blob:/data:image handling), pre-download rename dialog, and Grid/List previews for images, videos, APKs, and PDFs.
• Calibrated Ergonomics: Swipe-on-pill tab switching, scroll-top pull-to-refresh (scrollY == 0), quick clipboard paste chip, and automatic idle tab suspension.
```

### Descripción lista para copiar (Español)

```text
Bluma Browser — Navegación ligera con calidez editorial y cristal esmerilado.

Construido con Kotlin, Jetpack Compose y Android System WebView, Bluma ofrece una experiencia de navegación serena, rápida y original en menos de 5 MB, sin cuentas, sin SDKs de analítica ni procesos innecesarios en segundo plano.

Características principales:
• Terracota Etérea y Cristal Esmerilado: Píldora inferior flotante con desenfoque en vivo, refracción AGSL (Android 13+) y separación real entre modo Oscuro y Negro AMOLED.
• Motor Tonal Personalizado: Elige entre Clásico (Terracota Etérea), Fondo de pantalla (colores dinámicos Material You) o Personalizado (selector HSV 2D + ajuste tonal) junto con 4 iconos adaptables.
• uBO Lite de 3 Niveles: Bloqueo en tiempo real Bajo, Medio y Alto con interceptación O(1), filtrado cosmético, modo solo HTTPS y bloqueo de cookies de terceros.
• Traducción en Vivo en la Página: Traduce el texto visible directamente en el DOM sin salir de la pestaña y vuelve al idioma original con un solo toque.
• Descargas Inteligentes: Detección por firma de bytes (con soporte real para blob: y data:image), diálogo previo para renombrar y vista en cuadrícula/lista con miniaturas reales para imágenes, videos, APKs y PDFs.
• Ergonomía Calibrada: Cambio de pestañas deslizando en la píldora, pull-to-refresh solo en el tope (scrollY == 0), chip rápido de portapapeles y suspensión automática de pestañas inactivas.
```

### Icono de la app (`512×512`)

- **Estado verificado:** `HTTP/2 200` · `content-type: image/png`

```text
https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/bluma-icon-512.png
```

---

## Sección 4 — Versión

- **Nombre del paquete (`applicationId` de `app/build.gradle.kts`):**

```text
com.frostbrowser.app
```

- **Palabra clave de la versión:**

```text
arm64
```

> Extraído de `app/build.gradle.kts` (`splits.abi` con `isUniversalApk = false`, `versionCode = 300`, `versionName = "3.0.0"`). La release `v3.0.0` publica APKs divididos por arquitectura (`Bluma-v3.0.0-arm64-v8a.apk`, `Bluma-v3.0.0-armeabi-v7a.apk`, `Bluma-v3.0.0-x86_64.apk`, `Bluma-v3.0.0-x86.apk`), por lo que corresponde `arm64` para dispositivos Android actuales.

---

## Sección 5 — Capturas de pantalla y Banners

Todas las rutas en `assets/store/` verificadas con `curl -sI`:

### Capturas verticales (`1080×2400`)

1. **Inicio Terracota Etérea (AMOLED + Píldora flotante)** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/01_home_terracota.png
   ```
2. **Navegación con píldora esmerilada** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/02_browsing_pill.png
   ```
3. **Motor tonal personalizado (Appearance & Colors)** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/03_appearance_tonal.png
   ```
4. **Traducción en vivo en página** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/04_live_translation.png
   ```
5. **Descargas inteligentes (Grid con vistas previas)** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/05_smart_downloads.png
   ```

### Banners

6. **Banner Orion Store (`1024×500`)** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/banner_orion_1024x500.png
   ```
7. **Banner GitHub (`1280×640`)** — `HTTP/2 200` · `image/png`
   ```text
   https://raw.githubusercontent.com/JHayDEr21/BLUMA-Browser/main/assets/store/banner_github_1280x640.png
   ```

---

## Sección 6 — Insignia y Enlace Directo de Orion Store

### Bloque Markdown listo para `README.md`

```markdown
[![Get it on Orion Store](https://raw.githubusercontent.com/RookieEnough/Orion-Store/main/assets/orion-badge.png)](https://rookieenough.github.io/Orion-Data/app/?id=bluma-browser)
```

### Enlace profundo (`Deep Link`)

```text
orionstore://app/bluma-browser
```
