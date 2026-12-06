package com.frostbrowser.app.browser

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

@Immutable
data class HistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Immutable
data class BookmarkEntry(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class DownloadEntry(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val fileName: String,
    val mimeType: String,
    val downloadManagerId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val localPath: String = ""
)

enum class SuggestionKind { QUERY, BOOKMARK, HISTORY }

enum class PatioFontPreset(val id: String) {
    EDITORIAL("EDITORIAL"),
    CLEAN_SANS("CLEAN_SANS"),
    SF_MONO("SF_MONO"),
    CLASSIC_SERIF("CLASSIC_SERIF"),
    CUSTOM("CUSTOM");

    companion object {
        fun fromId(raw: String?): PatioFontPreset =
            entries.firstOrNull { it.id == raw } ?: EDITORIAL
    }
}

@Immutable
data class SearchSuggestion(
    val text: String,
    val url: String? = null,
    val kind: SuggestionKind = SuggestionKind.QUERY
)

@Stable
class BrowserDataStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("kiri_reader_prefs", Context.MODE_PRIVATE)
    private val historyFile = File(appContext.filesDir, "kiri_history.json")
    private val bookmarksFile = File(appContext.filesDir, "kiri_bookmarks.json")
    private val downloadsFile = File(appContext.filesDir, "kiri_downloads.json")

    val history = mutableStateListOf<HistoryEntry>().apply { addAll(loadHistory()) }
    val bookmarks = mutableStateListOf<BookmarkEntry>().apply { addAll(loadBookmarks()) }
    val downloads = mutableStateListOf<DownloadEntry>().apply { addAll(loadDownloads()) }

    var readerFontStyle by mutableStateOf(readEnum(KEY_READER_FONT, ReaderFontStyle.EDITORIAL))
        private set
    var readerTextSize by mutableStateOf(readEnum(KEY_READER_SIZE, ReaderTextSize.MEDIUM))
        private set
    var readerBackground by mutableStateOf(readEnum(KEY_READER_BG, ReaderBackground.CHARCOAL))
        private set
    var readerLineSpacing by mutableStateOf(readEnum(KEY_READER_LINE, ReaderLineSpacing.NORMAL))
        private set
    var lastSeenVersionCode by mutableIntStateOf(prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, 0))
        private set
    var patioSelectedFontPreset by mutableStateOf(
        PatioFontPreset.fromId(prefs.getString(KEY_PATIO_FONT_PRESET, PatioFontPreset.EDITORIAL.id))
    )
        private set
    var patioCustomFontPath by mutableStateOf(
        prefs.getString(KEY_PATIO_CUSTOM_FONT_PATH, null)
            ?.takeIf { it.isNotBlank() && File(it).exists() }
    )
        private set

    private val customFontCache = mutableMapOf<String, FontFamily>()

    fun updatePatioFontSelection(preset: PatioFontPreset, customPath: String? = patioCustomFontPath) {
        patioSelectedFontPreset = preset
        val editor = prefs.edit().putString(KEY_PATIO_FONT_PRESET, preset.id)
        if (!customPath.isNullOrBlank()) {
            patioCustomFontPath = customPath
            editor.putString(KEY_PATIO_CUSTOM_FONT_PATH, customPath)
        }
        editor.apply()
    }

    fun importPatioCustomFont(uri: Uri): String? {
        return runCatching {
            val fontsDir = File(appContext.filesDir, "custom_fonts").apply { mkdirs() }
            val displayName = resolveDisplayName(uri)
            val ext = when {
                displayName.lowercase().endsWith(".otf") -> "otf"
                else -> "ttf"
            }
            val safeBase = displayName
                .substringBeforeLast('.')
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .take(40)
                .ifBlank { "patio_font" }
            val dest = File(fontsDir, "${safeBase}_${System.currentTimeMillis()}.$ext")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            if (!dest.exists() || dest.length() < 128L) {
                dest.delete()
                return null
            }
            val validTypeface = runCatching { Typeface.createFromFile(dest) }.getOrNull()
            if (validTypeface == null) {
                dest.delete()
                return null
            }

            fontsDir.listFiles()?.forEach { old ->
                if (old.absolutePath != dest.absolutePath) {
                    runCatching { old.delete() }
                }
            }
            customFontCache.clear()
            updatePatioFontSelection(PatioFontPreset.CUSTOM, dest.absolutePath)
            dest.absolutePath
        }.getOrNull()
    }

    fun resolvePatioFontFamily(
        presetId: String,
        customPath: String?,
        editorialFont: FontFamily
    ): FontFamily {
        val preset = PatioFontPreset.fromId(presetId)
        return when (preset) {
            PatioFontPreset.EDITORIAL -> editorialFont
            PatioFontPreset.CLEAN_SANS -> FontFamily.SansSerif
            PatioFontPreset.SF_MONO -> FontFamily.Monospace
            PatioFontPreset.CLASSIC_SERIF -> FontFamily.Serif
            PatioFontPreset.CUSTOM -> {
                val targetPath = customPath?.takeIf { it.isNotBlank() && File(it).exists() }
                    ?: patioCustomFontPath?.takeIf { File(it).exists() }
                if (targetPath != null) {
                    customFontCache[targetPath] ?: runCatching {
                        FontFamily(Font(File(targetPath)))
                    }.onSuccess { loaded ->
                        customFontCache[targetPath] = loaded
                    }.getOrDefault(editorialFont)
                } else {
                    editorialFont
                }
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val value = cursor.getString(idx)
                        if (!value.isNullOrBlank()) return value
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "custom_font.ttf"
    }

    fun updateReaderFontStyle(value: ReaderFontStyle) {
        readerFontStyle = value
        prefs.edit().putString(KEY_READER_FONT, value.name).apply()
    }

    fun updateReaderTextSize(value: ReaderTextSize) {
        readerTextSize = value
        prefs.edit().putString(KEY_READER_SIZE, value.name).apply()
    }

    fun updateReaderBackground(value: ReaderBackground) {
        readerBackground = value
        prefs.edit().putString(KEY_READER_BG, value.name).apply()
    }

    fun updateReaderLineSpacing(value: ReaderLineSpacing) {
        readerLineSpacing = value
        prefs.edit().putString(KEY_READER_LINE, value.name).apply()
    }

    fun markVersionSeen(versionCode: Int) {
        if (versionCode > lastSeenVersionCode) {
            lastSeenVersionCode = versionCode
            prefs.edit().putInt(KEY_LAST_SEEN_VERSION_CODE, versionCode).apply()
        }
    }

    private inline fun <reified T : Enum<T>> readEnum(key: String, default: T): T {
        val raw = prefs.getString(key, null) ?: return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    fun recordHistory(url: String, title: String, isPrivate: Boolean) {
        if (isPrivate || url.isBlank() || url == TabManager.FROST_HOME_URL ||
            url == "about:blank" || url.startsWith("view-source:")
        ) {
            return
        }
        val latest = history.firstOrNull()
        val cleanTitle = title.ifBlank { runCatching { Uri.parse(url).host }.getOrNull() ?: url }
        if (latest != null && latest.url == url) {
            history[0] = latest.copy(title = cleanTitle, timestamp = System.currentTimeMillis())
        } else {
            history.add(0, HistoryEntry(url = url, title = cleanTitle))
            if (history.size > MAX_HISTORY) {
                history.removeRange(MAX_HISTORY, history.size)
            }
        }
        saveHistory()
    }

    fun removeHistoryEntry(id: String) {
        if (history.removeAll { it.id == id }) saveHistory()
    }

    fun clearHistory() {
        history.clear()
        runCatching { historyFile.delete() }
    }

    fun isBookmarked(url: String): Boolean =
        bookmarks.any { it.url.equals(url, ignoreCase = true) }

    fun toggleBookmark(url: String, title: String): Boolean {
        if (url.isBlank() || url == TabManager.FROST_HOME_URL) return false
        val existingIdx = bookmarks.indexOfFirst { it.url.equals(url, ignoreCase = true) }
        return if (existingIdx >= 0) {
            bookmarks.removeAt(existingIdx)
            saveBookmarks()
            false
        } else {
            val cleanTitle = title.ifBlank { runCatching { Uri.parse(url).host }.getOrNull() ?: url }
            bookmarks.add(0, BookmarkEntry(url = url, title = cleanTitle))
            saveBookmarks()
            true
        }
    }

    fun removeBookmark(id: String) {
        if (bookmarks.removeAll { it.id == id }) saveBookmarks()
    }

    fun recordDownload(
        url: String,
        fileName: String,
        mimeType: String,
        downloadManagerId: Long,
        localPath: String = ""
    ) {
        downloads.add(
            0,
            DownloadEntry(
                url = url,
                fileName = fileName,
                mimeType = mimeType,
                downloadManagerId = downloadManagerId,
                localPath = localPath
            )
        )
        if (downloads.size > MAX_DOWNLOADS) {
            downloads.removeRange(MAX_DOWNLOADS, downloads.size)
        }
        saveDownloads()
    }

    fun clearDownloads() {
        downloads.clear()
        runCatching { downloadsFile.delete() }
    }

    suspend fun querySuggestions(rawQuery: String): List<SearchSuggestion> {
        val q = rawQuery.trim()
        if (q.length < 2) return emptyList()

        val local = buildList {
            bookmarks
                .filter { it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
                .take(2)
                .forEach { add(SearchSuggestion(text = it.title, url = it.url, kind = SuggestionKind.BOOKMARK)) }
            history
                .filter { it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
                .distinctBy { it.url }
                .take(2)
                .forEach { entry ->
                    if (none { it.url == entry.url }) {
                        add(SearchSuggestion(text = entry.title, url = entry.url, kind = SuggestionKind.HISTORY))
                    }
                }
        }

        val remote: List<SearchSuggestion> = withContext(Dispatchers.IO) {
            runCatching {
                val encoded = Uri.encode(q)
                val conn = (URL("https://duckduckgo.com/ac/?q=$encoded&type=list").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 2_500
                    readTimeout = 3_500
                    requestMethod = "GET"
                }
                try {
                    if (conn.responseCode != 200) return@runCatching emptyList()
                    val body = conn.inputStream.bufferedReader().readText()
                    val root = JSONArray(body)
                    val suggestions = root.optJSONArray(1) ?: return@runCatching emptyList()
                    buildList {
                        for (i in 0 until suggestions.length().coerceAtMost(5)) {
                            val item = suggestions.optString(i).trim()
                            if (item.isNotEmpty()) {
                                add(SearchSuggestion(text = item, kind = SuggestionKind.QUERY))
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(emptyList())
        }

        return (local + remote).take(6)
    }

    private fun loadHistory(): List<HistoryEntry> = runCatching {
        if (!historyFile.exists()) return emptyList()
        val arr = JSONArray(historyFile.readText())
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    HistoryEntry(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        url = o.optString("url"),
                        title = o.optString("title"),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun saveHistory() {
        runCatching {
            val arr = JSONArray()
            history.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("url", item.url)
                    put("title", item.title)
                    put("timestamp", item.timestamp)
                })
            }
            historyFile.writeText(arr.toString())
        }
    }

    private fun loadBookmarks(): List<BookmarkEntry> = runCatching {
        if (!bookmarksFile.exists()) return emptyList()
        val arr = JSONArray(bookmarksFile.readText())
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    BookmarkEntry(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        url = o.optString("url"),
                        title = o.optString("title"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun saveBookmarks() {
        runCatching {
            val arr = JSONArray()
            bookmarks.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("url", item.url)
                    put("title", item.title)
                    put("createdAt", item.createdAt)
                })
            }
            bookmarksFile.writeText(arr.toString())
        }
    }

    private fun loadDownloads(): List<DownloadEntry> = runCatching {
        if (!downloadsFile.exists()) return emptyList()
        val arr = JSONArray(downloadsFile.readText())
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    DownloadEntry(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        url = o.optString("url"),
                        fileName = o.optString("fileName"),
                        mimeType = o.optString("mimeType"),
                        downloadManagerId = o.optLong("downloadManagerId", -1L),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        localPath = o.optString("localPath", "")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun saveDownloads() {
        runCatching {
            val arr = JSONArray()
            downloads.forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("url", item.url)
                    put("fileName", item.fileName)
                    put("mimeType", item.mimeType)
                    put("downloadManagerId", item.downloadManagerId)
                    put("timestamp", item.timestamp)
                    if (item.localPath.isNotBlank()) {
                        put("localPath", item.localPath)
                    }
                })
            }
            downloadsFile.writeText(arr.toString())
        }
    }

    companion object {
        private const val MAX_HISTORY = 500
        private const val MAX_DOWNLOADS = 200
        private const val KEY_READER_FONT = "reader_font_style"
        private const val KEY_READER_SIZE = "reader_text_size"
        private const val KEY_READER_BG = "reader_background"
        private const val KEY_READER_LINE = "reader_line_spacing"
        private const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
        private const val KEY_PATIO_FONT_PRESET = "patio_font_preset"
        private const val KEY_PATIO_CUSTOM_FONT_PATH = "patio_custom_font_path"
    }
}
