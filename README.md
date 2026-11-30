# 🌫️ Kiri

> **Navega sin peso.**

[![Compilar APK en la Nube](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml)

**Kiri** (*niebla* en japonés) es un navegador Android ultraligero (< 5 MB) construido sobre **Android System WebView** y **Jetpack Compose** con estética **Material 3 Expressive** y superficies **Frosted Glass** en tiempo real. Diseñado para sentirse rápido, limpio y fluido sin cargar motores pesados ni binarios redundantes.

---

## ✨ Características principales

- **🎨 Material 3 Expressive + Material You:** Colores dinámicos en Android 12+, tipografía personalizable mediante archivos `.ttf` / `.otf`, y transiciones físicas basadas en resortes (`spring()`).
- **🧊 Frosted Glass en tiempo real (`Haze`):** Barra de navegación, menú flotante, barra superior de Ajustes y gestor de pestañas con desenfoque ajustable (`0–40.dp`), opacidad granular (`10%–95%`) y difuminado progresivo (`HazeProgressive`).
- **🦎 Blur Superior Camaleónico + Sistema Dual de Barra:**
  - Margen superior inteligente en `scrollY == 0` teñido automáticamente con el color dominante de la web.
  - Estilo **Píldora flotante** o **Clásica**, en posición **Inferior** o **Superior** (incluyendo **Mini-Isla bajo el notch** con contorno de progreso luminoso).
- **🛡️ Bloqueador nativo $O(1)$ y Privacidad:** Interceptación de anuncios y rastreadores en `shouldInterceptRequest` mediante `HashSet` en memoria, modo **Solo HTTPS**, bloqueo de cookies de terceros, cabecera *Do Not Track*, pestañas privadas y limpieza rápida de datos.
- **🎠 Inicio Kiri con Patio de Juegos y Acceso Directo:** Fondo de galería configurable, modo **Acceso Directo** con favicons HD en caché local y bordes difuminados, más **Patio de Juegos** interactivo para arrastrar, rotar y escalar relojes, textos y stickers PNG.
- **🧭 Listo como Navegador Predeterminado:** Soporte de `ACTION_VIEW` (`http`/`https`), `ACTION_WEB_SEARCH`, `ACTION_PROCESS_TEXT` (*Buscar en Kiri*), manejo de esquemas externos (`intent://`, `mailto:`, `tel:`, `whatsapp://`), `DownloadManager` nativo y diálogos Frosted Glass para permisos web de cámara, micrófono y ubicación.

---

## 🗂️ Estructura del proyecto

```text
├── .github/workflows/
│   └── build-apk.yml                    # Compilación automática en GitHub Actions (Kiri-APK)
├── AGENTS.md                            # Reglas de entorno, peso y arquitectura
├── gradle/libs.versions.toml            # Catálogo de dependencias (Kotlin, AGP, Compose, Haze, WebKit)
└── app/src/main/java/com/frostbrowser/app/
    ├── MainActivity.kt                  # Intents de navegador predeterminado, descargas y edge-to-edge
    ├── adblock/AdBlocker.kt             # Bloqueador nativo O(1) en memoria
    ├── browser/
    │   ├── BrowserTab.kt                # ObservableWebView, pull-to-refresh y muestreo camaleónico
    │   ├── FaviconLoader.kt             # Cargador nativo de favicons HD con caché en cacheDir
    │   └── TabManager.kt                # Multi-pestaña, esquemas externos y permisos web
    ├── settings/
    │   └── BrowserSettings.kt           # Preferencias, fuentes .ttf y Patio de Juegos
    └── ui/
        ├── BrowserScreen.kt             # WebView, blur camaleónico y diálogos de permisos
        ├── theme/Theme.kt               # MaterialExpressiveTheme + fuente personalizada
        └── components/
            ├── FrostHomePage.kt         # Inicio Kiri, Acceso Directo y Patio arrastrable
            ├── FrostedFloatingToolbar.kt# Barra dual, Mini-Isla bajo notch y gestos hápticos
            ├── FrostedPopupMenu.kt      # Menú flotante Frosted Glass
            ├── SettingsScreen.kt        # Configuración jerárquica con blur superior Haze
            └── TabSwitcherSheet.kt      # Gestor de pestañas Frosted Glass
```

---

## ☁️ Compilación en la nube (GitHub Actions)

Este repositorio compila exclusivamente en la nube (sin descargas locales del Android SDK):

1. Cada `push` a `main` o disparo manual (`workflow_dispatch`) ejecuta `gradle assembleRelease` en `ubuntu-latest` con Java 21 y Gradle `8.11.1`.
2. Con **R8 (`isMinifyEnabled = true`)**, **`isShrinkResources = true`** y firma `debug`, genera un APK ultraligero listo para instalar directamente en Android.
3. Descarga el APK desde **[GitHub Actions](https://github.com/JHayDEr21/Frost-Browser/actions)** buscando el artifact **`Kiri-APK`**.

---

## 🛠️ Stack técnico

| Componente | Tecnología / Versión |
| --- | --- |
| Lenguaje | Kotlin `2.1.20` |
| Interfaz | Jetpack Compose (`BOM 2025.12.00`) + Material 3 `1.5.0-alpha04` |
| Frosted Glass | `dev.chrisbanes.haze:haze:1.6.10` |
| Motor Web | Android System WebView + `androidx.webkit:webkit:1.12.1` |
| Build & Minificación | Gradle `8.11.1` + AGP `8.9.1` + R8 Full Mode |
| Compatibilidad | Android `8.0+` (`minSdk 26`, `targetSdk 35`) |
