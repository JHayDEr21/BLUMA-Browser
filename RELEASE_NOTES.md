# Bluma Browser v3.0.1

> **Navega sin peso — Weightless browsing.**
> Actualización enfocada en aislamiento real de privacidad, tipografía avanzada en el Patio, píldora flotante viva, motor `WebView` refinado y correcciones críticas bajo el límite estricto de `< 5 MB`.

## ✦ Novedades (Español)

- **Modo Incógnito 100 % aislado:** proceso separado (`:incognito`) con almacenamiento `WebView` independiente (`setDataDirectorySuffix("incognito")`), bloqueo de cookies de terceros, cabeceras `Sec-GPC: 1` / `DNT: 1`, sin historial ni autocompletado y borrado completo en disco y RAM al cerrar.
- **Patio personalizable:** selector de fuentes incluidas o locales (`.ttf`/`.otf` importadas en `filesDir/custom_fonts/`), opacidad vectorial 100 % nítida sin pixelación y desenfoque (`blur`) interior dentro de las letras con borde especular.
- **Píldora flotante viva:** filamento luminoso de progreso terracota/ámbar integrado en el borde especular superior y vista previa rápida (**Tab Peek**) al deslizar horizontalmente entre pestañas.
- **Motor WebView refinado:** Modo Lectura personalizable (*Niebla*), menú contextual al mantener pulsado (`hitTestResult`), *Buscar en la página* con contador tabular, tarjetas editoriales de error, inspector SSL rápido y congelación automática de pestañas inactivas para ahorrar RAM.
- **Correcciones críticas y Actualizador:** respaldo nativo a PDF cuando `PrintManager` no está disponible, traducción DOM en vivo por lotes sin errores HTTP `429`, captura fiable de descargas `blob:` revocadas, actualizador sin HTTP `403` y modal automático de *Novedades*.

## ✦ What's New (English)

- **100% Isolated Incognito Mode:** dedicated `:incognito` process with an isolated `WebView` data directory (`setDataDirectorySuffix("incognito")`), third-party cookie blocking, `Sec-GPC: 1` / `DNT: 1` headers, disabled autofill/geolocation/history, and complete disk and RAM wipe on close.
- **Customizable Patio:** built-in typography presets or local `.ttf`/`.otf` font import (`filesDir/custom_fonts/`), crisp native vector text opacity, and inner glyph blur with a specular contour border.
- **Live Floating Pill:** luminous terracotta/amber progress filament along the upper specular rim and floating **Tab Peek** cards when swiping between tabs.
- **Refined WebView Engine:** customizable Editorial Reader Mode, frosted long-press context menu, Find in Page with tabular counters, editorial error pages, quick SSL site inspector, and idle tab freezing to reduce RAM usage.
- **Critical Fixes & Updater:** native PDF export fallback when `PrintManager` is unavailable, batched live DOM translation avoiding HTTP `429`, reliable capture of revoked `blob:` downloads, HTTP `403`-free updater requests, and automatic *What's New* release notes modal.
