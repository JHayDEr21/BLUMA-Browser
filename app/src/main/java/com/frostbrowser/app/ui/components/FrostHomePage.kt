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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.BrowserDataStore
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.browser.PatioFontPreset
import com.frostbrowser.app.i18n.LocalLocaleManager
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ClockVisualStyle
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.PlaygroundItem
import com.frostbrowser.app.settings.PlaygroundItemType
import com.frostbrowser.app.settings.QuickShortcut
import com.frostbrowser.app.settings.ShortcutsDisplayMode
import com.frostbrowser.app.settings.ShortcutsPosition
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.LocalCustomFontFamily
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun FrostHomePage(
    settings: BrowserSettingsStore,
    dataStore: BrowserDataStore,
    isPrivate: Boolean,
    isPlaygroundEditing: Boolean,
    onPlaygroundEditingChange: (Boolean) -> Unit,
    onOpenLanguagePicker: () -> Unit = {},
    onNavigate: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localeManager = LocalLocaleManager.current
    var showAddShortcutDialog by remember { mutableStateOf(false) }
    var shortcutToDelete by remember { mutableStateOf<QuickShortcut?>(null) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var showAddTextDialog by remember { mutableStateOf(false) }
    var editingTextItem by remember { mutableStateOf<PlaygroundItem?>(null) }
    var showAddClockDialog by remember { mutableStateOf(false) }
    var rootSizePx by remember { mutableStateOf(IntSize.Zero) }
    val importErrMsg = kiriStr("home_import_image_error", R.string.home_import_image_error)
    val fontImportedMsg = kiriStr("pg_font_imported", R.string.pg_font_imported)
    val fontImportErrMsg = kiriStr("pg_font_import_error", R.string.pg_font_import_error)

    val stickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val created = settings.addPlaygroundSticker(uri)
            if (created != null) {
                selectedItemId = created.id
            } else {
                Toast.makeText(context, importErrMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val importedPath = dataStore.importPatioCustomFont(uri)
            if (importedPath != null) {
                selectedItemId?.let { id ->
                    settings.playgroundItems.firstOrNull { it.id == id }?.let { current ->
                        settings.updatePlaygroundItem(
                            current.copy(
                                fontPreset = PatioFontPreset.CUSTOM.id,
                                customFontPath = importedPath,
                                useCustomFont = true
                            )
                        )
                    }
                }
                Toast.makeText(context, fontImportedMsg, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, fontImportErrMsg, Toast.LENGTH_SHORT).show()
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
    val morningText = kiriStr("greeting_morning", R.string.greeting_morning)
    val afternoonText = kiriStr("greeting_afternoon", R.string.greeting_afternoon)
    val eveningText = kiriStr("greeting_evening", R.string.greeting_evening)
    val greeting = remember(nowMillis, morningText, afternoonText, eveningText) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> morningText
            hour < 19 -> afternoonText
            else -> eveningText
        }
    }
    val headerTime = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(nowMillis)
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

    val effectivePlaygroundEditing = isPlaygroundEditing && settings.previewFeaturesEnabled
    val gradTopColor = if (isPrivate) {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.52f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
    }
    val gradMidColor = MaterialTheme.colorScheme.surface
    val gradBottomColor = MaterialTheme.colorScheme.surfaceContainerLow
    val backdropState = remember(
        wallpaperBitmap,
        settings.homeBackgroundStyle,
        settings.homeWallpaperBlurDp,
        settings.homeWallpaperDim,
        gradTopColor,
        gradMidColor,
        gradBottomColor,
        rootSizePx
    ) {
        PatioBackdropState(
            wallpaperBitmap = wallpaperBitmap,
            isGradient = settings.homeBackgroundStyle == HomeBackgroundStyle.DYNAMIC_GRADIENT,
            wallpaperBlurDp = settings.homeWallpaperBlurDp,
            wallpaperDim = settings.homeWallpaperDim,
            topColor = gradTopColor,
            midColor = gradMidColor,
            bottomColor = gradBottomColor,
            rootWidthPx = rootSizePx.width.toFloat().coerceAtLeast(1f),
            rootHeightPx = rootSizePx.height.toFloat().coerceAtLeast(1f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { rootSizePx = it }
    ) {
        // Fondo personalizado / degradado Material You / minimalista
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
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
                        text = kiriStr("home_private_badge", R.string.home_private_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!effectivePlaygroundEditing) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                            .border(
                                width = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                            .clickable(onClick = onOpenLanguagePicker)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = FrostedIcons.Globe,
                            contentDescription = kiriStr("home_language_btn", R.string.home_language_btn),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = (localeManager?.activeLocale ?: "en").uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (settings.previewFeaturesEnabled) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (effectivePlaygroundEditing) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                                }
                            )
                            .border(
                                width = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                shape = CircleShape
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
                            tint = if (effectivePlaygroundEditing) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (effectivePlaygroundEditing) {
                                kiriStr("done", R.string.done)
                            } else {
                                kiriStr("home_playground", R.string.home_playground)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (effectivePlaygroundEditing) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val verticalRatio = when (settings.shortcutsPosition) {
                ShortcutsPosition.TOP -> 0.08f
                ShortcutsPosition.CENTER -> 0.30f
                ShortcutsPosition.BOTTOM -> 0.54f
                ShortcutsPosition.CUSTOM -> settings.shortcutsVerticalBias
            }
            val topPaddingDp = (maxHeight * verticalRatio.coerceAtLeast(0f)).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = topPaddingDp.coerceAtLeast(0.dp), start = 18.dp, end = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val homeFont = LocalCustomFontFamily.current
                val blumaFonts = LocalBlumaFonts.current

                if (settings.homeShowGreeting) {
                    Text(
                        text = headerTime,
                        fontSize = 42.sp,
                        fontFamily = blumaFonts.editorial,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isPrivate) {
                            kiriStr("home_subtitle_private", R.string.home_subtitle_private)
                        } else {
                            kiriFmt("home_subtitle_normal", R.string.home_subtitle_normal, greeting)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = homeFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }

                if (settings.homeShowShortcuts && !isPlaygroundEditing) {
                    if (settings.shortcutsDisplayMode == ShortcutsDisplayMode.CAROUSEL) {
                        AccesoDirectoCarousel(
                            shortcuts = settings.shortcuts,
                            onNavigate = onNavigate,
                            onLongPress = { shortcutToDelete = it },
                            onAddClick = { showAddShortcutDialog = true }
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 84.dp),
                            contentPadding = PaddingValues(bottom = 110.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                        ) {
                            items(settings.shortcuts, key = { it.id }) { shortcut ->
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
                                    SiteFaviconBadge(
                                        url = shortcut.url,
                                        title = shortcut.title,
                                        size = 54.dp,
                                        cornerRadius = 18.dp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = shortcut.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = homeFont,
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
                                            contentDescription = kiriStr("home_add_shortcut", R.string.home_add_shortcut),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = kiriStr("home_add", R.string.home_add),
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
        }

        // Capa interactiva del Patio de Juegos (arrastre libre 0..1 sin cierres obsoletos)
        PlaygroundOverlayLayer(
            items = settings.playgroundItems,
            isEditing = effectivePlaygroundEditing,
            selectedItemId = selectedItemId,
            nowMillis = nowMillis,
            dataStore = dataStore,
            backdrop = backdropState,
            onSelectItem = { selectedItemId = it },
            onUpdateItem = { settings.updatePlaygroundItem(it) },
            onEditTextItem = { editingTextItem = it }
        )

        AnimatedVisibility(
            visible = effectivePlaygroundEditing,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            val selectedItem = settings.playgroundItems.firstOrNull { it.id == selectedItemId }
            val palette = listOf(0L, 0xFFFFFFFFL, 0xFF9CD4FFL, 0xFFFFB4ABL, 0xFFA8E6CFL, 0xFFFFE082L)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f))
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedItem != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (selectedItem.type) {
                                PlaygroundItemType.CLOCK -> kiriStr("pg_add_clock", R.string.pg_add_clock)
                                PlaygroundItemType.TEXT -> kiriStr("pg_add_text", R.string.pg_add_text)
                                PlaygroundItemType.STICKER -> kiriStr("pg_add_sticker", R.string.pg_add_sticker)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { settings.bringPlaygroundItemToFront(selectedItem.id) }) {
                                Text(kiriStr("pg_bring_front", R.string.pg_bring_front), style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(onClick = { settings.sendPlaygroundItemToBack(selectedItem.id) }) {
                                Text(kiriStr("pg_send_back", R.string.pg_send_back), style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(onClick = {
                                settings.removePlaygroundItem(selectedItem.id)
                                selectedItemId = null
                            }) {
                                Text(kiriStr("delete", R.string.delete), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Text("${kiriStr("pg_scale", R.string.pg_scale)}: ${(selectedItem.scale * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = selectedItem.scale,
                        onValueChange = { settings.updatePlaygroundItem(selectedItem.copy(scale = it)) },
                        valueRange = 0.30f..2.50f
                    )
                    Text("${kiriStr("pg_rotation", R.string.pg_rotation)}: ${selectedItem.rotation.roundToInt()}°", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = selectedItem.rotation,
                        onValueChange = { settings.updatePlaygroundItem(selectedItem.copy(rotation = it)) },
                        valueRange = -180f..180f
                    )
                    Text("${kiriStr("pg_opacity", R.string.pg_opacity)}: ${(selectedItem.alpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = selectedItem.alpha,
                        onValueChange = { settings.updatePlaygroundItem(selectedItem.copy(alpha = it)) },
                        valueRange = 0.20f..1.0f
                    )

                    when (selectedItem.type) {
                        PlaygroundItemType.CLOCK -> {
                            val currentStyle = runCatching { ClockVisualStyle.valueOf(selectedItem.text) }
                                .getOrDefault(ClockVisualStyle.MINIMAL)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ClockVisualStyle.entries.forEach { st ->
                                    FilterChip(
                                        selected = currentStyle == st,
                                        onClick = { settings.updatePlaygroundItem(selectedItem.copy(text = st.name)) },
                                        label = { Text(kiriStr(st.labelKey, st.labelRes)) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(kiriStr("pg_24h", R.string.pg_24h), style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Switch(
                                        checked = selectedItem.is24Hour,
                                        onCheckedChange = { settings.updatePlaygroundItem(selectedItem.copy(is24Hour = it)) }
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(kiriStr("pg_show_date", R.string.pg_show_date), style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Switch(
                                        checked = selectedItem.showDate,
                                        onCheckedChange = { settings.updatePlaygroundItem(selectedItem.copy(showDate = it)) }
                                    )
                                }
                            }
                            ColorPaletteRow(
                                palette = palette,
                                selected = selectedItem.colorArgb,
                                onSelect = { settings.updatePlaygroundItem(selectedItem.copy(colorArgb = it)) }
                            )
                            PatioTypographyAndBlurSection(
                                item = selectedItem,
                                dataStore = dataStore,
                                onUpdateItem = { settings.updatePlaygroundItem(it) },
                                onImportFontClick = {
                                    fontPicker.launch(
                                        arrayOf(
                                            "font/ttf",
                                            "font/otf",
                                            "application/x-font-ttf",
                                            "application/x-font-opentype",
                                            "application/octet-stream",
                                            "*/*"
                                        )
                                    )
                                }
                            )
                        }

                        PlaygroundItemType.TEXT -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(onClick = { editingTextItem = selectedItem }) {
                                    Text(kiriStr("pg_edit_text_title", R.string.pg_edit_text_title))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(kiriStr("pg_pill_bg", R.string.pg_pill_bg), style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Switch(
                                        checked = selectedItem.hasPillBackground,
                                        onCheckedChange = { settings.updatePlaygroundItem(selectedItem.copy(hasPillBackground = it)) }
                                    )
                                }
                            }
                            ColorPaletteRow(
                                palette = palette,
                                selected = selectedItem.colorArgb,
                                onSelect = { settings.updatePlaygroundItem(selectedItem.copy(colorArgb = it)) }
                            )
                            PatioTypographyAndBlurSection(
                                item = selectedItem,
                                dataStore = dataStore,
                                onUpdateItem = { settings.updatePlaygroundItem(it) },
                                onImportFontClick = {
                                    fontPicker.launch(
                                        arrayOf(
                                            "font/ttf",
                                            "font/otf",
                                            "application/x-font-ttf",
                                            "application/x-font-opentype",
                                            "application/octet-stream",
                                            "*/*"
                                        )
                                    )
                                }
                            )
                        }

                        PlaygroundItemType.STICKER -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        settings.updatePlaygroundItem(
                                            selectedItem.copy(flippedHorizontally = !selectedItem.flippedHorizontally)
                                        )
                                    }
                                ) {
                                    Text(kiriStr("pg_flip", R.string.pg_flip))
                                }
                                FilledTonalButton(
                                    onClick = { settings.resetPlaygroundItemPosition(selectedItem.id) }
                                ) {
                                    Text(kiriStr("pg_reset", R.string.pg_reset))
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = kiriStr("pg_hint_tap", R.string.pg_hint_tap),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = kiriStr("home_shortcuts_pos", R.string.home_shortcuts_pos),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShortcutsPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = settings.shortcutsPosition == pos,
                                onClick = { settings.updateShortcutsPosition(pos) },
                                label = { Text(kiriStr(pos.labelKey, pos.labelRes)) }
                            )
                        }
                    }
                    if (settings.shortcutsPosition == ShortcutsPosition.CUSTOM) {
                        Slider(
                            value = settings.shortcutsVerticalBias,
                            onValueChange = { settings.updateShortcutsVerticalBias(it) },
                            valueRange = 0.05f..0.78f
                        )
                    }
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
                        Text(kiriStr("pg_add_clock", R.string.pg_add_clock), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { showAddTextDialog = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(FrostedIcons.Font, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(kiriStr("pg_add_text", R.string.pg_add_text), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { stickerPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(FrostedIcons.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(kiriStr("pg_add_sticker", R.string.pg_add_sticker), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            selectedItemId = null
                            onPlaygroundEditingChange(false)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(kiriStr("done", R.string.done), style = MaterialTheme.typography.labelMedium)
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
            title = { Text(kiriStr("home_remove_shortcut_title", R.string.home_remove_shortcut_title)) },
            text = { Text(kiriFmt("home_remove_shortcut_msg", R.string.home_remove_shortcut_msg, target.title)) },
            confirmButton = {
                TextButton(onClick = {
                    settings.removeShortcut(target.id)
                    shortcutToDelete = null
                }) { Text(kiriStr("delete", R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { shortcutToDelete = null }) { Text(kiriStr("cancel", R.string.cancel)) }
            }
        )
    }

    if (showAddClockDialog) {
        AlertDialog(
            onDismissRequest = { showAddClockDialog = false },
            title = { Text(kiriStr("pg_choose_clock_style", R.string.pg_choose_clock_style)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockVisualStyle.entries.forEach { style ->
                        FilledTonalButton(
                            onClick = {
                                val created = settings.addPlaygroundClock(style)
                                val synced = created.copy(
                                    fontPreset = dataStore.patioSelectedFontPreset.id,
                                    customFontPath = dataStore.patioCustomFontPath
                                )
                                settings.updatePlaygroundItem(synced)
                                selectedItemId = synced.id
                                showAddClockDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(kiriStr(style.labelKey, style.labelRes))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddClockDialog = false }) { Text(kiriStr("close", R.string.close)) }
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
                    val created = settings.addPlaygroundText(text, colorArgb)
                    if (created != null) {
                        val synced = created.copy(
                            fontPreset = dataStore.patioSelectedFontPreset.id,
                            customFontPath = dataStore.patioCustomFontPath
                        )
                        settings.updatePlaygroundItem(synced)
                        selectedItemId = synced.id
                    }
                }
                showAddTextDialog = false
                editingTextItem = null
            }
        )
    }
}

/**
 * Modo "Acceso Directo": carrusel horizontal con favicons HD reales y bordes laterales difuminados.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AccesoDirectoCarousel(
    shortcuts: List<QuickShortcut>,
    onNavigate: (String) -> Unit,
    onLongPress: (QuickShortcut) -> Unit,
    onAddClick: () -> Unit
) {
    val totalPages = shortcuts.size + 1

    if (totalPages <= 4) {
        Row(
            modifier = Modifier
                .wrapContentWidth(align = Alignment.CenterHorizontally)
                .widthIn(max = 540.dp)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shortcuts.forEach { shortcut ->
                ShortcutCarouselCard(
                    shortcut = shortcut,
                    onClick = { onNavigate(shortcut.url) },
                    onLongClick = { onLongPress(shortcut) },
                    modifier = Modifier.size(width = 124.dp, height = 148.dp)
                )
            }
            AddShortcutCarouselCard(
                onClick = onAddClick,
                modifier = Modifier.size(width = 124.dp, height = 148.dp)
            )
        }
    } else {
        val pagerState = rememberPagerState(pageCount = { totalPages })
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(132.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .height(192.dp)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.08f to Color.Black,
                            0.92f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerpFloat(0.86f, 1.02f, (1f - pageOffset).coerceIn(0f, 1f))
            val alpha = lerpFloat(0.62f, 1f, (1f - pageOffset).coerceIn(0f, 1f))
            val cardModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }

            if (page < shortcuts.size) {
                val shortcut = shortcuts[page]
                ShortcutCarouselCard(
                    shortcut = shortcut,
                    onClick = { onNavigate(shortcut.url) },
                    onLongClick = { onLongPress(shortcut) },
                    modifier = cardModifier
                )
            } else {
                AddShortcutCarouselCard(
                    onClick = onAddClick,
                    modifier = cardModifier
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShortcutCarouselCard(
    shortcut: QuickShortcut,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customFont = LocalCustomFontFamily.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f))
            .border(
                width = 0.7.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(24.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SiteFaviconBadge(
            url = shortcut.url,
            title = shortcut.title,
            size = 48.dp,
            cornerRadius = 15.dp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = shortcut.title,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = customFont,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = FaviconLoader.extractHost(shortcut.url) ?: shortcut.url,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = customFont,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddShortcutCarouselCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f))
            .border(
                width = 0.7.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = kiriStr("home_add_shortcut", R.string.home_add_shortcut),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = kiriStr("home_add_shortcut", R.string.home_add_shortcut),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SiteFaviconBadge(
    url: String,
    title: String,
    size: Dp,
    cornerRadius: Dp
) {
    val context = LocalContext.current
    val initial = remember(title, url) {
        title.firstOrNull()?.uppercaseChar()?.toString()
            ?: FaviconLoader.extractHost(url)?.firstOrNull()?.uppercaseChar()?.toString()
            ?: "K"
    }
    val faviconBitmap by produceState<Bitmap?>(
        initialValue = FaviconLoader.getCachedFromMemory(url),
        key1 = url
    ) {
        value = FaviconLoader.loadFavicon(context, url)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f))
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        val bmp = faviconBitmap
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size * 0.68f)
                    .clip(RoundedCornerShape(cornerRadius * 0.7f))
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PlaygroundOverlayLayer(
    items: List<PlaygroundItem>,
    isEditing: Boolean,
    selectedItemId: String?,
    nowMillis: Long,
    dataStore: BrowserDataStore,
    backdrop: PatioBackdropState,
    onSelectItem: (String) -> Unit,
    onUpdateItem: (PlaygroundItem) -> Unit,
    onEditTextItem: (PlaygroundItem) -> Unit
) {
    val blumaFonts = LocalBlumaFonts.current
    val customThemeFont = LocalCustomFontFamily.current
    val editorialBaseFont = if (customThemeFont != FontFamily.Default) customThemeFont else blumaFonts.editorial
    val density = LocalDensity.current
    val latestOnUpdate by rememberUpdatedState(onUpdateItem)
    val latestOnSelect by rememberUpdatedState(onSelectItem)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        items.forEach { item ->
            val latestItem by rememberUpdatedState(item)
            val isSelected = isEditing && item.id == selectedItemId
            val isVectorTypographyItem =
                item.type == PlaygroundItemType.CLOCK || item.type == PlaygroundItemType.TEXT
            val stickerBitmap = remember(item.imagePath) {
                item.imagePath?.let { path ->
                    if (File(path).exists()) decodeSampledBitmap(path, maxDimension = 512) else null
                }
            }

            // Never apply container alpha or scaleX/scaleY on vector text widgets so glyphs stay native-sharp
            val baseModifier = Modifier
                .offset {
                    IntOffset(
                        x = (item.xFraction * widthPx - 64f).roundToInt(),
                        y = (item.yFraction * heightPx - 36f).roundToInt()
                    )
                }
                .then(
                    if (isVectorTypographyItem) {
                        if (item.rotation != 0f) {
                            Modifier.graphicsLayer { rotationZ = item.rotation }
                        } else {
                            Modifier
                        }
                    } else {
                        Modifier.graphicsLayer {
                            scaleX = if (item.flippedHorizontally) -item.scale else item.scale
                            scaleY = item.scale
                            rotationZ = item.rotation
                            alpha = item.alpha
                        }
                    }
                )
                .then(
                    if (isEditing) {
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 1.6.dp else 0.7.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .pointerInput(item.id, widthPx, heightPx) {
                                detectDragGestures(
                                    onDragStart = { latestOnSelect(latestItem.id) },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val current = latestItem
                                        val nextX = (current.xFraction + dragAmount.x / widthPx).coerceIn(0.04f, 0.96f)
                                        val nextY = (current.yFraction + dragAmount.y / heightPx).coerceIn(0.04f, 0.92f)
                                        latestOnUpdate(current.copy(xFraction = nextX, yFraction = nextY))
                                    }
                                )
                            }
                            .clickable {
                                latestOnSelect(latestItem.id)
                                if (latestItem.type == PlaygroundItemType.TEXT && isSelected) {
                                    onEditTextItem(latestItem)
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
                        val timeFormat = if (item.is24Hour) "HH:mm" else "hh:mm a"
                        val timeText = SimpleDateFormat(timeFormat, Locale.getDefault()).format(nowMillis)
                        val dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(nowMillis)
                        val fontFamily = dataStore.resolvePatioFontFamily(
                            presetId = item.fontPreset,
                            customPath = item.customFontPath,
                            editorialFont = editorialBaseFont
                        )
                        val textColor = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface
                        val scaledPadH = (18f * item.scale).dp
                        val scaledPadV = (10f * item.scale).dp
                        val scaledRadius = (24f * item.scale).dp

                        val clockModifier = if (clockStyle == ClockVisualStyle.FROST_CAPSULE) {
                            Modifier
                                .clip(RoundedCornerShape(scaledRadius))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f * item.alpha))
                                .border(
                                    0.6.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.60f * item.alpha),
                                    RoundedCornerShape(scaledRadius)
                                )
                                .padding(horizontal = scaledPadH, vertical = scaledPadV)
                        } else {
                            Modifier
                        }

                        FrostedPatioClockDisplay(
                            timeText = timeText,
                            dateText = dateText,
                            showDate = item.showDate,
                            isBoldStyle = clockStyle == ClockVisualStyle.BOLD,
                            scale = item.scale,
                            fontFamily = fontFamily,
                            textColor = textColor,
                            alpha = item.alpha,
                            innerBlurDp = item.innerBlurDp,
                            backdrop = backdrop,
                            dateStyle = MaterialTheme.typography.labelMedium,
                            modifier = clockModifier
                        )
                    }

                    PlaygroundItemType.TEXT -> {
                        val textColor = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface
                        val fontFamily = dataStore.resolvePatioFontFamily(
                            presetId = item.fontPreset,
                            customPath = item.customFontPath,
                            editorialFont = editorialBaseFont
                        )
                        val baseSp = MaterialTheme.typography.titleLarge.fontSize
                            .takeIf { it != androidx.compose.ui.unit.TextUnit.Unspecified }?.value ?: 22f
                        val textMod = if (item.hasPillBackground) {
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f * item.alpha))
                                .border(
                                    0.6.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f * item.alpha),
                                    CircleShape
                                )
                                .padding(
                                    horizontal = (14f * item.scale).dp,
                                    vertical = (7f * item.scale).dp
                                )
                        } else {
                            Modifier
                        }
                        FrostedPatioGlyphText(
                            text = item.text,
                            fontSize = (baseSp * item.scale).sp,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            textColor = textColor,
                            alpha = item.alpha,
                            innerBlurDp = item.innerBlurDp,
                            backdrop = backdrop,
                            baseStyle = MaterialTheme.typography.titleLarge,
                            modifier = textMod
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatioTypographyAndBlurSection(
    item: PlaygroundItem,
    dataStore: BrowserDataStore,
    onUpdateItem: (PlaygroundItem) -> Unit,
    onImportFontClick: () -> Unit
) {
    val activeCustomPath = item.customFontPath?.takeIf { File(it).exists() }
        ?: dataStore.patioCustomFontPath?.takeIf { File(it).exists() }
    val activePreset = PatioFontPreset.fromId(item.fontPreset)

    Text(
        text = "${kiriStr("pg_inner_blur", R.string.pg_inner_blur)}: ${item.innerBlurDp.roundToInt()} dp",
        style = MaterialTheme.typography.labelSmall
    )
    Slider(
        value = item.innerBlurDp,
        onValueChange = { onUpdateItem(item.copy(innerBlurDp = it)) },
        valueRange = 0f..20f
    )

    Text(
        text = kiriStr("pg_font_title", R.string.pg_font_title),
        style = MaterialTheme.typography.labelSmall
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val builtInPresets = listOf(
            PatioFontPreset.EDITORIAL to kiriStr("pg_font_editorial", R.string.pg_font_editorial),
            PatioFontPreset.CLEAN_SANS to kiriStr("pg_font_clean_sans", R.string.pg_font_clean_sans),
            PatioFontPreset.SF_MONO to kiriStr("pg_font_sf_mono", R.string.pg_font_sf_mono),
            PatioFontPreset.CLASSIC_SERIF to kiriStr("pg_font_classic_serif", R.string.pg_font_classic_serif)
        )
        builtInPresets.forEach { (preset, label) ->
            FilterChip(
                selected = activePreset == preset,
                onClick = {
                    dataStore.updatePatioFontSelection(preset)
                    onUpdateItem(item.copy(fontPreset = preset.id, useCustomFont = preset == PatioFontPreset.EDITORIAL))
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
            )
        }
        if (activeCustomPath != null) {
            val fontName = remember(activeCustomPath) {
                File(activeCustomPath).nameWithoutExtension.substringBeforeLast('_').ifBlank { "Custom" }
            }
            FilterChip(
                selected = activePreset == PatioFontPreset.CUSTOM,
                onClick = {
                    dataStore.updatePatioFontSelection(PatioFontPreset.CUSTOM, activeCustomPath)
                    onUpdateItem(
                        item.copy(
                            fontPreset = PatioFontPreset.CUSTOM.id,
                            customFontPath = activeCustomPath,
                            useCustomFont = true
                        )
                    )
                },
                label = { Text(fontName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall) }
            )
        }
        FilledTonalButton(
            onClick = onImportFontClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(kiriStr("pg_import_local_font", R.string.pg_import_local_font), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ColorPaletteRow(
    palette: List<Long>,
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        palette.forEach { argb ->
            val chipColor = if (argb == 0L) MaterialTheme.colorScheme.onSurface else Color(argb)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(chipColor)
                    .border(
                        width = if (selected == argb) 2.5.dp else 0.8.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) }
            )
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
    val palette = listOf(0L, 0xFFFFFFFFL, 0xFF9CD4FFL, 0xFFFFB4ABL, 0xFFA8E6CFL, 0xFFFFE082L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initialText.isBlank()) kiriStr("pg_new_text_title", R.string.pg_new_text_title)
                else kiriStr("pg_edit_text_title", R.string.pg_edit_text_title)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(kiriStr("pg_text_label", R.string.pg_text_label)) },
                    maxLines = 3
                )
                ColorPaletteRow(palette = palette, selected = selectedColor, onSelect = { selectedColor = it })
            }
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onSave(text, selectedColor) }) {
                Text(kiriStr("save", R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(kiriStr("cancel", R.string.cancel)) }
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
        title = { Text(kiriStr("home_add_shortcut", R.string.home_add_shortcut)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(kiriStr("home_shortcut_title", R.string.home_shortcut_title)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(kiriStr("home_shortcut_url", R.string.home_shortcut_url)) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && url.isNotBlank(),
                onClick = { onAdd(title, url) }
            ) {
                Text(kiriStr("save", R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(kiriStr("cancel", R.string.cancel))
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
