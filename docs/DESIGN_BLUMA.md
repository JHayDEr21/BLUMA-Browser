# Diseño Bluma — Terracota Etérea & Newsreader

> Especificación visual oficial y única de **Bluma** (*Terracota Etérea*).

---

## 1. Filosofía Editorial y Calidez Táctil

**Bluma** combina el minimalismo cálido de la tipografía serif editorial con superficies AMOLED puras y vidrio esmerilado orgánico (*Frosted Glass*), manteniendo una jerarquía serena enfocada en la lectura y el alcance del pulgar.

---

## 2. Sistema Tipográfico (`themes/fonts/`)

| Familia | Pesos | Uso |
|---|---|---|
| **Newsreader** | Regular `400`, Italic `400i`, Medium `500`, SemiBold `600` | Display / Bienvenida (`32sp`), Títulos (`20sp`), Omnibox en reposo (`15sp`) y Modo Lectura (`17.5sp`) |
| **Inter** | Regular `400`, SemiBold `600` (`tnum`) | Rutas URL largas, editor activo de URL y contadores numéricos tabulares |
| **Plus Jakarta Sans** | SemiBold `600` | Botones de control, chips, etiquetas y selector de pestañas |

*Las fuentes `.ttf` se alojan en `themes/fonts/` en GitHub y se descargan bajo demanda a `filesDir/themes/bluma/` sin engordar el APK base (`< 5 MB`).*

---

## 3. Tokens de Color

### Paleta Oscura AMOLED (Prioridad)
| Token | Valor | Uso |
|---|---|---|
| `bg.base` | `#000000` | Lienzo principal AMOLED puro |
| `surface.glass` | `rgba(22, 18, 16, 0.78)` (`#161210` + `blur 22dp`) | Píldora inferior y menús flotantes |
| `surface.elevated` | `rgba(34, 27, 24, 0.90)` (`#221B18`) | Tarjetas elevadas, hojas y diálogos |
| `surface.tint` | `rgba(217, 119, 87, 0.12)` | Fondos activos y destacados suaves |
| `accent.primary` | `#D97757` *(Terracota)* | Acento principal, progreso y CTAs |
| `accent.secondary` | `#E8A87C` *(Ámbar Miel)* | Acento cálido opcional / estados secundarios |
| `text.primary` | `#F4F1EA` *(Marfil Cálido)* | Lectura principal |
| `text.secondary` | `#A69E95` *(Arena)* | Metadatos, dominios y subtítulos |
| `border.glass` | `rgba(232, 168, 124, 0.14)` (`1dp`) | Borde sutil en superficies de vidrio |

### Paleta Clara Editorial
| Token | Valor | Uso |
|---|---|---|
| `bg.base` | `#F5F3EE` *(Pergamino)* | Lienzo claro de descanso visual |
| `surface.glass` | `rgba(250, 249, 245, 0.82)` (`#FAF9F5`) | Píldora inferior y menús claros |
| `surface.elevated` | `rgba(234, 230, 221, 0.95)` (`#EAE6DD`) | Tarjetas y hojas modales |
| `accent.primary` | `#C15F3C` | Acento Terracota en modo claro |
| `accent.secondary` | `#D97757` | Acento cálido secundario |
| `text.primary` | `#1C1B19` | Tinta editorial principal |
| `text.secondary` | `#6B665E` | Texto secundario y rutas |
| `border.glass` | `rgba(28, 27, 25, 0.08)` (`1dp`) | Contorno sutil |

---

## 4. Geometría de Superficies y Barra Flotante

- **Cápsula inferior flotante:** `RoundedCornerShape(24.dp)`, `widthIn(max = 540.dp)`, centrada sobre `navigationBarsPadding()` con borde `1.dp` (`border.glass`) y desenfoque `Haze` (`22.dp` por defecto).
- **Barra de progreso integrada:** `2.dp` de altura en `accent.primary` (`#D97757`) recortada directamente en el borde inferior interno de la cápsula flotante.
- **Hojas modales (`SiteInfo`, `uBO Lite`, `Lector`):** `RoundedCornerShape(28.dp)`, acotadas a `widthIn(max = 540.dp)`.
- **Tarjetas:** `RoundedCornerShape(16.dp)`.
- **Barra de estado adaptativa:** Ajuste automático de `isAppearanceLightStatusBars` según la luminancia de la página muestreada por `TabManager.detectChameleonTopColor`.

---

## 5. Personalización Permitida (Bluma Design)

- Selección de fuente de color: **Clásico** (**Terracota `#D97757`** / **Ámbar Miel `#E8A87C`**), **Fondo de pantalla** (*Material You* dinámico) y **Personalizado** (Mapa 2D HSV + catálogo calibrado **Pantone** con ajuste a tono Pantone), además de modo Sistema, Claro, Oscuro y AMOLED.
- Control deslizante de desenfoque (`blurRadius`) y opacidad del vidrio esmerilado (`glassOpacity`).
- Visibilidad de módulos en la pantalla de Inicio (reloj/saludo, barra o accesos directos).
