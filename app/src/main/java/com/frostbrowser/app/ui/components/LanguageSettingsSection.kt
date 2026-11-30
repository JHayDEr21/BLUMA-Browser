package com.frostbrowser.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.i18n.LocaleDownloadState
import com.frostbrowser.app.i18n.LocaleEntry
import com.frostbrowser.app.i18n.LocaleManager
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * Language Settings Section — fetches locales/manifest.json OTA and renders
 * per-language status chips (Built-in / Download / Downloading… / Applied ✓ / Delete cache).
 */
@Composable
fun LanguageSettingsSection(
    localeManager: LocaleManager,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<LocaleEntry>>(emptyList()) }
    var loadingManifest by remember { mutableStateOf(false) }
    var manifestError by remember { mutableStateOf(false) }
    // Track per-locale download state
    val downloadStates = remember { mutableStateMapOf<String, LocaleDownloadState>() }

    // Fetch manifest on first composition
    LaunchedEffect(Unit) {
        loadingManifest = true
        manifestError = false
        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(LocaleManager.MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6_000
                    readTimeout = 10_000
                    requestMethod = "GET"
                }
                try {
                    if (conn.responseCode != 200) return@runCatching emptyList()
                    val raw = conn.inputStream.bufferedReader().readText()
                    val arr = JSONArray(raw)
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            add(
                                LocaleEntry(
                                    code = obj.optString("code"),
                                    name = obj.optString("name"),
                                    nativeName = obj.optString("nativeName"),
                                    file = obj.optString("file"),
                                    author = obj.optString("author"),
                                    builtin = obj.optBoolean("builtin", false)
                                )
                            )
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrElse {
                manifestError = true
                emptyList()
            }
        }
        entries = fetched
        loadingManifest = false
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Languages",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when {
            loadingManifest -> {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading…", style = MaterialTheme.typography.bodySmall)
                }
            }
            manifestError -> {
                Text(
                    text = "Could not load language list. Check your connection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            entries.isEmpty() -> {
                Text(
                    text = "No language packs found.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            else -> {
                entries.forEach { entry ->
                    val dlState = downloadStates[entry.code] ?: LocaleDownloadState.IDLE
                    val isActive = localeManager.activeLocale == entry.code
                    val isCached = localeManager.isCached(entry.code)

                    LocaleRow(
                        entry = entry,
                        isActive = isActive,
                        isCached = isCached,
                        downloadState = dlState,
                        onDownloadAndApply = {
                            downloadStates[entry.code] = LocaleDownloadState.DOWNLOADING
                            localeManager.downloadAndApply(
                                code = entry.code,
                                rawUrl = "${LocaleManager.LOCALES_BASE_URL}${entry.file}",
                                scope = scope
                            ) { state ->
                                downloadStates[entry.code] = state
                            }
                        },
                        onApplyBuiltIn = {
                            localeManager.applyBuiltIn()
                        },
                        onDeleteCache = {
                            localeManager.deleteCachedLocale(entry.code)
                            downloadStates.remove(entry.code)
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LocaleRow(
    entry: LocaleEntry,
    isActive: Boolean,
    isCached: Boolean,
    downloadState: LocaleDownloadState,
    onDownloadAndApply: () -> Unit,
    onApplyBuiltIn: () -> Unit,
    onDeleteCache: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.nativeName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = "${entry.name} · by ${entry.author}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))

        when {
            downloadState == LocaleDownloadState.DOWNLOADING -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Downloading…", style = MaterialTheme.typography.labelSmall)
                }
            }
            isActive -> {
                // Applied chip + delete if not builtin
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("Applied ✓", fontSize = 11.sp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                    if (!entry.builtin) {
                        TextButton(
                            onClick = onDeleteCache,
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text("Delete", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            entry.builtin -> {
                // English built-in — always available
                OutlinedButton(
                    onClick = onApplyBuiltIn,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Apply", fontSize = 12.sp)
                }
            }
            isCached -> {
                // Cached on disk — apply immediately (no download)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onDownloadAndApply,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Apply", fontSize = 12.sp)
                    }
                    TextButton(
                        onClick = onDeleteCache,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("Delete", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            else -> {
                FilledTonalButton(
                    onClick = onDownloadAndApply,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Download", fontSize = 12.sp)
                }
            }
        }
    }
}
