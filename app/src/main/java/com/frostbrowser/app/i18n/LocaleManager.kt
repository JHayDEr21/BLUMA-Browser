package com.frostbrowser.app.i18n

import android.content.Context
import android.content.SharedPreferences
import android.util.Xml
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * OTA Language Manager for Kiri.
 *
 * - English is always the built-in offline fallback (from res/values/strings.xml).
 * - Downloaded packs are stored in filesDir/locales/<code>.xml.
 * - All Compose UI reads strings via [str] which returns the OTA override or the
 *   Android Context resource string as fallback — no extra dependencies needed.
 */
@Stable
class LocaleManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("kiri_locale", Context.MODE_PRIVATE)

    /** Current live string table (key → translated value). Empty = use res/strings fallback. */
    val strings = mutableStateMapOf<String, String>()

    /** Currently active locale code, e.g. "es", "ja", or "en" for built-in. */
    var activeLocale: String by mutableStateOf(prefs.getString(KEY_ACTIVE_LOCALE, "en") ?: "en")
        private set

    init {
        // Restore previously downloaded and selected locale on start
        if (activeLocale != "en") {
            loadLocaleFromDisk(activeLocale)
        }
    }

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns the translated string for [key], falling back to [fallback] (which should be
     * the standard Android stringResource value) when no OTA pack is active.
     */
    fun str(key: String, fallback: String): String = strings[key] ?: fallback

    /**
     * Downloads the locale XML from [rawUrl] into filesDir/locales/<code>.xml,
     * parses it, and applies it immediately.
     * Calls [onProgress] with DOWNLOADING, DONE, or ERROR.
     */
    fun downloadAndApply(
        code: String,
        rawUrl: String,
        scope: CoroutineScope,
        onProgress: (LocaleDownloadState) -> Unit
    ) {
        scope.launch {
            onProgress(LocaleDownloadState.DOWNLOADING)
            val result: Map<String, String>? = withContext(Dispatchers.IO) {
                runCatching {
                    val destDir = File(appContext.filesDir, "locales").apply { mkdirs() }
                    val destFile = File(destDir, "$code.xml")
                    val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 8_000
                        readTimeout = 15_000
                        requestMethod = "GET"
                    }
                    val ok = try {
                        if (conn.responseCode != 200) {
                            false
                        } else {
                            conn.inputStream.use { input ->
                                destFile.outputStream().use { output -> input.copyTo(output) }
                            }
                            true
                        }
                    } finally {
                        conn.disconnect()
                    }
                    if (ok == true) parseXmlFile(destFile) else null
                }.getOrNull()
            }
            if (result != null && result.isNotEmpty()) {
                strings.clear()
                strings.putAll(result)
                activeLocale = code
                prefs.edit().putString(KEY_ACTIVE_LOCALE, code).apply()
                onProgress(LocaleDownloadState.DONE)
            } else {
                onProgress(LocaleDownloadState.ERROR)
            }
        }
    }

    /** Applies the built-in English pack (clears any OTA override). */
    fun applyBuiltIn() {
        strings.clear()
        activeLocale = "en"
        prefs.edit().putString(KEY_ACTIVE_LOCALE, "en").apply()
    }

    /** Removes the cached XML for [code] and falls back to English if it was active. */
    fun deleteCachedLocale(code: String) {
        runCatching {
            File(appContext.filesDir, "locales/$code.xml").delete()
        }
        if (activeLocale == code) {
            applyBuiltIn()
        }
    }

    /** Returns true if a local cache for [code] exists on disk. */
    fun isCached(code: String): Boolean =
        File(appContext.filesDir, "locales/$code.xml").exists()

    // ─── Private helpers ──────────────────────────────────────────────────────

    private fun loadLocaleFromDisk(code: String) {
        val file = File(appContext.filesDir, "locales/$code.xml")
        if (!file.exists()) return
        val parsed = runCatching { parseXmlFile(file) }.getOrNull() ?: return
        if (parsed.isNotEmpty()) {
            strings.clear()
            strings.putAll(parsed)
        }
    }

    /**
     * Parses a standard Android <resources><string name="key">value</string></resources> file.
     * Handles &amp;, &apos;, &lt;, &gt;, &quot;, and \n escape sequences safely.
     */
    private fun parseXmlFile(file: File): Map<String, String> {
        val result = mutableMapOf<String, String>()
        runCatching {
            FileInputStream(file).use { fis ->
                val parser: XmlPullParser = Xml.newPullParser().apply {
                    setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    setInput(fis, "UTF-8")
                }
                var eventType = parser.eventType
                var currentName: String? = null
                val sb = StringBuilder()
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            if (parser.name == "string") {
                                currentName = parser.getAttributeValue(null, "name")
                                sb.clear()
                            }
                        }
                        XmlPullParser.TEXT -> {
                            if (currentName != null) sb.append(parser.text)
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name == "string" && currentName != null) {
                                val value = sb.toString()
                                    .replace("\\n", "\n")
                                    .replace("\\'", "'")
                                    .replace("\\\"", "\"")
                                result[currentName!!] = value
                                currentName = null
                            }
                        }
                    }
                    eventType = parser.next()
                }
            }
        }
        return result
    }

    companion object {
        private const val KEY_ACTIVE_LOCALE = "active_locale"
        /** Base URL pointing to the locales/ folder in the GitHub repo. */
        const val LOCALES_BASE_URL =
            "https://raw.githubusercontent.com/JHayDEr21/KIRI-Browser/main/locales/"
        const val MANIFEST_URL = "${LOCALES_BASE_URL}manifest.json"
    }
}

val LocalLocaleManager = compositionLocalOf<LocaleManager?> { null }

@Composable
fun kiriStr(key: String, @StringRes fallbackRes: Int): String {
    val fallback = stringResource(fallbackRes)
    val lm = LocalLocaleManager.current ?: return fallback
    return lm.strings[key] ?: fallback
}

enum class LocaleDownloadState { IDLE, DOWNLOADING, DONE, ERROR }

/** Represents a language entry from locales/manifest.json */
data class LocaleEntry(
    val code: String,
    val name: String,
    val nativeName: String,
    val file: String,
    val author: String,
    val builtin: Boolean = false
)
