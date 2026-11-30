# 🌫️ Kiri — *Navega sin peso*

[![Compilar y Publicar Kiri APK](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml/badge.svg)](https://github.com/JHayDEr21/Frost-Browser/actions/workflows/build-apk.yml)
[![Release v1.0.0](https://img.shields.io/github/v/release/JHayDEr21/Frost-Browser?label=Release&color=38BDF8)](https://github.com/JHayDEr21/Frost-Browser/releases)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-1E293B?logo=android&logoColor=7DD3FC)

**Kiri** (*niebla* en japonés) es un navegador web Android ultraligero diseñado para ofrecer la estética **Material 3 Expressive** y superficies **Frosted Glass** en tiempo real sin sacrificar fluidez ni memoria. Construido sobre **Android System WebView** y **Jetpack Compose**, compilado con R8 y dividido por arquitectura (`arm64-v8a` y `armeabi-v7a`) para pesar apenas **~2–3 MB**.

---

## ✨ Características principales

- **🎨 Material 3 Expressive + Ícono Adaptativo Material You:** Paleta dinámica del sistema en Android 12+, ícono monocromático temático para Android 13+, tipografía importable (`.ttf` / `.otf`) y físicas de resorte (`spring()`).
- **🧊 Frosted Glass en tiempo real (`Haze`):** Barra de navegación dual (**Píldora flotante** o **Clásica con blur real**), menú contextual, menú de selección de texto, diálogos de permisos y barra superior de Ajustes con desenfoque progresivo (`HazeProgressive`).
- **🦎 Blur Superior Camaleónico:** Detecta el color dominante del borde superior de cada web para fusionar suavemente la barra de estado y aplica desenfoque progresivo al hacer scroll.
- **📖 Modo Lectura "Niebla" y Selección Inteligente:** Extrae artículos limpios con temas (*Cristal*, *Oscuro AMOLED*, *Sepia*) y reemplaza la barra blanca de selección de texto de Android por una píldora Frosted Glass con **Copiar**, **Buscar en Kiri**, **Compartir**, **Seleccionar todo** y **Leer en voz alta (TTS)**.
- **🛡️ Privacidad, Escudos y Ahorro de Datos:** Bloqueador nativo de anuncios y rastreadores en `HashSet` ($O(1)$), modo **Sin Imágenes**, **Solo HTTPS**, bloqueo de cookies de terceros, cabecera *Do Not Track*, pestañas privadas y **Deshacer** cierre de pestaña.
- **🎠 Inicio Kiri + Acceso Directo + Patio de Juegos:** Carrusel **Acceso Directo** con favicons HD en caché y bordes laterales difuminados, fondo de galería configurable y **Patio de Juegos** arrastrable para colocar relojes, textos y stickers PNG.
- **🧭 Navegador Predeterminado Completo:** Soporta enlaces `http`/`https`, `ACTION_WEB_SEARCH`, `ACTION_PROCESS_TEXT` (*"Buscar en Kiri"*), esquemas externos (`intent://`, `mailto:`, `tel:`, `whatsapp://`), `DownloadManager` y permisos web de cámara, micrófono y ubicación.

---

## 📥 Descarga e Instalación (GitHub Releases)

Descarga el APK correspondiente a tu dispositivo desde **[Releases](https://github.com/JHayDEr21/Frost-Browser/releases)**:

| Archivo | Arquitectura | Dispositivos recomendados |
| --- | --- | --- |
| `Kiri-v1.0.0-arm64-v8a.apk` | **ARM64 (64-bit)** | Casi todos los teléfonos Android modernos (2018+) |
| `Kiri-v1.0.0-armeabi-v7a.apk` | **ARM32 (32-bit)** | Dispositivos Android antiguos o de gama de entrada |

*(Ambos APKs vienen optimizados con R8 Full Mode, `isShrinkResources = true` y listos para instalación directa).*

---

## 🗂️ Arquitectura ultraligera

```text
├── .github/workflows/
│   └── build-apk.yml                    # Compilación dividida ARM64/ARM32 y publicación automática de Releases
├── gradle/libs.versions.toml            # Catálogo de dependencias (Kotlin, AGP, Compose, Haze, WebKit)
└── app/src/main/java/com/frostbrowser/app/
    ├── MainActivity.kt                  # Intents de navegador predeterminado, permisos y descargas
    ├── adblock/AdBlocker.kt             # Bloqueador nativo O(1) en memoria
    ├── browser/
    │   ├── BrowserTab.kt                # ObservableWebView, ActionMode personalizado y muestreo camaleónico
    │   ├── FaviconLoader.kt             # Cargador nativo de favicons HD y avatar con caché local
    │   └── TabManager.kt                # Multi-pestaña, Sin Imágenes, lector, long-press y deshacer cierre
    ├── settings/
    │   └── BrowserSettings.kt           # Preferencias, fuentes .ttf, Patio de Juegos y backup .json
    └── ui/
        ├── BrowserScreen.kt             # Edge swipe, selección Frosted, menú contextual y diálogos
        ├── theme/Theme.kt               # MaterialExpressiveTheme + fuente personalizada .ttf
        └── components/
            ├── FrostHomePage.kt         # Inicio Kiri, Acceso Directo HD y Patio arrastrable
            ├── FrostedFloatingToolbar.kt# Barra dual con blur real y gestos hápticos
            ├── FrostedPopupMenu.kt      # Menú flotante con Modo Lectura y Sin Imágenes
            ├── ReaderModeSheet.kt       # Lector inmersivo "Niebla"
            ├── SettingsScreen.kt        # Configuración jerárquica, backup .json y Acerca de Kiri
            └── TabSwitcherSheet.kt      # Gestor Frosted fusionado con barra de estado + Deshacer
```

---

## 👤 Créditos

Desarrollado por **Jhayder** ([@JHayDEr21](https://github.com/JHayDEr21)) — Repositorio oficial: [JHayDEr21/Frost-Browser](https://github.com/JHayDEr21/Frost-Browser).
