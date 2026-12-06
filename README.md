<div align="center">

<img src="./assets/bluma-icon-512.png" width="112" alt="Icono de Bluma" />

<h1>Bluma</h1>
<p><em>Navegación ligera con calidez editorial y cristal esmerilado</em></p>

<p>
  <img src="https://img.shields.io/badge/Android-10%2B-D97757?style=for-the-badge&labelColor=161210" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Kotlin-%26%20Jetpack%20Compose-D97757?style=for-the-badge&labelColor=161210" alt="Kotlin y Jetpack Compose" />
  <img src="https://img.shields.io/badge/APK-%3C%205%20MB-D97757?style=for-the-badge&labelColor=161210" alt="APK menor a 5 MB" />
  <img src="https://img.shields.io/badge/Privacidad-0%20Trackers-D97757?style=for-the-badge&labelColor=161210" alt="Cero rastreadores propios" />
  <a href="https://github.com/JHayDEr21/BLUMA-Browser/releases/latest">
    <img src="https://img.shields.io/github/v/release/JHayDEr21/BLUMA-Browser?label=Última%20Release&style=for-the-badge&labelColor=161210&color=D97757" alt="Última Release" />
  </a>
</p>

</div>

---

Bluma es un navegador Android original, no una copia de una interfaz genérica ni un paquete de servicios en segundo plano. Su píldora inferior flotante reúne navegación y controles en una superficie de cristal esmerilado.<br />
El lienzo alterna entre el negro AMOLED real (`#000000`) y el pergamino cálido (`#F5F3EE`), con carbón (`#161210`), terracota (`#D97757`) y ámbar (`#E8A87C`).<br />
Su diseño ligero prioriza una navegación eficiente, menor actividad innecesaria y protección ajustable. Sin cuentas, SDK de analítica ni telemetría propia.

## Características principales

| Experiencia | Qué ofrece |
|---|---|
| **Estética Terracota Etérea & Cristal** | Píldora inferior con profundidad especular, cabeceras con desenfoque en vivo y separación real entre los modos *Oscuro* y *Negro AMOLED*. |
| **Motor Tonal Personalizado** | Tres modos de color: *Clásico*, *Fondo de pantalla* con Material You y *Personalizado* con una paleta tonal completa. |
| **uBO Lite de 3 Niveles** | Protección ajustable en tiempo real: *Bajo*, *Medio* y *Alto*, con acceso rápido mediante pulsación larga desde el menú. |
| **Traducción en Vivo en la Página** | Traduce texto directamente sobre el DOM sin salir de la pestaña; usa el chip para volver al texto original al instante. |
| **Gestor de Descargas Inteligente** | Detecta tipos por firma de bytes, admite `blob:` y `data:image` sin terminar en `.bin`, permite renombrar antes de descargar y muestra vistas previas reales de imágenes, videos, APKs y PDFs. |
| **Gestos Calibrados & Ahorro de RAM** | *Pull-to-refresh* solo en el tope (`scrollY == 0`), chip rápido del portapapeles y suspensión automática de pestañas inactivas. |

## Instalación y actualizaciones

### GitHub Releases

Descarga la versión estable desde [GitHub Releases](https://github.com/JHayDEr21/BLUMA-Browser/releases/latest) y elige el APK que corresponda a la arquitectura de tu dispositivo (`arm64-v8a` para la mayoría de los teléfonos actuales). Activa la instalación desde esa fuente cuando Android lo solicite.

### Obtainium

En Obtainium, añade el repositorio:

```text
https://github.com/JHayDEr21/BLUMA-Browser
```

Obtainium puede seguir las publicaciones oficiales para avisarte cuando haya una nueva versión.

### Actualizador integrado

Abre **Ajustes → Acerca de Bluma** y usa el actualizador integrado para consultar e instalar la versión disponible.

## Stack y estructura del proyecto

Bluma está construido con Kotlin, Jetpack Compose y Material 3 Expressive. El contenido web usa Android System WebView; Haze y AGSL aportan las superficies de cristal. Las descargas, miniaturas y el filtrado aprovechan APIs nativas de Android, sin motores de navegador empaquetados ni bibliotecas pesadas.

```text
app/src/main/java/com/frostbrowser/app/
├── adblock/      # Motor uBO Lite
├── browser/      # WebView, pestañas, descargas y traducción en página
├── i18n/         # Idiomas y actualización OTA
├── settings/     # Preferencias del navegador
└── ui/           # Pantallas Compose, componentes y tema Bluma
locales/          # Paquetes de idioma OTA
assets/           # Recursos de marca
```

Las cadenas base están en [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml); los idiomas descargables se encuentran en [`locales/`](locales/).

## Licencia

Bluma se distribuye bajo la [GNU General Public License v3.0](LICENSE).
