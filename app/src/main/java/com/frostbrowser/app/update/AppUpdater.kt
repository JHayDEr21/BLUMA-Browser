package com.frostbrowser.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.frostbrowser.app.BuildConfig
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.UpdateChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppReleaseInfo(
    val channel: UpdateChannel,
    val tagName: String,
    val versionName: String,
    val versionCode: Int,
    val versionDisplay: String,
    val publishedAt: String,
    val notesEn: String,
    val notesEs: String,
    val assetName: String,
    val downloadUrl: String,
    val assetSizeBytes: Long,
    val selectedAbi: String
) {
    fun localizedNotes(localeCode: String): String =
        if (localeCode.startsWith("es", ignoreCase = true)) {
            notesEs.ifBlank { notesEn }
        } else {
            notesEn.ifBlank { notesEs }
        }
}

enum class UpdateCheckStatus {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    ERROR
}

object AppUpdater {

    private const val REPO_OWNER_AND_NAME = "JHayDEr21/KIRI-Browser"
    private const val UPDATE_MANIFEST_URL =
        "https://raw.githubusercontent.com/$REPO_OWNER_AND_NAME/main/update.json"
    private const val RELEASE_LATEST_URL =
        "https://api.github.com/repos/$REPO_OWNER_AND_NAME/releases/latest"
    private const val NIGHTLY_TAG_URL =
        "https://api.github.com/repos/$REPO_OWNER_AND_NAME/releases/tags/nightly"

    private const val PREFS_NAME = "bluma_updater_cache"
    private const val KEY_ETAG_PREFIX = "etag_"
    private const val KEY_BODY_PREFIX = "body_"
    private const val KEY_NIGHTLY_VERSION_CODE = "installed_nightly_version_code"

    private val SUPPORTED_SPLIT_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

    var status by mutableStateOf(UpdateCheckStatus.IDLE)
        private set
    var availableRelease by mutableStateOf<AppReleaseInfo?>(null)
        private set
    var downloadProgress by mutableFloatStateOf(0f)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var downloadedApkFile by mutableStateOf<File?>(null)
        private set
    var currentReleaseNotesEn by mutableStateOf("")
        private set
    var currentReleaseNotesEs by mutableStateOf("")
        private set

    fun detectDeviceAbi(): String {
        val deviceAbis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        return deviceAbis.firstOrNull { it in SUPPORTED_SPLIT_ABIS } ?: "arm64-v8a"
    }

    fun resetErrorOrIdle() {
        errorMessage = null
        if (status == UpdateCheckStatus.ERROR) {
            status = UpdateCheckStatus.IDLE
        }
    }

    fun onChannelChanged() {
        availableRelease = null
        downloadedApkFile = null
        errorMessage = null
        downloadProgress = 0f
        status = UpdateCheckStatus.IDLE
    }

    suspend fun checkForUpdates(
        context: Context,
        settings: BrowserSettingsStore,
        silent: Boolean = false
    ) {
        if (status == UpdateCheckStatus.CHECKING || status == UpdateCheckStatus.DOWNLOADING) return
        if (!silent) {
            status = UpdateCheckStatus.CHECKING
            errorMessage = null
        }

        val channel = settings.updateChannel
        val result = withContext(Dispatchers.IO) {
            runCatching {
                fetchManifestChannel(channel)
                    ?: fetchApiFallback(context.applicationContext, channel)
            }
        }

        result.onSuccess { release ->
            if (release == null) {
                errorMessage = "Could not check for updates"
                status = UpdateCheckStatus.ERROR
                return
            }

            if (release.notesEn.isNotBlank()) currentReleaseNotesEn = release.notesEn
            if (release.notesEs.isNotBlank()) currentReleaseNotesEs = release.notesEs

            val hasUpdate = isReleaseNewerThanCurrent(context.applicationContext, settings, channel, release)
            availableRelease = release

            if (hasUpdate) {
                downloadedApkFile = null
                status = UpdateCheckStatus.UPDATE_AVAILABLE
            } else {
                status = UpdateCheckStatus.UP_TO_DATE
            }
        }.onFailure { err ->
            KiriLogger.log("AppUpdater", "Update check failed for $channel", err)
            errorMessage = err.message?.takeIf { it.isNotBlank() } ?: "Could not check for updates"
            status = UpdateCheckStatus.ERROR
        }
    }

    suspend fun fetchCurrentVersionNotes(
        context: Context,
        localeCode: String
    ): String {
        val cached = if (localeCode.startsWith("es", ignoreCase = true)) {
            currentReleaseNotesEs
        } else {
            currentReleaseNotesEn
        }
        if (cached.isNotBlank()) return cached

        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val jsonText = fetchRawText(UPDATE_MANIFEST_URL)
                val root = JSONObject(jsonText)
                val stable = root.optJSONObject("stable") ?: return@runCatching null
                val en = stable.optString("notes_en").trim()
                val es = stable.optString("notes_es").trim()
                currentReleaseNotesEn = en
                currentReleaseNotesEs = es
                if (localeCode.startsWith("es", ignoreCase = true)) es.ifBlank { en } else en.ifBlank { es }
            }.getOrNull()
        }
        return loaded?.takeIf { it.isNotBlank() } ?: defaultBundledNotes(localeCode)
    }

    private fun defaultBundledNotes(localeCode: String): String =
        if (localeCode.startsWith("es", ignoreCase = true)) {
            "• Nuevo modo lectura editorial personalizable (tipografía, tamaño, fondos y espaciado).\n" +
                "• Menú contextual al mantener pulsado, búsqueda en página y páginas de error editoriales.\n" +
                "• Descargas blob: fiables, exportación PDF nativa, traducción por lotes y manifiesto OTA."
        } else {
            "• Customizable editorial Reader Mode (typography, text size, backgrounds, and line spacing).\n" +
                "• Long-press context sheet, Find-in-Page bar, and editorial error pages.\n" +
                "• Reliable blob: downloads, native PDF export fallback, batched translation, and OTA manifest."
        }

    private fun isReleaseNewerThanCurrent(
        appContext: Context,
        settings: BrowserSettingsStore,
        channel: UpdateChannel,
        release: AppReleaseInfo
    ): Boolean {
        val localVersion = normalizeVersion(BuildConfig.VERSION_NAME)
        val remoteVersion = normalizeVersion(release.versionName.ifBlank { release.tagName })
        val localCode = BuildConfig.VERSION_CODE

        return when (channel) {
            UpdateChannel.RELEASE -> {
                val semVerNewer = isRemoteSemVerNewer(remoteVersion, localVersion)
                val semVerEqual = compareSemVer(remoteVersion, localVersion) == 0
                val codeNewer = release.versionCode > localCode && (!semVerEqual || release.versionCode > localCode)
                semVerNewer || (semVerEqual && codeNewer)
            }
            UpdateChannel.NIGHTLY -> {
                val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val installedNightlyCode = prefs.getInt(KEY_NIGHTLY_VERSION_CODE, 0)
                val stamp = release.publishedAt.ifBlank { release.versionDisplay }
                val codeAdvanced = release.versionCode > 0 && release.versionCode > installedNightlyCode &&
                    release.versionCode != localCode
                val stampChanged = stamp.isNotBlank() && stamp != settings.installedNightlyStamp
                val nameChanged = remoteVersion.isNotBlank() &&
                    !remoteVersion.equals("nightly", ignoreCase = true) &&
                    !remoteVersion.equals(localVersion, ignoreCase = true)
                codeAdvanced || stampChanged || nameChanged
            }
        }
    }

    private fun fetchManifestChannel(channel: UpdateChannel): AppReleaseInfo? {
        return runCatching {
            val jsonText = fetchRawText(UPDATE_MANIFEST_URL)
            val root = JSONObject(jsonText)
            val key = if (channel == UpdateChannel.RELEASE) "stable" else "nightly"
            val entry = root.optJSONObject(key) ?: return@runCatching null
            val rawVer = entry.optString("versionName").trim()
            val tagName = entry.optString("tagName").trim()
                .ifBlank { if (channel == UpdateChannel.RELEASE) "v${normalizeVersion(rawVer)}" else "nightly" }
            val versionName = normalizeVersion(rawVer.ifBlank { tagName })
            val versionCode = entry.optInt("versionCode", 0)
            val publishedAt = entry.optString("publishedAt").trim()
            val notesEn = entry.optString("notes_en").trim()
            val notesEs = entry.optString("notes_es").trim()
            val templateUrl = entry.optString("apkUrl").trim()
            if (templateUrl.isBlank() || versionName.isBlank()) return@runCatching null

            val abi = detectDeviceAbi()
            val resolvedUrl = templateUrl.replace("{abi}", abi)
            val assetName = resolvedUrl.substringAfterLast('/').ifBlank { "Bluma-$tagName-$abi.apk" }
            val display = if (channel == UpdateChannel.RELEASE) {
                "v$versionName"
            } else {
                if (versionName.startsWith("nightly", ignoreCase = true)) versionName else "nightly ($versionName)"
            }

            AppReleaseInfo(
                channel = channel,
                tagName = tagName,
                versionName = versionName,
                versionCode = versionCode,
                versionDisplay = display,
                publishedAt = publishedAt,
                notesEn = notesEn,
                notesEs = notesEs,
                assetName = assetName,
                downloadUrl = resolvedUrl,
                assetSizeBytes = entry.optLong("sizeBytes", 0L),
                selectedAbi = abi
            )
        }.onFailure { err ->
            KiriLogger.log("AppUpdater", "update.json manifest fetch failed; trying GitHub API fallback", err)
        }.getOrNull()
    }

    private fun fetchApiFallback(appContext: Context, channel: UpdateChannel): AppReleaseInfo? {
        val endpoint = when (channel) {
            UpdateChannel.RELEASE -> RELEASE_LATEST_URL
            UpdateChannel.NIGHTLY -> NIGHTLY_TAG_URL
        }
        val jsonText = fetchGithubApiWithEtag(appContext, endpoint)
        return parseGithubApiReleaseInfo(channel, JSONObject(jsonText))
    }

    suspend fun downloadAndInstall(
        context: Context,
        settings: BrowserSettingsStore,
        release: AppReleaseInfo
    ): Boolean {
        if (status == UpdateCheckStatus.DOWNLOADING) return false
        status = UpdateCheckStatus.DOWNLOADING
        downloadProgress = 0f
        errorMessage = null

        val downloadResult = withContext(Dispatchers.IO) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                updatesDir.listFiles()?.forEach { old -> old.delete() }
                val targetFile = File(updatesDir, release.assetName)
                val tempFile = File(updatesDir, "${release.assetName}.part")

                val conn = (URL(release.downloadUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Bluma-Android/${BuildConfig.VERSION_NAME}")
                }
                try {
                    if (conn.responseCode !in 200..299) {
                        throw IllegalStateException("HTTP ${conn.responseCode}")
                    }
                    val total = conn.contentLengthLong.takeIf { it > 0L } ?: release.assetSizeBytes
                    var downloaded = 0L
                    conn.inputStream.use { input ->
                        tempFile.outputStream().use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (total > 0L) {
                                    downloadProgress = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                }
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }

                if (!tempFile.exists() || tempFile.length() == 0L) {
                    tempFile.delete()
                    throw IllegalStateException("Empty APK file")
                }
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                targetFile
            }
        }

        return downloadResult.fold(
            onSuccess = { apkFile ->
                downloadedApkFile = apkFile
                downloadProgress = 1f
                status = UpdateCheckStatus.READY_TO_INSTALL
                if (release.channel == UpdateChannel.NIGHTLY) {
                    val stamp = release.publishedAt.ifBlank { release.versionDisplay }
                    if (stamp.isNotBlank()) {
                        settings.updateInstalledNightlyStamp(stamp)
                    }
                    if (release.versionCode > 0) {
                        context.applicationContext
                            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                            .edit()
                            .putInt(KEY_NIGHTLY_VERSION_CODE, release.versionCode)
                            .apply()
                    }
                }
                launchApkInstaller(context, apkFile)
            },
            onFailure = { err ->
                KiriLogger.log("AppUpdater", "APK download failed", err)
                errorMessage = err.message ?: "Download error"
                status = UpdateCheckStatus.ERROR
                false
            }
        )
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
                return false
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            true
        }.onFailure { err ->
            KiriLogger.log("AppUpdater", "Failed launching package installer", err)
            errorMessage = err.message
        }.getOrDefault(false)
    }

    private fun fetchRawText(rawUrl: String): String {
        val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            instanceFollowRedirects = true
            useCaches = false
            requestMethod = "GET"
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "Bluma-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchGithubApiWithEtag(appContext: Context, endpoint: String): String {
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val etagKey = KEY_ETAG_PREFIX + endpoint.hashCode()
        val bodyKey = KEY_BODY_PREFIX + endpoint.hashCode()
        val savedEtag = prefs.getString(etagKey, null)
        val savedBody = prefs.getString(bodyKey, null)

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Bluma-Android/${BuildConfig.VERSION_NAME}")
            if (!savedEtag.isNullOrBlank() && !savedBody.isNullOrBlank()) {
                setRequestProperty("If-None-Match", savedEtag)
            }
        }
        return try {
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED && !savedBody.isNullOrBlank()) {
                return savedBody
            }
            if (code !in 200..299) {
                throw IllegalStateException("GitHub API HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val newEtag = conn.getHeaderField("ETag")
            prefs.edit().apply {
                if (!newEtag.isNullOrBlank()) putString(etagKey, newEtag)
                putString(bodyKey, body)
            }.apply()
            body
        } finally {
            conn.disconnect()
        }
    }

    private fun parseGithubApiReleaseInfo(channel: UpdateChannel, obj: JSONObject): AppReleaseInfo? {
        val tagName = obj.optString("tag_name").trim()
        if (tagName.isEmpty()) return null
        val publishedAt = obj.optString("published_at").trim()
        val body = obj.optString("body").trim()
        val assets = obj.optJSONArray("assets") ?: return null

        val targetAbi = detectDeviceAbi()
        var fallbackAsset: Triple<String, String, Long>? = null
        var matchedAsset: Triple<String, String, Long>? = null

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            val url = asset.optString("browser_download_url")
            val size = asset.optLong("size", 0L)
            if (!name.endsWith(".apk", ignoreCase = true) || url.isBlank()) continue

            if (name.contains("-$targetAbi.apk", ignoreCase = true) ||
                name.contains(targetAbi, ignoreCase = true)
            ) {
                matchedAsset = Triple(name, url, size)
                break
            }
            if (fallbackAsset == null && SUPPORTED_SPLIT_ABIS.any { abi ->
                    Build.SUPPORTED_ABIS.contains(abi) && name.contains(abi, ignoreCase = true)
                }
            ) {
                fallbackAsset = Triple(name, url, size)
            }
        }

        val chosen = matchedAsset ?: fallbackAsset ?: return null
        val commitHint = extractShortCommit(body)
        val normalizedTag = normalizeVersion(tagName)
        val displayVersion = when (channel) {
            UpdateChannel.RELEASE -> "v$normalizedTag"
            UpdateChannel.NIGHTLY -> if (commitHint != null) "nightly ($commitHint)" else "nightly"
        }

        return AppReleaseInfo(
            channel = channel,
            tagName = tagName,
            versionName = normalizedTag,
            versionCode = 0,
            versionDisplay = displayVersion,
            publishedAt = publishedAt,
            notesEn = body,
            notesEs = body,
            assetName = chosen.first,
            downloadUrl = chosen.second,
            assetSizeBytes = chosen.third,
            selectedAbi = targetAbi
        )
    }

    private fun extractShortCommit(body: String): String? {
        val regex = Regex("""\b([0-9a-f]{7,12})\b""")
        return regex.find(body)?.groupValues?.getOrNull(1)
    }

    internal fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    internal fun isRemoteSemVerNewer(remoteTag: String, currentVersion: String): Boolean =
        compareSemVer(remoteTag, currentVersion) > 0

    private fun compareSemVer(remoteRaw: String, localRaw: String): Int {
        val remoteParts = parseVersionParts(remoteRaw)
        val localParts = parseVersionParts(localRaw)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return 1
            if (r < l) return -1
        }
        return 0
    }

    private fun parseVersionParts(raw: String): List<Int> {
        return normalizeVersion(raw)
            .substringBefore('-')
            .split('.')
            .mapNotNull { it.toIntOrNull() }
    }
}
