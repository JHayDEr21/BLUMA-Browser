# Diseño Material Classic — Chrome Android Classic

> Especificación visual y estructural para `BrowserStyleMode.MATERIAL_CLASSIC`.

---

## 1. Arquitectura Estructural

Réplica funcional y visual fiel al patrón clásico de **Google Chrome en Android** usando Material 3 y colores del sistema (*Material You*):

1. **Barra Superior Fija:**
   - Contenedor sólido de ancho completo (`surfaceContainer`) respetando `statusBarsPadding()`.
   - Botón **Inicio**, **Omnibox píldora** compacto (`CircleShape`, `surfaceContainerHighest`), botón cuadrado con esquinas redondeadas (`RoundedCornerShape(10.dp)`) mostrando el **contador numérico de pestañas** (`[N]`) y botón de menú overflow `⋮`.
   - Barra de progreso lineal estándar (`2.5.dp`) en el borde inferior de la barra superior.

2. **Menú Overflow Clásico:**
   - Contenedor vertical anclado arriba a la derecha (`statusBarsPadding()`, `RoundedCornerShape(18.dp)`).
   - **Fila superior de 5 acciones rápidas** con íconos centrados:
     1. **Adelante**
     2. **Favorito**
     3. **Descargar**
     4. **Info del sitio**
     5. **Recargar / Detener**
   - Lista vertical clásica desplazable en el centro (*Nueva pestaña*, *Nueva pestaña incógnito*, *Historial*, *Marcadores*, *Buscar en página*, *Versión ordenador*, etc.).
   - **Pie fijo inferior** siempre visible con utilidades y botón **Configuración**.

3. **Vista de Pestañas (`TabSwitcherSheet`):**
   - Cuadrícula **2×N** (`GridCells.Fixed(2)` en teléfonos / adaptable en horizontal) con tarjetas limpias, miniatura y botón de cierre.
   - Botón flotante **`+ Nueva pestaña`** (`FloatingActionButton` / píldora extendida) en la esquina inferior derecha.

4. **Portada estilo `google.com`:**
   - Logotipo/título **Bluma** centrado en la parte superior.
   - Caja de búsqueda central redondeada (`CircleShape`, `widthIn(max = 540.dp)`).
   - Accesos directos en **íconos circulares** compactos (`CircleShape`) con etiqueta breve debajo.

---

## 2. Personalización Permitida (Limitada)

En `MATERIAL_CLASSIC`, la pantalla de **Ajustes → Apariencia** restringe estrictamente las opciones a:
- Tema base (*Sistema / Claro / Oscuro / AMOLED*).
- **Colores dinámicos (Material You)** del fondo de pantalla.
- Visibilidad de accesos directos en portada y selección simple del estilo de fondo de portada.
- **Excluidos:** Controles de vidrio esmerilado (`blur`/`opacity`), fuentes editoriales y redistribución de posición de barra.
