# Diseño Saferi — Apple iOS 26 Liquid Glass

> Especificación visual y estructural para `BrowserStyleMode.SAFERI_GLASS`.

---

## 1. Principios de Diseño (Apple Liquid Glass)

- **Prohibido Material You:** Cuando **Saferi** está activo se fuerza `dynamicColors = false`. Toda la interfaz utiliza tonos neutros cristalinos de Apple (acento `#0A84FF` en oscuro / `#007AFF` en claro, lienzos neutros translúcidos, contraste nítido sin tinte de wallpaper).
- **Controles Flotantes Separados (Sin píldora unificada):**
  - En la zona inferior flotan **elementos independientes** con holgura sobre `navigationBarsPadding()`:
    - Botón circular flotante de navegación / menú.
    - Cápsula central independiente con candado SSL, dominio centrado y botón recargar.
    - Botón circular flotante de pestañas / nueva pestaña.
  - Al desplazarse hacia abajo, la cápsula se minimiza dinámicamente con física `spring` en un indicador de dominio compacto flotante.
  - Gesto horizontal sobre la cápsula central para cambiar 1:1 entre pestañas abiertas.

---

## 2. Superficies, Refracción y Menús iOS

- **Modo `Liquid Glass` (Por defecto):** Fondo translúcido altamente nítido (`Haze`) + **borde especular iluminado** (`Brush.linearGradient` blanco translúcido simulando refracción de luz en esquinas concéntricas `RoundedCornerShape(26.dp)` / `CircleShape`).
- **Modo `Blur` (Alternativo):** Desenfoque esmerilado clásico más ligero y uniforme sin brillo especular.
- **Menús Contextuales iOS:** Filas con **etiqueta a la izquierda e ícono a la derecha** separadas por divisores finos dentro de tarjetas agrupadas translúcidas.
- **Hojas Modales Agrupadas (`ModalBottomSheet`):** Esquinas superiores `28.dp`, secciones agrupadas translúcidas y pie fijo siempre accesible.

---

## 3. Start Page de Saferi y Edición Limitada

La pantalla de inicio de **Saferi** incluye:
1. **Favoritos** en rejilla limpia de íconos redondeados (`RoundedCornerShape(16.dp)`).
2. **Reporte de Privacidad** conectado en tiempo real al contador de **uBO Lite** (*rastreadores y anuncios bloqueados*).
3. Botón inferior **Editar** que abre la personalización exclusiva de la portada Saferi:
   - Selector único de material visual: **`Liquid Glass`** vs **`Blur`**.
   - Interruptores simples para mostrar u ocultar **Favoritos** y **Reporte de Privacidad**.
