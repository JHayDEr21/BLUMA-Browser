# ❄️ Frost Browser

[![Compilar APK en la Nube](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml)

Navegador web Android ultraligero diseñado con **Material 3 Expressive**, superficies **Frosted Glass** en tiempo real y el motor nativo **Android System WebView**, compilado automáticamente en la nube mediante GitHub Actions con un tamaño objetivo menor a **4 MB**.

---

## ✨ Características

- **🎨 Material You Dinámico + Material 3 Expressive:** Usa `dynamicDarkColorScheme` y `dynamicLightColorScheme` en Android 12+ (`MaterialExpressiveTheme` con `MotionScheme.expressive()`) para adaptar la interfaz a los colores del sistema y transiciones con físicas de resorte (`spring()`).
- **🧊 Superficies Frosted Glass en tiempo real:** Modo `enableEdgeToEdge()` a pantalla completa con barra flotante inferior tipo píldora y selector de pestañas desenfocados mediante `dev.chrisbanes.haze` (`blurRadius = 20.dp`, `surfaceContainerHigh` al `72%` y borde fino de `0.5.dp`).
- **🛡️ Bloqueador nativo de anuncios y rastreadores ($O(1)$):** Intercepta peticiones de red en `shouldInterceptRequest` usando un `HashSet` en memoria (`AdBlocker`), con contador en vivo por pestaña e interruptor en el menú.
- **📑 Multi-pestaña real sin fugas de RAM:** Mantiene las pestañas activas en memoria (`TabManager`) y libera cada `WebView` al cerrar la pestaña (`stopLoading()`, `removeAllViews()`, `destroy()`).
- **⬇️ Descargas y controles esenciales:** Barra inteligente de URL/búsqueda (DuckDuckGo), botón Atrás/Adelante, Recargar/Detener, vista de escritorio/móvil, manejo nativo de gesto Atrás (`BackHandler`) y descargas integradas con `DownloadManager`.

---

## 🗂️ Estructura del proyecto

```text
├── .github/workflows/
│   └── build-apk.yml                  # Compilación automática en GitHub Actions (gradle assembleRelease)
├── AGENTS.md                          # Reglas de arquitectura, diseño y entorno del proyecto
├── gradle/libs.versions.toml          # Catálogo de dependencias (Kotlin, AGP, Compose, Haze)
└── app/src/main/java/com/frostbrowser/app/
    ├── MainActivity.kt                # Entrada Edge-to-Edge y gestor de descargas
    ├── adblock/AdBlocker.kt           # Bloqueador O(1) con HashSet en memoria
    ├── browser/
    │   ├── BrowserTab.kt              # Estado reactivo por pestaña
    │   └── TabManager.kt              # Ciclo de vida de WebView y multi-pestaña
    └── ui/
        ├── BrowserScreen.kt           # Contenedor principal WebView + overlays
        ├── theme/Theme.kt             # MaterialExpressiveTheme + Dynamic Color
        └── components/
            ├── FrostedFloatingToolbar.kt  # Barra flotante inferior Frosted Glass
            ├── FrostedIcons.kt            # Iconos vectoriales minimalistas
            └── TabSwitcherSheet.kt        # Selector de pestañas con animaciones spring()
```

---

## ☁️ Compilación en la nube y descarga del APK

Este repositorio está configurado para compilar exclusivamente en GitHub Actions (sin necesidad de instalar Android SDK ni compilar localmente):

1. Cada `push` a `main` (o ejecución manual `workflow_dispatch`) dispara el workflow **`Compilar APK en la Nube`** en [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml).
2. GitHub Actions ejecuta `gradle assembleRelease` con **R8 (`isMinifyEnabled = true`)**, **`isShrinkResources = true`** y firma `debug` lista para instalar directamente en Android.
3. Puedes descargar el APK desde la pestaña **[Actions](https://github.com/JHayDEr21/Frost-Browser/actions)** en el artifact **`FrostBrowser-APK`**.

---

## 🛠️ Stack tecnológico

| Componente | Versión / Tecnología |
| --- | --- |
| Lenguaje | Kotlin `2.1.20` |
| UI | Jetpack Compose (`BOM 2025.12.00`) + Material 3 `1.5.0-alpha04` |
| Frosted Glass | `dev.chrisbanes.haze:haze:1.6.10` |
| Motor Web | Android System WebView (`android.webkit.WebView`) |
| Build | Gradle `8.11.1` + AGP `8.9.1` + R8 Full Mode |
| Compatibilidad | Android `8.0+` (`minSdk 26`, `targetSdk 35`) |
