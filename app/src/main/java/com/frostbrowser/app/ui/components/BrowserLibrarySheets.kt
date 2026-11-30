package com.frostbrowser.app.ui.components

import android.app.DownloadManager
import android.content.Intent
import android.graphics.Bitmap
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.BookmarkEntry
import com.frostbrowser.app.browser.BrowserDataStore
import com.frostbrowser.app.browser.DownloadEntry
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.browser.HistoryEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import java.text.DateFormat
import java.util.Date

@Composable
fun HistorySheet(
    visible: Boolean,
    hazeState: HazeState,
    dataStore: BrowserDataStore,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    FrostedFullOverlay(
        visible = visible,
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
    hazeState: HazeState,
    dataStore: BrowserDataStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val openErr = kiriStr("downloads_open_error", R.string.downloads_open_error)

    FrostedFullOverlay(
        visible = visible,
        hazeState = hazeState,
        title = kiriStr("downloads_title", R.string.downloads_title),
        actionLabel = if (dataStore.downloads.isNotEmpty()) kiriStr("downloads_clear", R.string.downloads_clear) else null,
        onAction = { dataStore.clearDownloads() },
        onDismiss = onDismiss
    ) {
        if (dataStore.downloads.isEmpty()) {
            EmptyStateMessage(kiriStr("downloads_empty", R.string.downloads_empty))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dataStore.downloads, key = { it.id }) { entry ->
                    DownloadRow(
                        entry = entry,
                        openLabel = kiriStr("downloads_open", R.string.downloads_open),
                        onOpen = {
                            val opened = runCatching {
                                val dm = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as DownloadManager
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
                    )
                }
            }
        }
    }
}

@Composable
fun LanguagePickerModal(
    visible: Boolean,
    hazeState: HazeState,
    localeManager: LocaleManager,
    onDismiss: () -> Unit
) {
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = surfaceHigh.copy(alpha = 0.88f)
    val style = remember(glassColor) {
        HazeStyle(backgroundColor = glassColor, tint = HazeTint(glassColor), blurRadius = 22.dp)
    }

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 40.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .hazeEffect(state = hazeState, style = style)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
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
    hazeState: HazeState,
    title: String,
    actionLabel: String?,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = surfaceHigh.copy(alpha = 0.84f)
    val style = remember(glassColor) {
        HazeStyle(backgroundColor = glassColor, tint = HazeTint(glassColor), blurRadius = 24.dp)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + slideInVertically(KiriSpring.standard()) { it / 6 },
        exit = fadeOut(KiriSpring.Tight) + slideOutVertically { it / 6 }
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeEffect(state = hazeState, style = style)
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
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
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

@Composable
private fun DownloadRow(
    entry: DownloadEntry,
    openLabel: String,
    onOpen: () -> Unit
) {
    val dateText = remember(entry.timestamp) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.timestamp))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(FrostedIcons.Download, contentDescription = null, modifier = Modifier.size(18.dp))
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
                text = dateText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
