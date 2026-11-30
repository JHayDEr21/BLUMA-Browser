package com.frostbrowser.app.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.LocaleDownloadState
import com.frostbrowser.app.i18n.LocaleEntry
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.i18n.kiriStr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

suspend fun fetchLocaleManifest(): List<LocaleEntry> = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(LocaleManager.MANIFEST_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6_000
            readTimeout = 10_000
            instanceFollowRedirects = true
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
    }.getOrElse { emptyList() }
}

@Composable
fun LanguageSettingsSection(
    localeManager: LocaleManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<LocaleEntry>>(emptyList()) }
    var loadingManifest by remember { mutableStateOf(false) }
    var manifestError by remember { mutableStateOf(false) }
    val downloadStates = remember { mutableStateMapOf<String, LocaleDownloadState>() }

    val applySuccessMsg = kiriStr("lang_apply_success", R.string.lang_apply_success)
    val importErrMsg = kiriStr("lang_import_error", R.string.lang_import_error)
    val downloadErrMsg = kiriStr("lang_error_download", R.string.lang_error_download)

    val xmlPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            localeManager.importFromUri(uri) { ok, _ ->
                Toast.makeText(
                    context,
                    if (ok) applySuccessMsg else importErrMsg,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        loadingManifest = true
        manifestError = false
        val fetched = fetchLocaleManifest()
        if (fetched.isEmpty()) {
            manifestError = true
            entries = listOf(
                LocaleEntry(
                    code = "en",
                    name = "English",
                    nativeName = "English",
                    file = "en.xml",
                    author = "Kiri Team",
                    builtin = true
                )
            )
        } else {
            entries = fetched
        }
        loadingManifest = false
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = kiriStr("lang_title", R.string.lang_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = kiriStr("lang_subtitle", R.string.lang_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = { xmlPicker.launch(arrayOf("text/xml", "application/xml", "*/*")) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = kiriStr("lang_import_xml", R.string.lang_import_xml),
                    fontSize = 12.sp
                )
            }
        }

        if (localeManager.isCached(LocaleManager.CUSTOM_LOCALE_CODE)) {
            val isCustomActive = localeManager.activeLocale == LocaleManager.CUSTOM_LOCALE_CODE
            LocaleRow(
                title = localeManager.customLocaleName ?: kiriStr("lang_custom_imported", R.string.lang_custom_imported),
                subtitle = kiriStr("lang_custom_imported", R.string.lang_custom_imported),
                builtin = false,
                isActive = isCustomActive,
                isCached = true,
                downloadState = LocaleDownloadState.IDLE,
                onDownloadAndApply = {
                    if (localeManager.applyCached(LocaleManager.CUSTOM_LOCALE_CODE)) {
                        Toast.makeText(context, applySuccessMsg, Toast.LENGTH_SHORT).show()
                    }
                },
                onApplyBuiltIn = {},
                onDeleteCache = { localeManager.deleteCachedLocale(LocaleManager.CUSTOM_LOCALE_CODE) }
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        }

        if (loadingManifest) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text(kiriStr("loading", R.string.loading), style = MaterialTheme.typography.bodySmall)
            }
        } else {
            if (manifestError) {
                Text(
                    text = downloadErrMsg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            entries.forEach { entry ->
                val dlState = downloadStates[entry.code] ?: LocaleDownloadState.IDLE
                val isActive = localeManager.activeLocale == entry.code
                val isCached = localeManager.isCached(entry.code)

                LocaleRow(
                    title = entry.nativeName,
                    subtitle = if (entry.builtin) {
                        "${entry.name} · ${kiriStr("lang_builtin", R.string.lang_builtin)}"
                    } else {
                        "${entry.name} · ${entry.author}"
                    },
                    builtin = entry.builtin,
                    isActive = isActive,
                    isCached = isCached,
                    downloadState = dlState,
                    onDownloadAndApply = {
                        if (isCached) {
                            if (localeManager.applyCached(entry.code)) {
                                Toast.makeText(context, applySuccessMsg, Toast.LENGTH_SHORT).show()
                                return@LocaleRow
                            }
                        }
                        downloadStates[entry.code] = LocaleDownloadState.DOWNLOADING
                        localeManager.downloadAndApply(
                            code = entry.code,
                            rawUrl = "${LocaleManager.LOCALES_BASE_URL}${entry.file}",
                            scope = scope
                        ) { state ->
                            downloadStates[entry.code] = state
                            if (state == LocaleDownloadState.ERROR) {
                                Toast.makeText(context, downloadErrMsg, Toast.LENGTH_SHORT).show()
                            } else if (state == LocaleDownloadState.DONE) {
                                Toast.makeText(context, applySuccessMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onApplyBuiltIn = {
                        localeManager.applyBuiltIn()
                        Toast.makeText(context, applySuccessMsg, Toast.LENGTH_SHORT).show()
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
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun LocaleRow(
    title: String,
    subtitle: String,
    builtin: Boolean,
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
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = subtitle,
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
                    Text(kiriStr("lang_downloading", R.string.lang_downloading), style = MaterialTheme.typography.labelSmall)
                }
            }
            isActive -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(kiriStr("lang_applied", R.string.lang_applied), fontSize = 11.sp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                    if (!builtin) {
                        TextButton(
                            onClick = onDeleteCache,
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = kiriStr("delete", R.string.delete),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            builtin -> {
                OutlinedButton(
                    onClick = onApplyBuiltIn,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(kiriStr("lang_apply", R.string.lang_apply), fontSize = 12.sp)
                }
            }
            isCached -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = onDownloadAndApply,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(kiriStr("lang_apply", R.string.lang_apply), fontSize = 12.sp)
                    }
                    TextButton(
                        onClick = onDeleteCache,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(
                            text = kiriStr("delete", R.string.delete),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            else -> {
                FilledTonalButton(
                    onClick = onDownloadAndApply,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(kiriStr("lang_download", R.string.lang_download), fontSize = 12.sp)
                }
            }
        }
    }
}
