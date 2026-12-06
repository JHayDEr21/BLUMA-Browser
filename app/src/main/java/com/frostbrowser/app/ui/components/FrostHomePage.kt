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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.i18n.LocalLocaleManager
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.ClockVisualStyle
import com.frostbrowser.app.settings.HomeBackgroundStyle
import com.frostbrowser.app.settings.PlaygroundItem
import com.frostbrowser.app.settings.PlaygroundItemType
import com.frostbrowser.app.settings.QuickShortcut
import com.frostbrowser.app.settings.SaferiEffectMode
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
    val importErrMsg = kiriStr("home_import_image_error", R.string.home_import_image_error)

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

    var showSaferiCustomizeDialog by remember { mutableStateOf(false) }

    val effectivePlaygroundEditing = isPlaygroundEditing &&
        settings.previewFeaturesEnabled &&
        settings.browserStyleMode == BrowserStyleMode.BLUMA_DESIGN

    Box(modifier = modifier.fillMaxSize()) {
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

                if (settings.previewFeaturesEnabled && settings.browserStyleMode == BrowserStyleMode.BLUMA_DESIGN) {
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

                when (settings.browserStyleMode) {
                    BrowserStyleMode.MATERIAL_CLASSIC -> {
                        // Material Classic Start Page: Google-inspired centered wordmark, rounded search bar, circular icons
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isPrivate) kiriStr("home_private_title", R.string.home_private_title) else "Bluma",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        if (settings.homeShowSearchBar) {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 540.dp)
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(
                                        width = 0.8.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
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
                                    text = kiriStr("home_search_hint", R.string.home_search_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(22.dp))
                        }
                        if (settings.homeShowShortcuts) {
                            FlowRow(
                                modifier = Modifier
                                    .widthIn(max = 540.dp)
                                    .wrapContentWidth(align = Alignment.CenterHorizontally),
                                horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                settings.shortcuts.forEach { shortcut ->
                                    Column(
                                        modifier = Modifier
                                            .width(74.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .combinedClickable(
                                                onClick = { onNavigate(shortcut.url) },
                                                onLongClick = { shortcutToDelete = shortcut }
                                            )
                                            .padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        SiteFaviconBadge(
                                            url = shortcut.url,
                                            title = shortcut.title,
                                            size = 52.dp,
                                            cornerRadius = 26.dp
                                        )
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
                                Column(
                                    modifier = Modifier
                                        .width(74.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { showAddShortcutDialog = true }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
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

                    BrowserStyleMode.SAFERI_GLASS -> {
                        // Saferi Start Page: Favorites + uBO Lite Privacy Report + Edit (Liquid Glass vs Blur)
                        Column(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 110.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = if (isPrivate) kiriStr("home_private_title", R.string.home_private_title) else kiriStr("saferi_start_title", R.string.saferi_start_title),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (settings.homeShowShortcuts) {
                                Text(
                                    text = kiriStr("saferi_favorites", R.string.saferi_favorites),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    settings.shortcuts.forEach { shortcut ->
                                        Column(
                                            modifier = Modifier
                                                .width(72.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .combinedClickable(
                                                    onClick = { onNavigate(shortcut.url) },
                                                    onLongClick = { shortcutToDelete = shortcut }
                                                )
                                                .padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SiteFaviconBadge(
                                                url = shortcut.url,
                                                title = shortcut.title,
                                                size = 54.dp,
                                                cornerRadius = 16.dp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = shortcut.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { showAddShortcutDialog = true }
                                            .padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                                                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = kiriStr("home_add_shortcut", R.string.home_add_shortcut),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = kiriStr("home_add", R.string.home_add),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (settings.saferiShowPrivacyReport) {
                                Text(
                                    text = kiriStr("saferi_privacy_report", R.string.saferi_privacy_report),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.74f))
                                        .border(
                                            width = if (settings.saferiEffectMode == SaferiEffectMode.LIQUID_GLASS) 0.9.dp else 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = FrostedIcons.Shield,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = kiriFmt("saferi_privacy_count", R.string.saferi_privacy_count, settings.totalBlockedCount),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = kiriStr("saferi_privacy_sub", R.string.saferi_privacy_sub),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                FilledTonalButton(
                                    onClick = { showSaferiCustomizeDialog = true },
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = FrostedIcons.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = kiriStr("saferi_edit_start", R.string.saferi_edit_start))
                                }
                            }
                        }
                    }

                    BrowserStyleMode.BLUMA_DESIGN -> {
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
            }
        }

        // Capa interactiva del Patio de Juegos (arrastre libre 0..1 sin cierres obsoletos)
        PlaygroundOverlayLayer(
            items = settings.playgroundItems,
            isEditing = effectivePlaygroundEditing,
            selectedItemId = selectedItemId,
            nowMillis = nowMillis,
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(".ttf", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Switch(
                                        checked = selectedItem.useCustomFont,
                                        onCheckedChange = { settings.updatePlaygroundItem(selectedItem.copy(useCustomFont = it)) }
                                    )
                                }
                            }
                            ColorPaletteRow(
                                palette = palette,
                                selected = selectedItem.colorArgb,
                                onSelect = { settings.updatePlaygroundItem(selectedItem.copy(colorArgb = it)) }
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

    if (showSaferiCustomizeDialog) {
        AlertDialog(
            onDismissRequest = { showSaferiCustomizeDialog = false },
            title = { Text(kiriStr("saferi_edit_start", R.string.saferi_edit_start)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = kiriStr("saferi_effect_title", R.string.saferi_effect_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SaferiEffectMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = settings.saferiEffectMode == mode,
                                onClick = { settings.updateSaferiEffectMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(idx, SaferiEffectMode.entries.size)
                            ) {
                                Text(kiriStr(mode.labelKey, mode.labelRes), maxLines = 1)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kiriStr("saferi_favorites", R.string.saferi_favorites))
                        Switch(
                            checked = settings.homeShowShortcuts,
                            onCheckedChange = { settings.updateHomeShowShortcuts(it) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(kiriStr("saferi_privacy_report", R.string.saferi_privacy_report))
                        Switch(
                            checked = settings.saferiShowPrivacyReport,
                            onCheckedChange = { settings.updateSaferiShowPrivacyReport(it) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showSaferiCustomizeDialog = false }) {
                    Text(kiriStr("done", R.string.done))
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
                                selectedItemId = created.id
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
                    if (created != null) selectedItemId = created.id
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
    onSelectItem: (String) -> Unit,
    onUpdateItem: (PlaygroundItem) -> Unit,
    onEditTextItem: (PlaygroundItem) -> Unit
) {
    val customFont = LocalCustomFontFamily.current
    val density = LocalDensity.current
    val latestOnUpdate by rememberUpdatedState(onUpdateItem)
    val latestOnSelect by rememberUpdatedState(onSelectItem)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        items.forEach { item ->
            val latestItem by rememberUpdatedState(item)
            val isSelected = isEditing && item.id == selectedItemId
            val stickerBitmap = remember(item.imagePath) {
                item.imagePath?.let { path ->
                    if (File(path).exists()) decodeSampledBitmap(path, maxDimension = 512) else null
                }
            }

            val baseModifier = Modifier
                .offset {
                    IntOffset(
                        x = (item.xFraction * widthPx - 64f).roundToInt(),
                        y = (item.yFraction * heightPx - 36f).roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = if (item.flippedHorizontally) -item.scale else item.scale
                    scaleY = item.scale
                    rotationZ = item.rotation
                    alpha = item.alpha
                }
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
                        val fontFamily = if (item.useCustomFont) customFont else FontFamily.Default
                        val textColor = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface

                        val clockModifier = if (clockStyle == ClockVisualStyle.FROST_CAPSULE) {
                            Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f))
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        } else {
                            Modifier
                        }

                        Column(
                            modifier = clockModifier,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = timeText,
                                fontSize = if (clockStyle == ClockVisualStyle.BOLD) 44.sp else 34.sp,
                                fontFamily = fontFamily,
                                fontWeight = if (clockStyle == ClockVisualStyle.BOLD) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = textColor
                            )
                            if (item.showDate) {
                                Text(
                                    text = dateText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = fontFamily,
                                    color = textColor.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    PlaygroundItemType.TEXT -> {
                        val textColor = if (item.colorArgb != 0L) Color(item.colorArgb) else MaterialTheme.colorScheme.onSurface
                        val fontFamily = if (item.useCustomFont) customFont else FontFamily.Default
                        val textMod = if (item.hasPillBackground) {
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        } else {
                            Modifier
                        }
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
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
