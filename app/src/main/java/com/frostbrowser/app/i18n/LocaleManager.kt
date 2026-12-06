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
import androidx.core.content.pm.PackageInfoCompat
import com.frostbrowser.app.BuildConfig
import com.frostbrowser.app.diagnostics.KiriLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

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

    init {
        if (activeLocale != "en") {
            loadLocaleFromDisk(activeLocale)
        }
    }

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
                fetchAndCacheLocale(code, rawUrl)
            }
            if (result != null && result.isNotEmpty()) {
                strings.clear()
                strings.putAll(result)
                activeLocale = code
                prefs.edit()
                    .putString(KEY_ACTIVE_LOCALE, code)
                    .putString(KEY_LOCALE_STAMP_PREFIX + code, currentAppBuildStamp())
                    .apply()
                onProgress(LocaleDownloadState.DONE)
            } else {
                onProgress(LocaleDownloadState.ERROR)
            }
        }
    }

    /**
     * Invalidate and re-download the active OTA locale pack whenever the APK version/install stamp
     * or the remote `locales/manifest.json` hash changes so mixed-language fallbacks don't persist.
     */
    suspend fun refreshActiveLocaleIfNeeded() {
        val code = activeLocale
        if (code == "en") return
        val refreshResult: Pair<Map<String, String>?, String?> = withContext(Dispatchers.IO) {
            runCatching {
                val appStamp = currentAppBuildStamp()
                val savedLocaleStamp = prefs.getString(KEY_LOCALE_STAMP_PREFIX + code, null)
                val savedManifestHash = prefs.getString(KEY_MANIFEST_HASH, null)

                val manifestText = fetchText(MANIFEST_URL)
                val remoteManifestHash = manifestText?.let(::sha256Hex)
                val resolvedFile = manifestText?.let { raw ->
                    runCatching {
                        val arr = JSONArray(raw)
                        (0 until arr.length())
                            .mapNotNull { arr.optJSONObject(it) }
                            .firstOrNull { it.optString("code") == code }
                            ?.optString("file")
                            ?.takeIf { it.isNotBlank() }
                    }.getOrNull()
                } ?: "$code.xml"

                val needsRefresh = !isCached(code) ||
                    savedLocaleStamp != appStamp ||
                    (remoteManifestHash != null && remoteManifestHash != savedManifestHash)

                if (!needsRefresh) {
                    return@runCatching Pair(null, remoteManifestHash)
                }

                KiriLogger.log(
                    "LocaleManager",
                    "Refreshing stale locale '$code' (stampChanged=${savedLocaleStamp != appStamp}, manifestChanged=${remoteManifestHash != savedManifestHash})"
                )
                val freshMap = fetchAndCacheLocale(code, "${LOCALES_BASE_URL}$resolvedFile")
                Pair(freshMap, remoteManifestHash)
            }.onFailure { err ->
                KiriLogger.log("LocaleManager", "Error refreshing active locale '$code'", err)
            }.getOrDefault(Pair(null, null))
        }

        val freshStrings = refreshResult.first
        val remoteHash = refreshResult.second
        if (freshStrings != null && freshStrings.isNotEmpty()) {
            strings.clear()
            strings.putAll(freshStrings)
            val editor = prefs.edit()
                .putString(KEY_LOCALE_STAMP_PREFIX + code, currentAppBuildStamp())
            if (remoteHash != null) {
                editor.putString(KEY_MANIFEST_HASH, remoteHash)
            }
            editor.apply()
        }
    }

    fun isCacheFresh(code: String): Boolean {
        if (!isCached(code)) return false
        return prefs.getString(KEY_LOCALE_STAMP_PREFIX + code, null) == currentAppBuildStamp()
    }

    private fun fetchAndCacheLocale(code: String, rawUrl: String): Map<String, String>? {
        return runCatching {
            val destDir = File(appContext.filesDir, "locales").apply { mkdirs() }
            val destFile = File(destDir, "$code.xml")
            val tempFile = File(destDir, "$code.xml.tmp")
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                requestMethod = "GET"
            }
            val ok = try {
                if (conn.responseCode != 200) {
                    KiriLogger.log(
                        "LocaleManager",
                        "Failed downloading locale '$code' from $rawUrl (HTTP ${conn.responseCode})"
                    )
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
                KiriLogger.log("LocaleManager", "Downloaded locale '$code' XML parsed empty")
                tempFile.delete()
                null
            } else {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
                parsed
            }
        }.onFailure { err ->
            KiriLogger.log("LocaleManager", "Error fetching locale '$code'", err)
        }.getOrNull()
    }

    private fun fetchText(rawUrl: String): String? {
        return runCatching {
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                requestMethod = "GET"
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                conn.inputStream.bufferedReader().readText()
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun currentAppBuildStamp(): String {
        val pkgStamp = runCatching {
            val pkgInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
            val versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo)
            "v$LOCALE_SCHEMA_VERSION:${versionCode}:${pkgInfo.lastUpdateTime}"
        }.getOrDefault("v$LOCALE_SCHEMA_VERSION:${BuildConfig.VERSION_CODE}:0")
        return pkgStamp
    }

    private fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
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

    fun applyBuiltIn() {
        strings.clear()
        activeLocale = "en"
        prefs.edit().putString(KEY_ACTIVE_LOCALE, "en").apply()
    }

    fun deleteCachedLocale(code: String) {
        runCatching {
            File(appContext.filesDir, "locales/$code.xml").delete()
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
        private const val LOCALE_SCHEMA_VERSION = 10
        private const val KEY_ACTIVE_LOCALE = "active_locale"
        private const val KEY_MANIFEST_HASH = "manifest_hash"
        private const val KEY_LOCALE_STAMP_PREFIX = "locale_stamp_"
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

@Composable
fun kiriFmt(key: String, @StringRes fallbackRes: Int, vararg args: Any): String {
    val fallback = stringResource(fallbackRes)
    val template = LocalLocaleManager.current?.strings?.get(key) ?: fallback
    return runCatching { String.format(template, *args) }.getOrDefault(template)
}
