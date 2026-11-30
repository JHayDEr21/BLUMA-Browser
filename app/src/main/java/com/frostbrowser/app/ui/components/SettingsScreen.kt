package com.frostbrowser.app.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.LocalLocaleManager
import com.frostbrowser.app.i18n.kiriStr
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.SearchEngine
import com.frostbrowser.app.settings.ShortcutsDisplayMode
import com.frostbrowser.app.settings.ShortcutsPosition
import com.frostbrowser.app.settings.StartPageMode
import com.frostbrowser.app.settings.ToolbarBehavior
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.roundToInt

enum class SettingsRoute(val title: String, val breadcrumb: String) {
    HUB("Configuración", "Kiri · Navega sin peso"),
    APPEARANCE("Apariencia, Cristal y Tipografía", "Ajustes > Apariencia y Cristal"),
    NAVIGATION("Barra de Navegación y Gestos", "Ajustes > Barra de Navegación"),
    HOME("Página de Inicio (Patio de Juegos)", "Ajustes > Página de Inicio"),
    SEARCH("Búsqueda y Motor Web", "Ajustes > Búsqueda"),
    PRIVACY("Privacidad, Escudos y Backup", "Ajustes > Privacidad"),
    WEB("Web y Accesibilidad", "Ajustes > Web y Accesibilidad"),
    ABOUT("Acerca de Kiri", "Ajustes > Acerca de Kiri")
}

private data class SettingsSearchEntry(
    val title: String,
    val keywords: String,
    val route: SettingsRoute
)

/**
 * Pantalla jerárquica de Configuración de Kiri con backup JSON y sección Acerca de Kiri.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit,
    onClearBrowsingData: () -> Unit,
    onOpenPlaygroundEdit: () -> Unit,
    onOpenUrlInBrowser: (String) -> Unit,
    onOpenOnboarding: () -> Unit = {},
    onBack: () -> Unit
) {
    var currentRoute by remember { mutableStateOf(SettingsRoute.HUB) }
    var searchQuery by remember { mutableStateOf("") }
    val settingsHazeState = rememberHazeState()

    BackHandler(enabled = currentRoute != SettingsRoute.HUB) {
        currentRoute = SettingsRoute.HUB
    }

    val density = LocalDensity.current
    val statusBarHeightDp = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val topBarContentOffset = statusBarHeightDp + 72.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        AnimatedContent(
            targetState = currentRoute,
            transitionSpec = {
                val forward = targetState != SettingsRoute.HUB
                (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                    slideInHorizontally(
                        initialOffsetX = { if (forward) it / 4 else -it / 4 },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )) togetherWith
                    (fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) +
                        slideOutHorizontally(targetOffsetX = { if (forward) -it / 5 else it / 5 }))
            },
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = settingsHazeState),
            label = "settingsNavigation"
        ) { route ->
            when (route) {
                SettingsRoute.HUB -> SettingsHubContent(
                    topContentOffset = topBarContentOffset,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onNavigate = { target ->
                        searchQuery = ""
                        currentRoute = target
                    }
                )
                SettingsRoute.APPEARANCE -> AppearanceSettingsPage(topBarContentOffset, settings)
                SettingsRoute.NAVIGATION -> NavigationSettingsPage(topBarContentOffset, settings, onSettingsApplied)
                SettingsRoute.HOME -> HomePlaygroundSettingsPage(topBarContentOffset, settings, onOpenPlaygroundEdit)
                SettingsRoute.SEARCH -> SearchSettingsPage(topBarContentOffset, settings)
                SettingsRoute.PRIVACY -> PrivacySettingsPage(topBarContentOffset, settings, onSettingsApplied, onClearBrowsingData)
                SettingsRoute.WEB -> WebAccessibilitySettingsPage(topBarContentOffset, settings, onSettingsApplied)
                SettingsRoute.ABOUT -> AboutKiriPage(topBarContentOffset, onOpenUrlInBrowser, onOpenOnboarding)
            }
        }

        val surfaceColor = MaterialTheme.colorScheme.surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .hazeEffect(state = settingsHazeState) {
                    backgroundColor = Color.Transparent
                    blurRadius = settings.blurRadiusDp.coerceAtLeast(12f).dp
                    progressive = HazeProgressive.verticalGradient(
                        startIntensity = 1f,
                        endIntensity = 0f
                    )
                }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            surfaceColor.copy(alpha = 0.88f),
                            surfaceColor.copy(alpha = 0.56f),
                            Color.Transparent
                        )
                    )
                )
                .statusBarsPadding()
        ) {
            TopAppBar(
                title = {
                    if (currentRoute == SettingsRoute.HUB) {
                        Column {
                            Text(kiriStr("settings_title", R.string.settings_title), fontWeight = FontWeight.Bold)
                            Text(
                                "Kiri v1.1.0 · ${kiriStr("about_slogan", R.string.about_slogan)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Column {
                            Text(
                                currentRoute.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                currentRoute.breadcrumb,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentRoute == SettingsRoute.HUB) onBack() else currentRoute = SettingsRoute.HUB
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun SettingsHubContent(
    topContentOffset: Dp,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigate: (SettingsRoute) -> Unit
) {
    val searchIndex = remember {
        listOf(
            SettingsSearchEntry("Tema y colores dinámicos Material You", "tema claro oscuro sistema material you", SettingsRoute.APPEARANCE),
            SettingsSearchEntry("Desenfoque y opacidad Frosted Glass", "blur cristal radio opacidad haze", SettingsRoute.APPEARANCE),
            SettingsSearchEntry("Fuente personalizada (.ttf / .otf)", "fuente tipografia ttf otf letra", SettingsRoute.APPEARANCE),
            SettingsSearchEntry("Idiomas / Languages (OTA)", "idioma language español english russian japanese portuguese ota", SettingsRoute.APPEARANCE),
            SettingsSearchEntry("Estilo de barra (Clásica o Píldora)", "barra pildora clasica chrome blur", SettingsRoute.NAVIGATION),
            SettingsSearchEntry("Posición superior o inferior y blur camaleónico", "superior inferior camaleon status bar", SettingsRoute.NAVIGATION),
            SettingsSearchEntry("Deslizar para recargar y gestos táctiles", "pull to refresh gestos deslizar pestañas borde", SettingsRoute.NAVIGATION),
            SettingsSearchEntry("Fondo de pantalla, Patio de Juegos y posición de accesos", "fondo galeria playground reloj stickers posicion", SettingsRoute.HOME),
            SettingsSearchEntry("Modo Acceso Directo (carrusel con bordes difuminados y favicons HD)", "acceso directo favicons carrusel cuadricula", SettingsRoute.HOME),
            SettingsSearchEntry("Motor de búsqueda predeterminado", "duckduckgo google brave startpage ecosia", SettingsRoute.SEARCH),
            SettingsSearchEntry("Escudo AdBlock, Sin Imágenes y Solo HTTPS", "anuncios rastreadores sin imagenes ahorro datos https cookies", SettingsRoute.PRIVACY),
            SettingsSearchEntry("Exportar e importar ajustes (.json) y borrar datos", "backup exportar importar json borrar cache cookies", SettingsRoute.PRIVACY),
            SettingsSearchEntry("Modo oscuro en páginas web", "oscuro web webkit darkening", SettingsRoute.WEB),
            SettingsSearchEntry("Tamaño de texto web, JavaScript y pop-ups", "zoom texto fuente javascript ventanas emergentes", SettingsRoute.WEB),
            SettingsSearchEntry("Acerca de Kiri, Jhayder y GitHub", "acerca creditos jhayder github licencia version", SettingsRoute.ABOUT)
        )
    }

    val filteredResults = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else searchIndex.filter { it.title.lowercase().contains(q) || it.keywords.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topContentOffset + 6.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (searchQuery.isEmpty()) {
                            Text("Buscar ajustes...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inner()
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Limpiar", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (searchQuery.isNotBlank()) {
            if (filteredResults.isEmpty()) {
                item {
                    Text(
                        text = "No se encontraron ajustes para \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                items(filteredResults) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                            .clickable { onNavigate(entry.route) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(entry.route.breadcrumb, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Icon(FrostedIcons.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            item {
                SettingsSection(title = "Recomendados") {
                    CategoryNavRow(
                        shape = topSegmentShape(),
                        icon = FrostedIcons.NavBar,
                        title = "Barra Dual y Gestos",
                        subtitle = SettingsRoute.NAVIGATION.breadcrumb,
                        onClick = { onNavigate(SettingsRoute.NAVIGATION) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Wallpaper,
                        title = "Patio de Juegos y Acceso Directo",
                        subtitle = SettingsRoute.HOME.breadcrumb,
                        onClick = { onNavigate(SettingsRoute.HOME) }
                    )
                    CategoryNavRow(
                        shape = bottomSegmentShape(),
                        icon = FrostedIcons.Font,
                        title = "Cristal en vivo y Fuentes .ttf",
                        subtitle = SettingsRoute.APPEARANCE.breadcrumb,
                        onClick = { onNavigate(SettingsRoute.APPEARANCE) }
                    )
                }
            }

            item {
                SettingsSection(title = "Categorías") {
                    CategoryNavRow(
                        shape = topSegmentShape(),
                        icon = FrostedIcons.Palette,
                        title = "Apariencia, Cristal y Tipografía",
                        subtitle = "Tema, Material You, desenfoque, opacidad y fuente .ttf",
                        onClick = { onNavigate(SettingsRoute.APPEARANCE) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.NavBar,
                        title = "Barra de Navegación y Gestos",
                        subtitle = "Clásica con blur o Píldora, Superior/Inferior y gestos",
                        onClick = { onNavigate(SettingsRoute.NAVIGATION) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Home,
                        title = "Página de Inicio (Patio de Juegos)",
                        subtitle = "Fondo de galería, Acceso Directo HD, posición, reloj y stickers",
                        onClick = { onNavigate(SettingsRoute.HOME) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = Icons.Filled.Search,
                        title = "Búsqueda y Motor Web",
                        subtitle = "DuckDuckGo, Google, Brave Search, Startpage y Ecosia",
                        onClick = { onNavigate(SettingsRoute.SEARCH) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Shield,
                        title = "Privacidad, Escudos y Backup",
                        subtitle = "AdBlock, Sin Imágenes, Solo HTTPS y respaldo .json",
                        onClick = { onNavigate(SettingsRoute.PRIVACY) }
                    )
                    CategoryNavRow(
                        shape = middleSegmentShape(),
                        icon = FrostedIcons.Accessibility,
                        title = "Web y Accesibilidad",
                        subtitle = "Modo oscuro web, zoom de texto (75–150%), JS y pop-ups",
                        onClick = { onNavigate(SettingsRoute.WEB) }
                    )
                    CategoryNavRow(
                        shape = bottomSegmentShape(),
                        icon = FrostedIcons.Info,
                        title = "Acerca de Kiri",
                        subtitle = "Créditos, Jhayder (@JHayDEr21), GitHub y licencias",
                        onClick = { onNavigate(SettingsRoute.ABOUT) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore
) {
    val context = LocalContext.current
    val previewHaze = rememberHazeState()
    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importFontFromUri(uri)
            Toast.makeText(
                context,
                if (ok) "Fuente personalizada aplicada" else "No se pudo cargar la fuente",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val previewGlassColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = settings.glassOpacity)
            val previewStyle = remember(previewGlassColor, settings.blurRadiusDp) {
                HazeStyle(
                    backgroundColor = previewGlassColor,
                    tint = HazeTint(previewGlassColor),
                    blurRadius = settings.blurRadiusDp.dp
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(previewHaze)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                        .padding(14.dp)
                ) {
                    Text(
                        "Vista previa del contenido web detrás del cristal",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                        .height(50.dp)
                        .clip(CircleShape)
                        .hazeEffect(previewHaze, previewStyle)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Píldora Kiri Frosted", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("${settings.blurRadiusDp.roundToInt()}dp · ${(settings.glassOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            SettingsSection(title = "Tema y Colores") {
                SegmentedChoiceCard(topSegmentShape(), "Tema de la aplicación", settings.themeMode.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { settings.updateThemeMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                }
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = "Colores dinámicos Material You",
                    subtitle = "Adapta la paleta al fondo de pantalla (Android 12+)",
                    checked = settings.dynamicColors,
                    onCheckedChange = { settings.updateDynamicColors(it) }
                )
            }
        }

        item {
            SettingsSection(title = "Control Granular del Cristal") {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = "Radio de desenfoque",
                    subtitle = "${settings.blurRadiusDp.roundToInt()} dp"
                ) {
                    Slider(
                        value = settings.blurRadiusDp,
                        onValueChange = { settings.updateBlurRadiusDp(it) },
                        valueRange = 0f..40f
                    )
                }
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = "Opacidad del cristal",
                    subtitle = "${(settings.glassOpacity * 100).roundToInt()}%"
                ) {
                    Slider(
                        value = settings.glassOpacity,
                        onValueChange = { settings.updateGlassOpacity(it) },
                        valueRange = 0.10f..0.95f
                    )
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = "Intensidad del difuminado superior",
                    subtitle = "${(settings.topFadeIntensity * 100).roundToInt()}%"
                ) {
                    Slider(
                        value = settings.topFadeIntensity,
                        onValueChange = { settings.updateTopFadeIntensity(it) },
                        valueRange = 0.10f..1.0f
                    )
                }
            }
        }

        item {
            SettingsSection(title = "Tipografía personalizada (.ttf / .otf)") {
                SegmentedChoiceCard(
                    shape = RoundedCornerShape(24.dp),
                    title = "Fuente activa",
                    subtitle = settings.customFontName ?: "Predeterminada del sistema"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) }) {
                            Text("Importar .ttf / .otf")
                        }
                        if (settings.customFontPath != null) {
                            FilledTonalButton(onClick = {
                                settings.resetCustomFont()
                                Toast.makeText(context, "Fuente predeterminada restaurada", Toast.LENGTH_SHORT).show()
                            }) {
                                Text("Restaurar")
                            }
                        }
                    }
                }
            }
        }

        item {
            val localeManager = LocalLocaleManager.current
            if (localeManager != null) {
                val langHaze = rememberHazeState()
                SettingsSection(title = kiriStr("settings_languages", R.string.settings_languages)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                            .padding(vertical = 8.dp)
                    ) {
                        LanguageSettingsSection(
                            localeManager = localeManager,
                            hazeState = langHaze
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NavigationSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = "Sistema Dual de Barra") {
                SegmentedChoiceCard(topSegmentShape(), "Estilo de barra", settings.navBarStyle.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavBarStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.navBarStyle == style,
                                onClick = { settings.updateNavBarStyle(style) },
                                label = { Text(style.label) }
                            )
                        }
                    }
                }
                SegmentedChoiceCard(middleSegmentShape(), "Posición en pantalla", settings.navBarPosition.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NavBarPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = settings.navBarPosition == pos,
                                onClick = { settings.updateNavBarPosition(pos) },
                                label = { Text(pos.label) }
                            )
                        }
                    }
                }
                SegmentedChoiceCard(bottomSegmentShape(), "Comportamiento al hacer scroll", settings.toolbarBehavior.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToolbarBehavior.entries.forEach { behavior ->
                            FilterChip(
                                selected = settings.toolbarBehavior == behavior,
                                onClick = { settings.updateToolbarBehavior(behavior) },
                                label = { Text(behavior.label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(title = "Barra Superior Camaleónica y Gestos") {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = "Margen inicial inteligente + Blur Camaleónico",
                    subtitle = "Evita tapar encabezados arriba del todo y tiñe la barra de estado con el color de la web",
                    checked = settings.chameleonTopBarEnabled,
                    onCheckedChange = { settings.updateChameleonTopBarEnabled(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Deslizar hacia abajo para recargar",
                    subtitle = "Pull-to-Refresh activo únicamente en el tope superior (scrollY == 0)",
                    checked = settings.pullToRefreshEnabled,
                    onCheckedChange = {
                        settings.updatePullToRefreshEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = "Deslizar en la barra para cambiar pestaña",
                    subtitle = "Desliza horizontalmente (36.dp) sobre la barra o píldora con respuesta háptica",
                    checked = settings.swipeBarToSwitchTabs,
                    onCheckedChange = { settings.updateSwipeBarToSwitchTabs(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomePlaygroundSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onOpenPlaygroundEdit: () -> Unit
) {
    val context = LocalContext.current
    var showCustomUrlDialog by remember { mutableStateOf(false) }
    var showAddShortcutDialog by remember { mutableStateOf(false) }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importHomeWallpaper(uri)
            Toast.makeText(
                context,
                if (ok) "Fondo guardado localmente" else "No se pudo importar la imagen",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = "Página de Inicio") {
                SegmentedChoiceCard(
                    shape = topSegmentShape(),
                    title = "Al abrir una pestaña nueva",
                    subtitle = if (settings.startPageMode == StartPageMode.CUSTOM_URL) settings.customHomeUrl else StartPageMode.FROST_HOME.label
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StartPageMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.startPageMode == mode,
                                onClick = {
                                    settings.updateStartPageMode(mode)
                                    if (mode == StartPageMode.CUSTOM_URL) showCustomUrlDialog = true
                                },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    if (settings.startPageMode == StartPageMode.CUSTOM_URL) {
                        TextButton(onClick = { showCustomUrlDialog = true }) { Text("Editar URL personalizada") }
                    }
                }
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Reloj y saludo minimalista",
                    subtitle = "Mostrar hora y saludo en Inicio Kiri",
                    checked = settings.homeShowGreeting,
                    onCheckedChange = { settings.updateHomeShowGreeting(it) }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = "Barra de búsqueda central",
                    subtitle = "Mostrar píldora de búsqueda en Inicio Kiri",
                    checked = settings.homeShowSearchBar,
                    onCheckedChange = { settings.updateHomeShowSearchBar(it) }
                )
            }
        }

        item {
            SettingsSection(title = "Fondo Personalizado") {
                SegmentedChoiceCard(topSegmentShape(), "Estilo de fondo", settings.homeBackgroundStyle.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeBackgroundStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.homeBackgroundStyle == style,
                                onClick = {
                                    settings.updateHomeBackgroundStyle(style)
                                    if (style == HomeBackgroundStyle.CUSTOM_IMAGE && settings.homeWallpaperPath == null) {
                                        wallpaperPicker.launch(arrayOf("image/*"))
                                    }
                                },
                                label = { Text(style.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { wallpaperPicker.launch(arrayOf("image/*")) }) {
                            Text("Elegir imagen")
                        }
                        if (settings.homeWallpaperPath != null) {
                            FilledTonalButton(onClick = { settings.clearHomeWallpaper() }) {
                                Text("Quitar fondo")
                            }
                        }
                    }
                }
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = "Oscurecimiento del fondo",
                    subtitle = "${(settings.homeWallpaperDim * 100).roundToInt()}%"
                ) {
                    Slider(
                        value = settings.homeWallpaperDim,
                        onValueChange = { settings.updateHomeWallpaperDim(it) },
                        valueRange = 0f..0.85f
                    )
                }
                SegmentedChoiceCard(
                    shape = bottomSegmentShape(),
                    title = "Desenfoque del fondo",
                    subtitle = "${settings.homeWallpaperBlurDp.roundToInt()} dp"
                ) {
                    Slider(
                        value = settings.homeWallpaperBlurDp,
                        onValueChange = { settings.updateHomeWallpaperBlurDp(it) },
                        valueRange = 0f..32f
                    )
                }
            }
        }

        item {
            SettingsSection(title = "Accesos Directos y Patio de Juegos") {
                SegmentedChoiceCard(topSegmentShape(), "Modo de visualización", settings.shortcutsDisplayMode.label) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShortcutsDisplayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.shortcutsDisplayMode == mode,
                                onClick = { settings.updateShortcutsDisplayMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                }
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = "Posición de los Accesos Directos",
                    subtitle = "Evita colisiones con el reloj o los stickers del Patio (${settings.shortcutsPosition.label})"
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShortcutsPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = settings.shortcutsPosition == pos,
                                onClick = { settings.updateShortcutsPosition(pos) },
                                label = { Text(pos.label) }
                            )
                        }
                    }
                    if (settings.shortcutsPosition == ShortcutsPosition.CUSTOM) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Altura vertical: ${(settings.shortcutsVerticalBias * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = settings.shortcutsVerticalBias,
                            onValueChange = { settings.updateShortcutsVerticalBias(it) },
                            valueRange = 0.05f..0.78f
                        )
                    }
                }
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = "Sitios guardados",
                    subtitle = if (settings.homeShowShortcuts) "${settings.shortcuts.size} accesos activos" else "Ocultos"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mostrar accesos en Inicio", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = settings.homeShowShortcuts, onCheckedChange = { settings.updateHomeShowShortcuts(it) })
                    }
                    if (settings.homeShowShortcuts) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            settings.shortcuts.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { settings.removeShortcut(item.id) }, modifier = Modifier.size(22.dp)) {
                                        Icon(Icons.Filled.Close, contentDescription = "Quitar", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            TextButton(onClick = { showAddShortcutDialog = true }) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Agregar sitio")
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bottomSegmentShape())
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                        .clickable(onClick = onOpenPlaygroundEdit)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(FrostedIcons.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Editar Patio de Juegos en Inicio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Arrastra libremente relojes, textos o stickers PNG (${settings.playgroundItems.size} elementos)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    if (showCustomUrlDialog) {
        var customUrl by remember { mutableStateOf(settings.customHomeUrl) }
        AlertDialog(
            onDismissRequest = { showCustomUrlDialog = false },
            title = { Text("URL de inicio personalizada") },
            text = { OutlinedTextField(value = customUrl, onValueChange = { customUrl = it }, label = { Text("URL") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    settings.updateCustomHomeUrl(customUrl)
                    showCustomUrlDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showCustomUrlDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showAddShortcutDialog) {
        AddShortcutDialog(
            onDismiss = { showAddShortcutDialog = false },
            onAdd = { title, url ->
                settings.addShortcut(title, url)
                showAddShortcutDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchSettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = "Motor de Búsqueda") {
                SegmentedChoiceCard(
                    shape = RoundedCornerShape(24.dp),
                    title = "Motor predeterminado",
                    subtitle = settings.searchEngine.label
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchEngine.entries.forEach { engine ->
                            FilterChip(
                                selected = settings.searchEngine == engine,
                                onClick = { settings.updateSearchEngine(engine) },
                                label = { Text(engine.label) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacySettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit,
    onClearBrowsingData: () -> Unit
) {
    val context = LocalContext.current
    var showClearConfirm by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = settings.exportBackupToUri(uri)
            Toast.makeText(
                context,
                if (ok) "Ajustes exportados correctamente" else "Error al exportar respaldo",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.importBackupFromUri(uri)
            if (ok) onSettingsApplied()
            Toast.makeText(
                context,
                if (ok) "Respaldo importado y aplicado" else "Archivo JSON inválido",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = "Escudos, Privacidad y Ahorro") {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = "Bloqueador de anuncios y rastreadores",
                    subtitle = "Total bloqueados: ${settings.totalBlockedCount} peticiones",
                    checked = settings.adBlockerEnabled,
                    onCheckedChange = { settings.updateAdBlockerEnabled(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Modo Sin Imágenes",
                    subtitle = "Ahorra datos bloqueando carga de imágenes en sitios web",
                    checked = settings.blockImagesMode,
                    onCheckedChange = {
                        settings.updateBlockImagesMode(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Modo Solo HTTPS",
                    subtitle = "Actualizar enlaces http:// a https:// automáticamente",
                    checked = settings.httpsOnlyMode,
                    onCheckedChange = { settings.updateHttpsOnlyMode(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Bloquear cookies de terceros",
                    subtitle = "Evita seguimiento entre sitios web",
                    checked = settings.blockThirdPartyCookies,
                    onCheckedChange = {
                        settings.updateBlockThirdPartyCookies(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Enviar cabecera Do Not Track",
                    subtitle = "Solicita a los sitios no rastrear tu navegación",
                    checked = settings.sendDoNotTrack,
                    onCheckedChange = { settings.updateSendDoNotTrack(it) }
                )
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Limpiar datos al salir",
                    subtitle = "Borra historial, caché y cookies al cerrar Kiri",
                    checked = settings.clearDataOnExit,
                    onCheckedChange = { settings.updateClearDataOnExit(it) }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bottomSegmentShape())
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                        .clickable { showClearConfirm = true }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(FrostedIcons.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Borrar datos de navegación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                        Text("Elimina historial, caché, almacenamiento web y cookies ahora", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            SettingsSection(title = "Backup de Configuración (.json)") {
                SegmentedChoiceCard(
                    shape = RoundedCornerShape(24.dp),
                    title = "Respaldar o restaurar ajustes",
                    subtitle = "Guarda e importa cristal, barra, Patio de Juegos y accesos en formato JSON"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { exportBackupLauncher.launch("kiri-backup.json") }) {
                            Text("Exportar .json")
                        }
                        FilledTonalButton(onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }) {
                            Text("Importar .json")
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Borrar datos de navegación") },
            text = { Text("Se eliminarán las cookies, caché, formularios e historial de las pestañas abiertas.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    onClearBrowsingData()
                }) { Text("Borrar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun WebAccessibilitySettingsPage(
    topContentOffset: Dp,
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SettingsSection(title = "Web y Accesibilidad") {
                SegmentedSwitchCard(
                    shape = topSegmentShape(),
                    title = "Modo oscuro en páginas web",
                    subtitle = "Oscurecimiento algorítmico oficial vía AndroidX WebKit",
                    checked = settings.webDarkeningEnabled,
                    onCheckedChange = {
                        settings.updateWebDarkeningEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedChoiceCard(
                    shape = middleSegmentShape(),
                    title = "Tamaño del texto web",
                    subtitle = "${settings.webTextZoom}%"
                ) {
                    Slider(
                        value = settings.webTextZoom.toFloat(),
                        onValueChange = {
                            settings.updateWebTextZoom(it.roundToInt())
                            onSettingsApplied()
                        },
                        valueRange = 75f..150f,
                        steps = 14
                    )
                }
                SegmentedSwitchCard(
                    shape = middleSegmentShape(),
                    title = "Permitir JavaScript",
                    subtitle = "Necesario para la mayoría de sitios web modernos",
                    checked = settings.javaScriptEnabled,
                    onCheckedChange = {
                        settings.updateJavaScriptEnabled(it)
                        onSettingsApplied()
                    }
                )
                SegmentedSwitchCard(
                    shape = bottomSegmentShape(),
                    title = "Bloquear ventanas emergentes",
                    subtitle = "Impide que las páginas abran pop-ups automáticamente",
                    checked = settings.blockPopups,
                    onCheckedChange = {
                        settings.updateBlockPopups(it)
                        onSettingsApplied()
                    }
                )
            }
        }
    }
}

@Composable
private fun AboutKiriPage(
    topContentOffset: Dp,
    onOpenUrlInBrowser: (String) -> Unit,
    onOpenOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val avatarBitmap by produceState<Bitmap?>(initialValue = null) {
        value = FaviconLoader.loadGithubAvatar(context, "JHayDEr21")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topContentOffset + 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null && !bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Avatar JHayDEr21",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "J",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Kiri v1.1.0",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = kiriStr("about_slogan", R.string.about_slogan),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = kiriStr("about_creator", R.string.about_creator),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21") }) {
                        Text(kiriStr("about_github_profile", R.string.about_github_profile))
                    }
                    FilledTonalButton(onClick = { onOpenUrlInBrowser("https://github.com/JHayDEr21/KIRI-Browser") }) {
                        Text(kiriStr("about_github_repo", R.string.about_github_repo))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onOpenOnboarding) {
                    Text(kiriStr("about_view_onboarding", R.string.about_view_onboarding))
                }
            }
        }

        item {
            SettingsSection(title = "Tecnologías Open-Source") {
                CreditRow(topSegmentShape(), "Jetpack Compose + Material 3 Expressive", "Google AndroidX")
                CreditRow(middleSegmentShape(), "Haze (Frosted Glass & Progressive Blur)", "Chris Banes (dev.chrisbanes.haze)")
                CreditRow(middleSegmentShape(), "AndroidX WebKit", "Oscurecimiento algorítmico WebView")
                CreditRow(bottomSegmentShape(), "Android System WebView", "Motor web nativo del sistema")
            }
        }
    }
}

@Composable
private fun CreditRow(
    shape: Shape,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}

@Composable
private fun CategoryNavRow(
    shape: Shape,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(FrostedIcons.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SegmentedSwitchCard(
    shape: Shape,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SegmentedChoiceCard(
    shape: Shape,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

private fun topSegmentShape() = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
private fun middleSegmentShape() = RoundedCornerShape(6.dp)
private fun bottomSegmentShape() = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
