package com.frostbrowser.app.i18n

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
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
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

enum class LocaleDownloadState { IDLE, DOWNLOADING, DONE, ERROR }

data class LocaleEntry(
    val code: String,
    val name: String,
    val nativeName: String,
    val file: String,
    val author: String,
    val builtin: Boolean = false
)

@Stable
class LocaleManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("kiri_locale", Context.MODE_PRIVATE)

    val strings = mutableStateMapOf<String, String>()

    var activeLocale: String by mutableStateOf(prefs.getString(KEY_ACTIVE_LOCALE, "en") ?: "en")
        private set

    var customLocaleName: String? by mutableStateOf(prefs.getString(KEY_CUSTOM_LOCALE_NAME, null))
        private set

    init {
        if (activeLocale != "en") {
            loadLocaleFromDisk(activeLocale)
        }
    }

    fun str(key: String, fallback: String): String = strings[key] ?: fallback

    fun resolve(key: String, @StringRes fallbackRes: Int, vararg args: Any): String {
        val template = strings[key] ?: appContext.getString(fallbackRes)
        return if (args.isEmpty()) template else runCatching {
            String.format(template, *args)
        }.getOrDefault(template)
    }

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
                    val tempFile = File(destDir, "$code.xml.tmp")
                    val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 8_000
                        readTimeout = 15_000
                        instanceFollowRedirects = true
                        requestMethod = "GET"
                    }
                    val ok = try {
                        if (conn.responseCode != 200) {
                            false
                        } else {
                            conn.inputStream.use { input ->
                                tempFile.outputStream().use { output -> input.copyTo(output) }
                            }
                            true
                        }
                    } finally {
                        conn.disconnect()
                    }
                    if (!ok) {
                        tempFile.delete()
                        return@runCatching null
                    }
                    val parsed = parseXmlFile(tempFile)
                    if (parsed.isEmpty()) {
                        tempFile.delete()
                        null
                    } else {
                        tempFile.copyTo(destFile, overwrite = true)
                        tempFile.delete()
                        parsed
                    }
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

    fun applyCached(code: String): Boolean {
        val file = File(appContext.filesDir, "locales/$code.xml")
        if (!file.exists()) return false
        val parsed = runCatching { parseXmlFile(file) }.getOrNull() ?: return false
        if (parsed.isEmpty()) return false
        strings.clear()
        strings.putAll(parsed)
        activeLocale = code
        prefs.edit().putString(KEY_ACTIVE_LOCALE, code).apply()
        return true
    }

    fun importFromUri(uri: Uri, onResult: (Boolean, String?) -> Unit) {
        val outcome = runCatching {
            val destDir = File(appContext.filesDir, "locales").apply { mkdirs() }
            val destFile = File(destDir, "custom.xml")
            val tempFile = File(destDir, "custom.xml.tmp")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching null

            val parsed = parseXmlFile(tempFile)
            if (parsed.isEmpty()) {
                tempFile.delete()
                return@runCatching null
            }
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            val displayName = resolveDisplayName(uri) ?: "custom.xml"
            parsed to displayName
        }.getOrNull()

        if (outcome != null) {
            val (parsed, displayName) = outcome
            strings.clear()
            strings.putAll(parsed)
            activeLocale = CUSTOM_LOCALE_CODE
            customLocaleName = displayName
            prefs.edit()
                .putString(KEY_ACTIVE_LOCALE, CUSTOM_LOCALE_CODE)
                .putString(KEY_CUSTOM_LOCALE_NAME, displayName)
                .apply()
            onResult(true, displayName)
        } else {
            onResult(false, null)
        }
    }

    fun applyBuiltIn() {
        strings.clear()
        activeLocale = "en"
        prefs.edit().putString(KEY_ACTIVE_LOCALE, "en").apply()
    }

    fun deleteCachedLocale(code: String) {
        runCatching {
            File(appContext.filesDir, "locales/$code.xml").delete()
        }
        if (code == CUSTOM_LOCALE_CODE) {
            customLocaleName = null
            prefs.edit().remove(KEY_CUSTOM_LOCALE_NAME).apply()
        }
        if (activeLocale == code) {
            applyBuiltIn()
        }
    }

    fun isCached(code: String): Boolean =
        File(appContext.filesDir, "locales/$code.xml").exists()

    private fun loadLocaleFromDisk(code: String) {
        val file = File(appContext.filesDir, "locales/$code.xml")
        if (!file.exists()) {
            activeLocale = "en"
            prefs.edit().putString(KEY_ACTIVE_LOCALE, "en").apply()
            return
        }
        val parsed = runCatching { parseXmlFile(file) }.getOrNull()
        if (parsed != null && parsed.isNotEmpty()) {
            strings.clear()
            strings.putAll(parsed)
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull() ?: uri.lastPathSegment
    }

    private fun parseXmlFile(file: File): Map<String, String> =
        FileInputStream(file).use { parseXmlStream(it) }

    private fun parseXmlStream(stream: InputStream): Map<String, String> {
        val result = mutableMapOf<String, String>()
        runCatching {
            val parser: XmlPullParser = Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                setInput(stream, "UTF-8")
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
                            val key = currentName
                            if (!key.isNullOrBlank()) {
                                result[key] = value
                            }
                            currentName = null
                        }
                    }
                }
                eventType = parser.next()
            }
        }
        return result
    }

    companion object {
        const val CUSTOM_LOCALE_CODE = "custom"
        private const val KEY_ACTIVE_LOCALE = "active_locale"
        private const val KEY_CUSTOM_LOCALE_NAME = "custom_locale_name"
        const val LOCALES_BASE_URL =
            "https://raw.githubusercontent.com/JHayDEr21/Frost-Browser/main/locales/"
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

@Composable
fun kiriFmt(key: String, @StringRes fallbackRes: Int, vararg args: Any): String {
    val fallback = stringResource(fallbackRes)
    val template = LocalLocaleManager.current?.strings?.get(key) ?: fallback
    return runCatching { String.format(template, *args) }.getOrDefault(template)
}
