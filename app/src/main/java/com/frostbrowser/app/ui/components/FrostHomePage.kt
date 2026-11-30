package com.frostbrowser.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ClockVisualStyle
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.PlaygroundItem
import com.frostbrowser.app.settings.PlaygroundItemType
import com.frostbrowser.app.settings.QuickShortcut
import com.frostbrowser.app.settings.ShortcutsDisplayMode
import com.frostbrowser.app.ui.theme.LocalCustomFontFamily
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Página de inicio nativa personalizable (frost://home) con fondo de galería,
 * accesos en Cuadrícula o Carrusel YouTube Music, y Patio de Juegos interactivo.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrostHomePage(
    settings: BrowserSettingsStore,
    isPrivate: Boolean,
    isPlaygroundEditing: Boolean,
    onPlaygroundEditingChange: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddShortcutDialog by remember { mutableStateOf(false) }
    var shortcutToDelete by remember { mutableStateOf<QuickShortcut?>(null) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var showAddTextDialog by remember { mutableStateOf(false) }
    var editingTextItem by remember { mutableStateOf<PlaygroundItem?>(null) }
    var showAddClockDialog by remember { mutableStateOf(false) }

    val stickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val ok = settings.addPlaygroundSticker(uri)
            if (!ok) {
                Toast.makeText(context, "No se pudo importar la imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val currentTime = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(nowMillis)
    }
    val currentDate = remember(nowMillis) {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(nowMillis)
    }
    val greeting = remember(nowMillis) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Buenos días"
            hour < 19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }

    val wallpaperBitmap = remember(settings.homeWallpaperPath, settings.homeBackgroundStyle) {
        val path = settings.homeWallpaperPath
        if (settings.homeBackgroundStyle == HomeBackgroundStyle.CUSTOM_IMAGE &&
            !path.isNullOrBlank() && File(path).exists()
        ) {
            decodeSampledBitmap(path, maxDimension = 1440)
        } else {
            null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Capa de fondo (Imagen personalizada / Degradado Material You / Minimalista)
        if (wallpaperBitmap != null) {
            Image(
                bitmap = wallpaperBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (settings.homeWallpaperBlurDp > 0.5f) {
                            Modifier.blur(settings.homeWallpaperBlurDp.dp)
                        } else {
                            Modifier
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = settings.homeWallpaperDim))
            )
        } else if (settings.homeBackgroundStyle == HomeBackgroundStyle.DYNAMIC_GRADIENT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isPrivate) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.52f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                                },
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            )
        }

        // Contenido principal del inicio
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPrivate) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = FrostedIcons.Incognito,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Privado",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Botón discreto para abrir/cerrar el Patio de Juegos
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isPlaygroundEditing) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                            }
                        )
                        .clickable {
                            selectedItemId = null
                            onPlaygroundEditingChange(!isPlaygroundEditing)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = FrostedIcons.Edit,
                        contentDescription = null,
                        tint = if (isPlaygroundEditing) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlaygroundEditing) "Listo" else "Patio",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPlaygroundEditing) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (settings.homeShowGreeting) {
                Text(
                    text = currentTime,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isPrivate) "Frost Privado" else "$greeting · Frost",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(22.dp))
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (settings.homeShowSearchBar && !isPlaygroundEditing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f))
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            shape = CircleShape
                        )
                        .clickable(onClick = onSearchClick)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Buscar en ${settings.searchEngine.label} o escribir URL",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (settings.homeShowShortcuts && !isPlaygroundEditing) {
                if (settings.shortcutsDisplayMode == ShortcutsDisplayMode.CAROUSEL) {
                    ShortcutsCarousel(
                        shortcuts = settings.shortcuts,
                        onNavigate = onNavigate,
                        onLongPress = { shortcutToDelete = it },
                        onAddClick = { showAddShortcutDialog = true }
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 84.dp),
                        contentPadding = PaddingValues(bottom = 112.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(settings.shortcuts, key = { it.id }) { shortcut ->
                            val initial = remember(shortcut.title, shortcut.url) {
                                shortcut.title.firstOrNull()?.uppercaseChar()?.toString()
                                    ?: Uri.parse(shortcut.url).host?.firstOrNull()?.uppercaseChar()?.toString()
                                    ?: "F"
                            }
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .combinedClickable(
                                        onClick = { onNavigate(shortcut.url) },
                                        onLongClick = { shortcutToDelete = shortcut }
                                    )
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
                                        .border(
                                            width = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = shortcut.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        item(key = "add_shortcut") {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { showAddShortcutDialog = true }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                        .border(
                                            width = 0.5.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Agregar acceso rápido",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Agregar",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Capa del Patio de Juegos (Playground interactivo)
        PlaygroundOverlayLayer(
            items = settings.playgroundItems,
            isEditing = isPlaygroundEditing,
            selectedItemId = selectedItemId,
            currentTime = currentTime,
            currentDate = currentDate,
            onSelectItem = { selectedItemId = it },
            onUpdateItem = { settings.updatePlaygroundItem(it) },
            onEditTextItem = { editingTextItem = it }
        )

        // Barra flotante del modo edición del Patio de Juegos
        AnimatedVisibility(
            visible = isPlaygroundEditing,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            val selectedItem = settings.playgroundItems.firstOrNull { it.id == selectedItemId }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f))
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedItem != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tamaño: ${(selectedItem.scale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (selectedItem.type == PlaygroundItemType.TEXT) {
                                TextButton(onClick = { editingTextItem = selectedItem }) {
                                    Text("Editar texto")
                                }
                            }
                            TextButton(onClick = {
                                settings.removePlaygroundItem(selectedItem.id)
                                selectedItemId = null
                            }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Slider(
                        value = selectedItem.scale,
                        onValueChange = { nextScale ->
                            settings.updatePlaygroundItem(selectedItem.copy(scale = nextScale))
                        },
                        valueRange = 0.5f..2.4f
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { showAddClockDialog = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(FrostedIcons.Clock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reloj", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { showAddTextDialog = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(FrostedIcons.Font, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Texto", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { stickerPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(FrostedIcons.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sticker", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            selectedItemId = null
                            onPlaygroundEditingChange(false)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("Listo", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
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

    shortcutToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { shortcutToDelete = null },
            title = { Text("Eliminar acceso rápido") },
            text = { Text("¿Quitar \"${target.title}\" de la página de inicio?") },
            confirmButton = {
                TextButton(onClick = {
                    settings.removeShortcut(target.id)
                    shortcutToDelete = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { shortcutToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    if (showAddClockDialog) {
        AlertDialog(
            onDismissRequest = { showAddClockDialog = false },
            title = { Text("Agregar reloj al Patio") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockVisualStyle.entries.forEach { style ->
                        FilledTonalButton(
                            onClick = {
                                settings.addPlaygroundClock(style)
                                showAddClockDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(style.label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddClockDialog = false }) { Text("Cerrar") }
            }
        )
    }

    if (showAddTextDialog || editingTextItem != null) {
        PlaygroundTextDialog(
            initialText = editingTextItem?.text ?: "",
            initialColorArgb = editingTextItem?.colorArgb ?: 0L,
            onDismiss = {
                showAddTextDialog = false
                editingTextItem = null
            },
            onSave = { text, colorArgb ->
                val target = editingTextItem
                if (target != null) {
                    settings.updatePlaygroundItem(target.copy(text = text, colorArgb = colorArgb))
                } else {
                    settings.addPlaygroundText(text, colorArgb)
                }
                showAddTextDialog = false
                editingTextItem = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortcutsCarousel(
    shortcuts: List<QuickShortcut>,
    onNavigate: (String) -> Unit,
    onLongPress: (QuickShortcut) -> Unit,
    onAddClick: () -> Unit
) {
    val totalPages = shortcuts.size + 1
    val pagerState = rememberPagerState(pageCount = { totalPages })

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 88.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerpFloat(0.78f, 1.04f, (1f - pageOffset).coerceIn(0f, 1f))
            val alpha = lerpFloat(0.50f, 1f, (1f - pageOffset).coerceIn(0f, 1f))

            if (page < shortcuts.size) {
                val shortcut = shortcuts[page]
                val initial = remember(shortcut.title, shortcut.url) {
                    shortcut.title.firstOrNull()?.uppercaseChar()?.toString()
                        ?: Uri.parse(shortcut.url).host?.firstOrNull()?.uppercaseChar()?.toString()
                        ?: "F"
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f))
                        .border(
                            width = 0.7.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .combinedClickable(
                            onClick = { onNavigate(shortcut.url) },
                            onLongClick = { onLongPress(shortcut) }
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = shortcut.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = runCatching { Uri.parse(shortcut.url).host ?: shortcut.url }.getOrDefault(shortcut.url),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f))
                        .border(
                            width = 0.7.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .clickable(onClick = onAddClick)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Agregar acceso",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Agregar sitio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaygroundOverlayLayer(
    items: List<PlaygroundItem>,
    isEditing: Boolean,
    selectedItemId: String?,
    currentTime: String,
    currentDate: String,
    onSelectItem: (String) -> Unit,
    onUpdateItem: (PlaygroundItem) -> Unit,
    onEditTextItem: (PlaygroundItem) -> Unit
) {
    val customFont = LocalCustomFontFamily.current
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        items.forEach { item ->
            val isSelected = isEditing && item.id == selectedItemId
            val stickerBitmap = remember(item.imagePath) {
                item.imagePath?.let { path ->
                    if (File(path).exists()) decodeSampledBitmap(path, maxDimension = 512) else null
                }
            }

            val baseModifier = Modifier
                .offset {
                    IntOffset(
                        x = (item.xFraction * widthPx - 60f).roundToInt(),
                        y = (item.yFraction * heightPx - 36f).roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = item.scale
                    scaleY = item.scale
                }
                .then(
                    if (isEditing) {
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.7.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .pointerInput(item.id, widthPx, heightPx) {
                                detectDragGestures(
                                    onDragStart = { onSelectItem(item.id) },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextX = (item.xFraction + dragAmount.x / widthPx).coerceIn(0.06f, 0.92f)
                                        val nextY = (item.yFraction + dragAmount.y / heightPx).coerceIn(0.08f, 0.85f)
                                        onUpdateItem(item.copy(xFraction = nextX, yFraction = nextY))
                                    }
                                )
                            }
                            .clickable {
                                onSelectItem(item.id)
                                if (item.type == PlaygroundItemType.TEXT && isSelected) {
                                    onEditTextItem(item)
                                }
                            }
                            .padding(8.dp)
                    } else {
                        Modifier
                    }
                )

            Box(modifier = baseModifier) {
                when (item.type) {
                    PlaygroundItemType.CLOCK -> {
                        val clockStyle = runCatching { ClockVisualStyle.valueOf(item.text) }
                            .getOrDefault(ClockVisualStyle.MINIMAL)
                        val fontFamily = when (clockStyle) {
                            ClockVisualStyle.CUSTOM_FONT -> customFont
                            else -> FontFamily.Default
                        }
                        val sizeSp = when (clockStyle) {
                            ClockVisualStyle.LARGE -> 48.sp
                            ClockVisualStyle.CUSTOM_FONT -> 42.sp
                            ClockVisualStyle.MINIMAL -> 32.sp
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentTime,
                                fontSize = sizeSp,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentDate,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = fontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    PlaygroundItemType.TEXT -> {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    PlaygroundItemType.STICKER -> {
                        if (stickerBitmap != null) {
                            Image(
                                bitmap = stickerBitmap.asImageBitmap(),
                                contentDescription = "Sticker",
                                modifier = Modifier.size(96.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaygroundTextDialog(
    initialText: String,
    initialColorArgb: Long,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    var selectedColor by remember { mutableStateOf(initialColorArgb) }
    val palette = listOf(
        0L,
        0xFFFFFFFFL,
        0xFF9CD4FFL,
        0xFFFFB4ABL,
        0xFFA8E6CFL,
        0xFFFFE082L
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialText.isBlank()) "Nuevo texto libre" else "Editar texto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Frase o nota") },
                    maxLines = 3
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palette.forEach { argb ->
                        val chipColor = if (argb == 0L) MaterialTheme.colorScheme.onSurface else Color(argb)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(chipColor)
                                .border(
                                    width = if (selectedColor == argb) 2.5.dp else 0.8.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = argb }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onSave(text, selectedColor) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun AddShortcutDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo acceso rápido") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL (ej. github.com)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && url.isNotBlank(),
                onClick = { onAdd(title, url) }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private fun decodeSampledBitmap(path: String, maxDimension: Int): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        val maxSide = max(bounds.outWidth, bounds.outHeight)
        while (maxSide / sample > maxDimension) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(path, opts)
    }.getOrNull()
}
