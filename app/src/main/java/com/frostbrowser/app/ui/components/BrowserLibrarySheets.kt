package com.frostbrowser.app.ui.components

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.format.DateUtils
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.BookmarkEntry
import com.frostbrowser.app.browser.BrowserDataStore
import com.frostbrowser.app.browser.DownloadEntry
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.browser.HistoryEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.DownloadsViewMode
import com.frostbrowser.app.settings.SaferiEffectMode
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.adaptiveLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
fun HistorySheet(
    visible: Boolean,
    styleMode: BrowserStyleMode = BrowserStyleMode.BLUMA_DESIGN,
    saferiEffectMode: SaferiEffectMode = SaferiEffectMode.LIQUID_GLASS,
    hazeState: HazeState,
    dataStore: BrowserDataStore,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    FrostedFullOverlay(
        visible = visible,
        styleMode = styleMode,
        saferiEffectMode = saferiEffectMode,
        hazeState = hazeState,
        title = kiriStr("history_title", R.string.history_title),
        actionLabel = if (dataStore.history.isNotEmpty()) kiriStr("history_clear_all", R.string.history_clear_all) else null,
        onAction = { dataStore.clearHistory() },
        onDismiss = onDismiss
    ) {
        var query by remember { mutableStateOf("") }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text(kiriStr("history_search_hint", R.string.history_search_hint)) },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        val filtered = remember(dataStore.history.toList(), query) {
            if (query.isBlank()) dataStore.history.toList()
            else dataStore.history.filter {
                it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateMessage(kiriStr("history_empty", R.string.history_empty))
        } else {
            val todayLabel = kiriStr("history_today", R.string.history_today)
            val yesterdayLabel = kiriStr("history_yesterday", R.string.history_yesterday)
            val olderLabel = kiriStr("history_older", R.string.history_older)
            val grouped = remember(filtered, todayLabel, yesterdayLabel, olderLabel) {
                filtered.groupBy { entry ->
                    when {
                        DateUtils.isToday(entry.timestamp) -> todayLabel
                        DateUtils.isToday(entry.timestamp + DateUtils.DAY_IN_MILLIS) -> yesterdayLabel
                        else -> olderLabel
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (sectionTitle, itemsList) ->
                    item(key = "hdr_$sectionTitle") {
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
                        )
                    }
                    items(itemsList, key = { it.id }) { entry ->
                        HistoryRow(
                            entry = entry,
                            onClick = {
                                onDismiss()
                                onOpenUrl(entry.url)
                            },
                            onRemove = { dataStore.removeHistoryEntry(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksSheet(
    visible: Boolean,
    styleMode: BrowserStyleMode = BrowserStyleMode.BLUMA_DESIGN,
    saferiEffectMode: SaferiEffectMode = SaferiEffectMode.LIQUID_GLASS,
    hazeState: HazeState,
    dataStore: BrowserDataStore,
    currentUrl: String?,
    currentTitle: String?,
    canAddCurrent: Boolean,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    FrostedFullOverlay(
        visible = visible,
        styleMode = styleMode,
        saferiEffectMode = saferiEffectMode,
        hazeState = hazeState,
        title = kiriStr("bookmarks_title", R.string.bookmarks_title),
        actionLabel = if (canAddCurrent && currentUrl != null && !dataStore.isBookmarked(currentUrl)) {
            kiriStr("bookmarks_add_current", R.string.bookmarks_add_current)
        } else null,
        onAction = {
            if (currentUrl != null) {
                dataStore.toggleBookmark(currentUrl, currentTitle ?: currentUrl)
            }
        },
        onDismiss = onDismiss
    ) {
        var query by remember { mutableStateOf("") }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text(kiriStr("bookmarks_search_hint", R.string.bookmarks_search_hint)) },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        val filtered = remember(dataStore.bookmarks.toList(), query) {
            if (query.isBlank()) dataStore.bookmarks.toList()
            else dataStore.bookmarks.filter {
                it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateMessage(kiriStr("bookmarks_empty", R.string.bookmarks_empty))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    BookmarkRow(
                        entry = entry,
                        onClick = {
                            onDismiss()
                            onOpenUrl(entry.url)
                        },
                        onRemove = { dataStore.removeBookmark(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadsSheet(
    visible: Boolean,
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    dataStore: BrowserDataStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val openErr = kiriStr("downloads_open_error", R.string.downloads_open_error)
    val openLabel = kiriStr("downloads_open", R.string.downloads_open)
    val isClassic = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val effectiveViewMode = if (isClassic) DownloadsViewMode.LIST else settings.downloadsViewMode

    val openEntry: (DownloadEntry) -> Unit = { entry ->
        val opened = runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val fileUri = if (entry.downloadManagerId > 0L) {
                dm.getUriForDownloadedFile(entry.downloadManagerId)
            } else null
            if (fileUri != null) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(fileUri, entry.mimeType.ifBlank { "*/*" })
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(viewIntent)
                true
            } else {
                context.startActivity(
                    Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            }
        }.getOrDefault(false)
        if (!opened) {
            Toast.makeText(context, openErr, Toast.LENGTH_SHORT).show()
        }
    }

    FrostedFullOverlay(
        visible = visible,
        styleMode = styleMode,
        saferiEffectMode = saferiEffectMode,
        hazeState = hazeState,
        title = kiriStr("downloads_title", R.string.downloads_title),
        actionLabel = if (dataStore.downloads.isNotEmpty()) kiriStr("downloads_clear", R.string.downloads_clear) else null,
        onAction = { dataStore.clearDownloads() },
        extraHeaderActions = {
            if (!isClassic && dataStore.downloads.isNotEmpty()) {
                IconButton(
                    onClick = {
                        val next = if (settings.downloadsViewMode == DownloadsViewMode.GRID) {
                            DownloadsViewMode.LIST
                        } else {
                            DownloadsViewMode.GRID
                        }
                        settings.updateDownloadsViewMode(next)
                    }
                ) {
                    Icon(
                        imageVector = if (effectiveViewMode == DownloadsViewMode.GRID) {
                            FrostedIcons.ListView
                        } else {
                            FrostedIcons.Grid
                        },
                        contentDescription = kiriStr("downloads_toggle_view", R.string.downloads_toggle_view)
                    )
                }
            }
        },
        onDismiss = onDismiss
    ) {
        if (dataStore.downloads.isEmpty()) {
            EmptyStateMessage(kiriStr("downloads_empty", R.string.downloads_empty))
        } else if (effectiveViewMode == DownloadsViewMode.GRID) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItems(dataStore.downloads, key = { it.id }) { entry ->
                    DownloadGridCard(
                        entry = entry,
                        styleMode = styleMode,
                        onOpen = { openEntry(entry) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dataStore.downloads, key = { it.id }) { entry ->
                    DownloadRow(
                        entry = entry,
                        styleMode = styleMode,
                        openLabel = openLabel,
                        onOpen = { openEntry(entry) }
                    )
                }
            }
        }
    }
}

@Composable
fun LanguagePickerModal(
    visible: Boolean,
    styleMode: BrowserStyleMode = BrowserStyleMode.BLUMA_DESIGN,
    saferiEffectMode: SaferiEffectMode = SaferiEffectMode.LIQUID_GLASS,
    hazeState: HazeState,
    localeManager: LocaleManager,
    onDismiss: () -> Unit
) {
    val isClassic = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = if (isClassic) surfaceHigh else surfaceHigh.copy(alpha = 0.88f)
    val style = remember(glassColor, isClassic) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = if (isClassic) 0.dp else 22.dp
        )
    }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + slideInVertically(KiriSpring.standard()) { it / 6 },
        exit = fadeOut(KiriSpring.Tight) + slideOutVertically { it / 6 }
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.30f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                val modalShape = RoundedCornerShape(28.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 40.dp)
                        .adaptiveLiquidGlass(
                            styleMode = styleMode,
                            saferiEffectMode = saferiEffectMode,
                            shape = modalShape,
                            hazeState = hazeState,
                            glassStyle = style,
                            solidFallbackColor = surfaceHigh,
                            isDarkSurface = isDark
                        )
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), modalShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(32.dp))
                        Text(
                            text = kiriStr("lang_title", R.string.lang_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = kiriStr("close", R.string.close))
                        }
                    }
                    LanguageSettingsSection(localeManager = localeManager)
                }
            }
        }
    }
}

@Composable
private fun FrostedFullOverlay(
    visible: Boolean,
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    title: String,
    actionLabel: String?,
    onAction: () -> Unit,
    extraHeaderActions: @Composable RowScope.() -> Unit = {},
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val isClassic = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = if (isClassic) {
        MaterialTheme.colorScheme.surface
    } else {
        surfaceHigh.copy(
            alpha = if (styleMode == BrowserStyleMode.SAFERI_GLASS && saferiEffectMode == SaferiEffectMode.LIQUID_GLASS) 0.78f else 0.84f
        )
    }
    val style = remember(glassColor, isClassic) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = if (isClassic) 0.dp else 24.dp
        )
    }
    val blumaFonts = LocalBlumaFonts.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + slideInVertically(KiriSpring.standard()) { it / 6 },
        exit = fadeOut(KiriSpring.Tight) + slideOutVertically { it / 6 }
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            val bgModifier = if (isClassic) {
                Modifier.background(MaterialTheme.colorScheme.surface)
            } else {
                Modifier.hazeEffect(state = hazeState, style = style)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(bgModifier)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = if (styleMode == BrowserStyleMode.BLUMA_DESIGN) blumaFonts.editorial else MaterialTheme.typography.headlineSmall.fontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        extraHeaderActions()
                        if (actionLabel != null) {
                            TextButton(onClick = onAction) {
                                Text(actionLabel)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = kiriStr("close", R.string.close))
                        }
                    }
                }
                content()
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val timeText = remember(entry.timestamp) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(entry.timestamp))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FaviconAvatar(url = entry.url, fallbackChar = entry.title.firstOrNull()?.uppercaseChar() ?: 'W')
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$timeText · ${entry.url}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun BookmarkRow(
    entry: BookmarkEntry,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FaviconAvatar(url = entry.url, fallbackChar = entry.title.firstOrNull()?.uppercaseChar() ?: 'B')
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.url,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(FrostedIcons.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

private data class DownloadFileKind(
    val icon: ImageVector,
    val badge: String,
    val labelKey: String,
    val labelRes: Int,
    val isImage: Boolean
)

private fun classifyDownloadType(fileName: String, mimeType: String): DownloadFileKind {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    val mime = mimeType.lowercase()
    return when {
        mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "webp", "gif", "bmp", "heic", "svg") ->
            DownloadFileKind(FrostedIcons.Wallpaper, ext.uppercase().ifBlank { "IMG" }, "dl_type_image", R.string.dl_type_image, true)
        mime.startsWith("video/") || ext in setOf("mp4", "mkv", "webm", "mov", "avi") ->
            DownloadFileKind(FrostedIcons.VideoFile, ext.uppercase().ifBlank { "VID" }, "dl_type_video", R.string.dl_type_video, false)
        mime.startsWith("audio/") || ext in setOf("mp3", "wav", "flac", "ogg", "m4a", "aac") ->
            DownloadFileKind(FrostedIcons.AudioFile, ext.uppercase().ifBlank { "AUD" }, "dl_type_audio", R.string.dl_type_audio, false)
        ext == "apk" || mime.contains("android.package-archive") ->
            DownloadFileKind(FrostedIcons.Download, "APK", "dl_type_apk", R.string.dl_type_apk, false)
        ext in setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz") || mime.contains("zip") || mime.contains("compressed") ->
            DownloadFileKind(FrostedIcons.ArchiveFile, ext.uppercase().ifBlank { "ZIP" }, "dl_type_archive", R.string.dl_type_archive, false)
        mime == "application/pdf" || mime.startsWith("text/") || ext in setOf("pdf", "doc", "docx", "txt", "csv", "xls", "xlsx", "ppt", "pptx", "epub", "md") ->
            DownloadFileKind(FrostedIcons.FileDoc, ext.uppercase().ifBlank { "DOC" }, "dl_type_document", R.string.dl_type_document, false)
        else ->
            DownloadFileKind(FrostedIcons.FileDoc, ext.uppercase().take(4).ifBlank { "FILE" }, "dl_type_file", R.string.dl_type_file, false)
    }
}

@Composable
private fun rememberDownloadThumbnail(entry: DownloadEntry, isImage: Boolean): Bitmap? {
    val context = LocalContext.current
    val bmp by produceState<Bitmap?>(initialValue = null, key1 = entry.id, key2 = isImage) {
        if (!isImage || entry.downloadManagerId <= 0L) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val fileUri = dm.getUriForDownloadedFile(entry.downloadManagerId) ?: return@runCatching null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(fileUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                if (maxDim <= 0) return@runCatching null
                var sample = 1
                while (maxDim / sample > 360) sample *= 2
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                context.contentResolver.openInputStream(fileUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
        }
    }
    return bmp
}

@Composable
private fun DownloadGridCard(
    entry: DownloadEntry,
    styleMode: BrowserStyleMode,
    onOpen: () -> Unit
) {
    val dateText = remember(entry.timestamp) {
        DateFormat.getDateInstance(DateFormat.SHORT).format(Date(entry.timestamp))
    }
    val fileKind = remember(entry.fileName, entry.mimeType) {
        classifyDownloadType(entry.fileName, entry.mimeType)
    }
    val thumb = rememberDownloadThumbnail(entry, fileKind.isImage)
    val blumaFonts = LocalBlumaFonts.current
    val isBluma = styleMode == BrowserStyleMode.BLUMA_DESIGN
    val cardShape = RoundedCornerShape(if (styleMode == BrowserStyleMode.SAFERI_GLASS) 24.dp else 20.dp)
    val cardBg = if (styleMode == BrowserStyleMode.SAFERI_GLASS) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .border(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), cardShape)
            .clickable(onClick = onOpen)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            if (thumb != null && !thumb.isRecycled) {
                Image(
                    bitmap = thumb.asImageBitmap(),
                    contentDescription = entry.fileName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = fileKind.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = fileKind.badge,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.86f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = entry.fileName,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (isBluma) blumaFonts.ui else MaterialTheme.typography.bodyMedium.fontFamily,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${kiriStr(fileKind.labelKey, fileKind.labelRes)} · $dateText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DownloadRow(
    entry: DownloadEntry,
    styleMode: BrowserStyleMode,
    openLabel: String,
    onOpen: () -> Unit
) {
    val dateText = remember(entry.timestamp) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.timestamp))
    }
    val fileKind = remember(entry.fileName, entry.mimeType) {
        classifyDownloadType(entry.fileName, entry.mimeType)
    }
    val thumb = rememberDownloadThumbnail(entry, fileKind.isImage)
    val isClassic = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val cardShape = RoundedCornerShape(if (isClassic) 16.dp else 18.dp)
    val cardBg = if (isClassic) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.58f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .clickable(onClick = onOpen)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (thumb != null && !thumb.isRecycled) {
                Image(
                    bitmap = thumb.asImageBitmap(),
                    contentDescription = entry.fileName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = fileKind.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.fileName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${kiriStr(fileKind.labelKey, fileKind.labelRes)} · $dateText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        FilledTonalButton(onClick = onOpen, shape = CircleShape, contentPadding = PaddingValues(horizontal = 12.dp)) {
            Text(openLabel)
        }
    }
}

@Composable
private fun FaviconAvatar(url: String, fallbackChar: Char) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = url) {
        value = FaviconLoader.loadFavicon(context, url)
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
            )
        } else {
            Text(
                text = fallbackChar.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun EmptyStateMessage(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
