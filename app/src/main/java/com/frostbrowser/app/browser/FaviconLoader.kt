package com.frostbrowser.app.browser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cargador ligero de favicons HD y avatares en caché de memoria y disco (cacheDir) sin librerías externas.
 */
object FaviconLoader {
    private val memoryCache = LruCache<String, Bitmap>(48)

    fun extractHost(rawUrl: String): String? = runCatching {
        val normalized = if (rawUrl.contains("://")) rawUrl else "https://$rawUrl"
        Uri.parse(normalized).host?.lowercase()?.removePrefix("www.")?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun getCachedFromMemory(rawUrl: String): Bitmap? {
        val host = extractHost(rawUrl) ?: return null
        return memoryCache.get(host)
    }

    suspend fun loadFavicon(context: Context, rawUrl: String): Bitmap? {
        val host = extractHost(rawUrl) ?: return null
        memoryCache.get(host)?.let { if (!it.isRecycled) return it }

        return withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "favicons").apply { mkdirs() }
            val safeName = host.replace(Regex("[^a-z0-9._-]"), "_") + ".png"
            val diskFile = File(cacheDir, safeName)

            if (diskFile.exists() && diskFile.length() > 0L) {
                val decoded = runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
                if (decoded != null && decoded.width >= 16 && decoded.height >= 16) {
                    memoryCache.put(host, decoded)
                    return@withContext decoded
                }
            }

            val candidates = listOf(
                "https://www.google.com/s2/favicons?domain=$host&sz=128",
                "https://icons.duckduckgo.com/ip3/$host.ico"
            )

            for (endpoint in candidates) {
                val downloaded = downloadBitmap(endpoint)
                if (downloaded != null && downloaded.width >= 16 && downloaded.height >= 16) {
                    runCatching {
                        diskFile.outputStream().use { out ->
                            downloaded.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                    }
                    memoryCache.put(host, downloaded)
                    return@withContext downloaded
                }
            }
            null
        }
    }

    suspend fun loadGithubAvatar(context: Context, username: String): Bitmap? {
        val key = "avatar_$username"
        memoryCache.get(key)?.let { if (!it.isRecycled) return it }

        return withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "avatars").apply { mkdirs() }
            val diskFile = File(cacheDir, "$username.png")
            if (diskFile.exists() && diskFile.length() > 0L) {
                val decoded = runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
                if (decoded != null) {
                    memoryCache.put(key, decoded)
                    return@withContext decoded
                }
            }
            val downloaded = downloadBitmap("https://github.com/$username.png")
            if (downloaded != null) {
                runCatching {
                    diskFile.outputStream().use { out ->
                        downloaded.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                }
                memoryCache.put(key, downloaded)
            }
            downloaded
        }
    }

    private fun downloadBitmap(endpoint: String): Bitmap? {
        return runCatching {
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Kiri/1.0.0 Android")
            }
            connection.inputStream.use { stream ->
                BitmapFactory.decodeStream(stream)
            }.also {
                connection.disconnect()
            }
        }.getOrNull()
    }
}
