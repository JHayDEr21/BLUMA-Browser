package com.frostbrowser.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.FrostIntensity
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.SearchEngine
import com.frostbrowser.app.settings.StartPageMode
import com.frostbrowser.app.settings.ToolbarBehavior
import kotlin.math.roundToInt

/**
 * Pantalla completa de Configuración con listas segmentadas estilo Material 3 Expressive.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: BrowserSettingsStore,
    onSettingsApplied: () -> Unit,
    onClearBrowsingData: () -> Unit,
    onBack: () -> Unit
) {
    var showClearConfirm by remember { mutableStateOf(false) }
    var showCustomUrlDialog by remember { mutableStateOf(false) }
    var showAddShortcutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configuración",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Apariencia y Cristal
            item {
                SettingsSection(title = "Apariencia y Cristal (Frosted Glass)") {
                    SegmentedChoiceCard(
                        shape = topSegmentShape(),
                        title = "Tema de la aplicación",
                        subtitle = settings.themeMode.label
                    ) {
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
                        shape = middleSegmentShape(),
                        title = "Colores dinámicos Material You",
                        subtitle = "Teñir la interfaz con los colores de tu fondo de pantalla (Android 12+)",
                        checked = settings.dynamicColors,
                        onCheckedChange = { settings.updateDynamicColors(it) }
                    )

                    SegmentedChoiceCard(
                        shape = middleSegmentShape(),
                        title = "Intensidad del Frosted Glass",
                        subtitle = "Ajusta el radio de desenfoque y opacidad de barras y menús"
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FrostIntensity.entries.forEach { level ->
                                FilterChip(
                                    selected = settings.frostIntensity == level,
                                    onClick = { settings.updateFrostIntensity(level) },
                                    label = { Text(level.label) }
                                )
                            }
                        }
                    }

                    SegmentedChoiceCard(
                        shape = bottomSegmentShape(),
                        title = "Comportamiento de la píldora inferior",
                        subtitle = settings.toolbarBehavior.label
                    ) {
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

            // 2. Pagina de Inicio y Busqueda
            item {
                SettingsSection(title = "Página de Inicio y Búsqueda") {
                    SegmentedChoiceCard(
                        shape = topSegmentShape(),
                        title = "Motor de búsqueda predeterminado",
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

                    SegmentedChoiceCard(
                        shape = middleSegmentShape(),
                        title = "Página de inicio al abrir pestaña",
                        subtitle = if (settings.startPageMode == StartPageMode.CUSTOM_URL) {
                            settings.customHomeUrl
                        } else {
                            StartPageMode.FROST_HOME.label
                        }
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StartPageMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.startPageMode == mode,
                                    onClick = {
                                        settings.updateStartPageMode(mode)
                                        if (mode == StartPageMode.CUSTOM_URL) {
                                            showCustomUrlDialog = true
                                        }
                                    },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        if (settings.startPageMode == StartPageMode.CUSTOM_URL) {
                            TextButton(onClick = { showCustomUrlDialog = true }) {
                                Text("Editar URL personalizada")
                            }
                        }
                    }

                    SegmentedSwitchCard(
                        shape = middleSegmentShape(),
                        title = "Reloj y saludo en Inicio Frost",
                        subtitle = "Mostrar hora y bienvenida minimalista",
                        checked = settings.homeShowGreeting,
                        onCheckedChange = { settings.updateHomeShowGreeting(it) }
                    )

                    SegmentedSwitchCard(
                        shape = middleSegmentShape(),
                        title = "Barra de búsqueda central",
                        subtitle = "Mostrar píldora de búsqueda en Inicio Frost",
                        checked = settings.homeShowSearchBar,
                        onCheckedChange = { settings.updateHomeShowSearchBar(it) }
                    )

                    SegmentedChoiceCard(
                        shape = middleSegmentShape(),
                        title = "Estilo de fondo del Inicio Frost",
                        subtitle = settings.homeBackgroundStyle.label
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HomeBackgroundStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = settings.homeBackgroundStyle == style,
                                    onClick = { settings.updateHomeBackgroundStyle(style) },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                    }

                    SegmentedChoiceCard(
                        shape = bottomSegmentShape(),
                        title = "Accesos rápidos / Favoritos",
                        subtitle = if (settings.homeShowShortcuts) {
                            "${settings.shortcuts.size} sitios configurados"
                        } else {
                            "Ocultos en el inicio"
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Mostrar cuadrícula en Inicio Frost",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = settings.homeShowShortcuts,
                                onCheckedChange = { settings.updateHomeShowShortcuts(it) }
                            )
                        }
                        if (settings.homeShowShortcuts) {
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                settings.shortcuts.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        IconButton(
                                            onClick = { settings.removeShortcut(item.id) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Quitar ${item.title}",
                                                modifier = Modifier.size(14.dp)
                                            )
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
                }
            }

            // 3. Privacidad y Escudos
            item {
                SettingsSection(title = "Privacidad y Escudos") {
                    SegmentedSwitchCard(
                        shape = topSegmentShape(),
                        title = "Bloqueador de anuncios y rastreadores",
                        subtitle = "Total bloqueados: ${settings.totalBlockedCount} peticiones",
                        checked = settings.adBlockerEnabled,
                        onCheckedChange = { settings.updateAdBlockerEnabled(it) }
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
                        subtitle = "Borra historial, caché y cookies al cerrar Frost",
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
                        Icon(
                            imageVector = FrostedIcons.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Borrar datos de navegación",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Elimina historial, caché, almacenamiento web y cookies ahora",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 4. Web y Accesibilidad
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
                            onValueChange = { value ->
                                settings.updateWebTextZoom(value.roundToInt())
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

                Spacer(modifier = Modifier.height(24.dp))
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
                }) {
                    Text("Borrar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showCustomUrlDialog) {
        var customUrl by remember { mutableStateOf(settings.customHomeUrl) }
        AlertDialog(
            onDismissRequest = { showCustomUrlDialog = false },
            title = { Text("URL de inicio personalizada") },
            text = {
                OutlinedTextField(
                    value = customUrl,
                    onValueChange = { customUrl = it },
                    label = { Text("URL (ej. https://duckduckgo.com)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    settings.updateCustomHomeUrl(customUrl)
                    showCustomUrlDialog = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomUrlDialog = false }) {
                    Text("Cancelar")
                }
            }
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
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
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

private fun topSegmentShape() = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomStart = 6.dp,
    bottomEnd = 6.dp
)

private fun middleSegmentShape() = RoundedCornerShape(6.dp)

private fun bottomSegmentShape() = RoundedCornerShape(
    topStart = 6.dp,
    topEnd = 6.dp,
    bottomStart = 24.dp,
    bottomEnd = 24.dp
)
