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
    val versionDisplay: String,
    val publishedAt: String,
    val notes: String,
    val assetName: String,
    val downloadUrl: String,
    val assetSizeBytes: Long,
    val selectedAbi: String
)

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
    private const val RELEASE_LATEST_URL =
        "https://api.github.com/repos/$REPO_OWNER_AND_NAME/releases/latest"
    private const val NIGHTLY_TAG_URL =
        "https://api.github.com/repos/$REPO_OWNER_AND_NAME/releases/tags/nightly"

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
        settings: BrowserSettingsStore,
        silent: Boolean = false
    ) {
        if (status == UpdateCheckStatus.CHECKING || status == UpdateCheckStatus.DOWNLOADING) return
        if (!silent) {
            status = UpdateCheckStatus.CHECKING
            errorMessage = null
        }

        val channel = settings.updateChannel
        val endpoint = when (channel) {
            UpdateChannel.RELEASE -> RELEASE_LATEST_URL
            UpdateChannel.NIGHTLY -> NIGHTLY_TAG_URL
        }

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val jsonText = fetchJsonString(endpoint)
                parseReleaseInfo(channel, JSONObject(jsonText))
            }
        }

        result.onSuccess { release ->
            if (release == null) {
                if (!silent) {
                    status = UpdateCheckStatus.UP_TO_DATE
                    availableRelease = null
                }
                return
            }

            val hasUpdate = when (channel) {
                UpdateChannel.RELEASE -> isRemoteSemVerNewer(
                    remoteTag = release.tagName,
                    currentVersion = BuildConfig.VERSION_NAME
                )
                UpdateChannel.NIGHTLY -> {
                    val stamp = release.publishedAt.ifBlank { release.versionDisplay }
                    stamp.isNotBlank() && stamp != settings.installedNightlyStamp
                }
            }

            if (hasUpdate) {
                availableRelease = release
                downloadedApkFile = null
                status = UpdateCheckStatus.UPDATE_AVAILABLE
            } else {
                availableRelease = release
                if (!silent || status == UpdateCheckStatus.IDLE) {
                    status = UpdateCheckStatus.UP_TO_DATE
                }
            }
        }.onFailure { err ->
            KiriLogger.log("AppUpdater", "Update check failed for $channel", err)
            if (!silent) {
                errorMessage = err.message ?: "Network error"
                status = UpdateCheckStatus.ERROR
            }
        }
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

    private fun fetchJsonString(endpoint: String): String {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Bluma-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("GitHub API HTTP ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseReleaseInfo(channel: UpdateChannel, obj: JSONObject): AppReleaseInfo? {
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
        val displayVersion = when (channel) {
            UpdateChannel.RELEASE -> tagName
            UpdateChannel.NIGHTLY -> if (commitHint != null) "nightly ($commitHint)" else "nightly"
        }

        return AppReleaseInfo(
            channel = channel,
            tagName = tagName,
            versionDisplay = displayVersion,
            publishedAt = publishedAt,
            notes = body,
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

    internal fun isRemoteSemVerNewer(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val localParts = parseVersionParts(currentVersion)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .split('.')
            .mapNotNull { it.toIntOrNull() }
    }
}
