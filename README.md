<div align="center">

<img src="./assets/store/banner_github_1280x640.png" width="100%" alt="Bluma Browser v3.0.0 — Weightless browsing" />

<br /><br />

<img src="./assets/bluma-icon-512.png" width="96" alt="Bluma app icon" />

<h1>Bluma Browser</h1>
<p><em>Lightweight browsing with editorial warmth and frosted glass</em></p>

<p>
  <img src="https://img.shields.io/badge/Android-10%2B-D97757?style=for-the-badge&labelColor=161210" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Kotlin-%26%20Jetpack%20Compose-D97757?style=for-the-badge&labelColor=161210" alt="Kotlin and Jetpack Compose" />
  <img src="https://img.shields.io/badge/APK-%3C%205%20MB-D97757?style=for-the-badge&labelColor=161210" alt="APK under 5 MB" />
  <img src="https://img.shields.io/badge/Privacy-0%20Trackers-D97757?style=for-the-badge&labelColor=161210" alt="Zero trackers" />
  <a href="https://github.com/JHayDEr21/BLUMA-Browser/releases/latest">
    <img src="https://img.shields.io/github/v/release/JHayDEr21/BLUMA-Browser?label=Latest%20Release&style=for-the-badge&labelColor=161210&color=D97757" alt="Latest release" />
  </a>
</p>

</div>

---

Bluma is an original Android browser shaped around calm, focused browsing—not a generic interface clone or a bundle of background services. Its floating bottom pill brings navigation and controls together in a frosted-glass surface.<br />
The canvas moves between true AMOLED black (`#000000`) and warm parchment (`#F5F3EE`), framed by warm charcoal (`#161210`), terracotta (`#D97757`), and honey amber (`#E8A87C`).<br />
Lightweight by design, Bluma favors efficient navigation, restrained background activity, and user-controlled protection. No accounts, analytics SDKs, or first-party telemetry.

## Screenshots

<div align="center">
<table>
  <tr>
    <td align="center" width="20%">
      <img src="./assets/store/01_home_terracota.png" alt="Terracota Home" /><br />
      <sub><b>Terracota Home</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/02_browsing_pill.png" alt="Frosted Floating Pill" /><br />
      <sub><b>Frosted Pill</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/03_appearance_tonal.png" alt="Custom Tonal Engine" /><br />
      <sub><b>Tonal Engine</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/04_live_translation.png" alt="Live In-Page Translation" /><br />
      <sub><b>Live Translation</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/05_smart_downloads.png" alt="Smart Downloads Grid" /><br />
      <sub><b>Smart Downloads</b></sub>
    </td>
  </tr>
</table>
</div>

## Features

| Experience | What it offers |
|---|---|
| **Ethereal Terracotta & Glass** | A floating bottom pill with specular depth, live-blurred headers, and a real distinction between *Dark* and *AMOLED Black*. |
| **Custom Tonal Engine** | Three color modes: *Classic*, *Wallpaper* with Material You, and *Custom* with a complete tonal palette. |
| **Four Adaptive App Icons** | Switch between Ethereal Terracotta, AMOLED Obsidian, Editorial Parchment, and Solar Amber from Appearance settings. |
| **Three uBO Lite Levels** | Adjust protection in real time—*Low*, *Medium*, or *High*—with a quick long-press action in the menu. |
| **Live In-Page Translation** | Translate text directly in the page DOM without leaving the tab, then use the instant chip to restore the original text. |
| **Smart Downloads** | Detect file types from magic bytes, handle `blob:` and `data:image` without `.bin` files, rename before saving, and show real previews for images, videos, APKs, and PDFs. |
| **Calibrated Gestures & Memory Care** | *Pull to refresh* only at the top (`scrollY == 0`), a quick clipboard chip, and automatic suspension of inactive tabs. |

## Install and update

### GitHub Releases

Download a stable build from [GitHub Releases](https://github.com/JHayDEr21/BLUMA-Browser/releases/latest) and choose the APK for your device architecture (`arm64-v8a` for most current phones). Allow installation from that source if Android prompts you.

### Obtainium

Add this repository in Obtainium to follow official releases:

```text
https://github.com/JHayDEr21/BLUMA-Browser
```

### Built-in updater

Open **Settings → About Bluma** and use the integrated updater to check for and install an available version.

## Stack and project structure

Bluma is built with Kotlin, Jetpack Compose, and Material 3 Expressive. Web content runs in Android System WebView; Haze and AGSL provide the glass surfaces. Downloads, previews, and filtering use native Android APIs—no bundled browser engine or heavyweight libraries.

```text
app/src/main/java/com/frostbrowser/app/
├── adblock/      # uBO Lite engine
├── browser/      # WebView, tabs, downloads, and in-page translation
├── i18n/         # Language packs and OTA updates
├── settings/     # Browser preferences and app icon switching
└── ui/           # Compose screens, components, and Bluma theme
locales/          # OTA language packs
assets/           # Brand assets
```

Base strings live in [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml); downloadable translations are in [`locales/`](locales/).

## License

Bluma is distributed under the [GNU General Public License v3.0](LICENSE).

---

## Español

<div align="center">

<img src="./assets/bluma-icon-512.png" width="112" alt="Icono de Bluma" />

<h2>Bluma Browser</h2>
<p><em>Navegación ligera con calidez editorial y cristal esmerilado</em></p>

</div>

Bluma es un navegador Android original, pensado para una navegación serena y enfocada, no para imitar una interfaz genérica ni acumular servicios en segundo plano. Su píldora inferior flotante reúne navegación y controles en una superficie de cristal esmerilado.<br />
El lienzo alterna entre el negro AMOLED real (`#000000`) y el pergamino cálido (`#F5F3EE`), con carbón (`#161210`), terracota (`#D97757`) y ámbar miel (`#E8A87C`).<br />
Su diseño ligero prioriza una navegación eficiente, menos actividad innecesaria y protección ajustable. Sin cuentas, SDK de analítica ni telemetría propia.

## Capturas

<div align="center">
<table>
  <tr>
    <td align="center" width="20%">
      <img src="./assets/store/01_home_terracota.png" alt="Inicio Terracota" /><br />
      <sub><b>Inicio Terracota</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/02_browsing_pill.png" alt="Píldora Esmerilada" /><br />
      <sub><b>Píldora Esmerilada</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/03_appearance_tonal.png" alt="Motor Tonal" /><br />
      <sub><b>Motor Tonal</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/04_live_translation.png" alt="Traducción en Vivo" /><br />
      <sub><b>Traducción en Vivo</b></sub>
    </td>
    <td align="center" width="20%">
      <img src="./assets/store/05_smart_downloads.png" alt="Descargas Inteligentes" /><br />
      <sub><b>Descargas Inteligentes</b></sub>
    </td>
  </tr>
</table>
</div>

## Características

| Experiencia | Qué ofrece |
|---|---|
| **Terracota Etérea y Cristal** | Píldora inferior con profundidad especular, cabeceras con desenfoque en vivo y separación real entre los modos *Oscuro* y *Negro AMOLED*. |
| **Motor Tonal Personalizado** | Tres modos de color: *Clásico*, *Fondo de pantalla* con Material You y *Personalizado* con una paleta tonal completa. |
| **Cuatro Iconos Adaptables** | Elige entre Terracota Etérea, Obsidiana AMOLED, Pergamino Editorial y Ámbar Solar desde los ajustes de Apariencia. |
| **uBO Lite de 3 Niveles** | Ajusta la protección en tiempo real: *Bajo*, *Medio* y *Alto*, con acceso rápido mediante pulsación larga desde el menú. |
| **Traducción en Vivo en la Página** | Traduce texto directamente sobre el DOM sin salir de la pestaña; usa el chip instantáneo para volver al texto original. |
| **Descargas Inteligentes** | Detecta tipos por firma de bytes, admite `blob:` y `data:image` sin crear archivos `.bin`, permite renombrar antes de guardar y muestra vistas previas reales de imágenes, videos, APKs y PDFs. |
| **Gestos Calibrados y Ahorro de RAM** | *Pull-to-refresh* solo en el tope (`scrollY == 0`), chip rápido del portapapeles y suspensión automática de pestañas inactivas. |

## Instalación y actualizaciones

### GitHub Releases

Descarga una versión estable desde [GitHub Releases](https://github.com/JHayDEr21/BLUMA-Browser/releases/latest) y elige el APK correspondiente a la arquitectura de tu dispositivo (`arm64-v8a` para la mayoría de los teléfonos actuales). Permite la instalación desde esa fuente cuando Android lo solicite.

### Obtainium

Añade este repositorio en Obtainium para seguir las publicaciones oficiales:

```text
https://github.com/JHayDEr21/BLUMA-Browser
```

### Actualizador integrado

Abre **Ajustes → Acerca de Bluma** y usa el actualizador integrado para consultar e instalar una versión disponible.

## Stack y estructura del proyecto

Bluma está construido con Kotlin, Jetpack Compose y Material 3 Expressive. El contenido web usa Android System WebView; Haze y AGSL aportan las superficies de cristal. Las descargas, miniaturas y el filtrado aprovechan APIs nativas de Android, sin motores de navegador empaquetados ni bibliotecas pesadas.

```text
app/src/main/java/com/frostbrowser/app/
├── adblock/      # Motor uBO Lite
├── browser/      # WebView, pestañas, descargas y traducción en página
├── i18n/         # Idiomas y actualización OTA
├── settings/     # Preferencias y selector de icono
└── ui/           # Pantallas Compose, componentes y tema Bluma
locales/          # Paquetes de idioma OTA
assets/           # Recursos de marca
```

Las cadenas base están en [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml); los idiomas descargables se encuentran en [`locales/`](locales/).

## Licencia

Bluma se distribuye bajo la [GNU General Public License v3.0](LICENSE).
