package com.frostbrowser.app.browser

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.WebView
import com.frostbrowser.app.diagnostics.KiriLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

data class ResolvedDownloadInfo(
    val fileName: String,
    val mimeType: String
)

data class SavedLocalDownload(
    val location: String,
    val fileName: String,
    val mimeType: String
)

data class CapturedBlobFile(
    val cacheFilePath: String,
    val mimeType: String,
    val suggestedExtension: String
)

object DownloadHelper {

    private val GENERIC_MIMES = setOf(
        "",
        "application/octet-stream",
        "binary/octet-stream",
        "application/unknown"
    )

    data class MagicMatch(val ext: String, val mimeType: String)

    /**
     * Injected early on every page so Blobs passed to URL.createObjectURL remain retained in
     * window.__blumaBlobStore for 60 seconds even if the page immediately calls URL.revokeObjectURL.
     */
    val BLOB_HOOK_JS: String = """
        (() => {
          try {
            if (window.__blumaBlobHooked) return;
            window.__blumaBlobHooked = true;
            window.__blumaBlobStore = window.__blumaBlobStore || Object.create(null);
            const origCreate = URL.createObjectURL.bind(URL);
            const origRevoke = URL.revokeObjectURL.bind(URL);
            URL.createObjectURL = function(obj) {
              const url = origCreate(obj);
              try {
                if (obj instanceof Blob && typeof url === 'string' && url.startsWith('blob:')) {
                  window.__blumaBlobStore[url] = obj;
                  setTimeout(() => {
                    try {
                      if (window.__blumaBlobStore && window.__blumaBlobStore[url] === obj) {
                        delete window.__blumaBlobStore[url];
                      }
                    } catch (_) {}
                  }, 60000);
                }
              } catch (_) {}
              return url;
            };
            URL.revokeObjectURL = function(url) {
              try {
                if (window.__blumaBlobStore && window.__blumaBlobStore[url]) {
                  setTimeout(() => {
                    try { origRevoke(url); } catch (_) {}
                  }, 60000);
                  return;
                }
              } catch (_) {}
              return origRevoke(url);
            };
          } catch (_) {}
        })();
    """.trimIndent()

    fun detectMagicMatch(
        bytes: ByteArray,
        urlHint: String = "",
        mimeHint: String = "",
        dispositionHint: String = ""
    ): MagicMatch? {
        if (bytes.size < 4) return null
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF

        if (b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF) {
            return MagicMatch("jpg", "image/jpeg")
        }
        if (b0 == 0x89 && b1 == 0x50 && b2 == 0x4E && b3 == 0x47) {
            return MagicMatch("png", "image/png")
        }
        if (bytes.size >= 12 &&
            b0 == 0x52 && b1 == 0x49 && b2 == 0x46 && b3 == 0x46 &&
            bytes[8] == 'W'.code.toByte() && bytes[9] == 'E'.code.toByte() &&
            bytes[10] == 'B'.code.toByte() && bytes[11] == 'P'.code.toByte()
        ) {
            return MagicMatch("webp", "image/webp")
        }
        if (b0 == 0x47 && b1 == 0x49 && b2 == 0x46 && b3 == 0x38) {
            return MagicMatch("gif", "image/gif")
        }
        if (b0 == 0x25 && b1 == 0x50 && b2 == 0x44 && b3 == 0x46) {
            return MagicMatch("pdf", "application/pdf")
        }
        if (b0 == 0x50 && b1 == 0x4B && b2 == 0x03 && b3 == 0x04) {
            val combined = "$urlHint $mimeHint $dispositionHint".lowercase()
            return if (combined.contains("android.package-archive") || combined.contains(".apk")) {
                MagicMatch("apk", "application/vnd.android.package-archive")
            } else {
                MagicMatch("zip", "application/zip")
            }
        }
        if (bytes.size >= 8 &&
            bytes[4] == 'f'.code.toByte() && bytes[5] == 't'.code.toByte() &&
            bytes[6] == 'y'.code.toByte() && bytes[7] == 'p'.code.toByte()
        ) {
            return MagicMatch("mp4", "video/mp4")
        }
        return null
    }

    fun sanitizeFileName(raw: String, fallbackExt: String = ""): String {
        val cleaned = raw.trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .ifBlank { "bluma_download" }
        return if (fallbackExt.isNotBlank() && !cleaned.contains('.')) {
            "$cleaned.$fallbackExt"
        } else {
            cleaned
        }
    }

    fun applyExtension(fileName: String, ext: String): String {
        if (ext.isBlank()) return fileName
        val currentExt = fileName.substringAfterLast('.', "").lowercase()
        return when {
            currentExt.isBlank() -> "$fileName.$ext"
            currentExt == "bin" || currentExt == "dat" -> fileName.substringBeforeLast('.') + ".$ext"
            else -> fileName
        }
    }

    private fun replaceExtension(fileName: String, ext: String): String =
        "${fileName.substringBeforeLast('.', fileName).trimEnd('.')}.$ext"

    private fun extensionFromMime(mime: String): String {
        val m = mime.substringBefore(';').trim().lowercase()
        return when (m) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "image/svg+xml" -> "svg"
            "application/pdf" -> "pdf"
            "application/vnd.android.package-archive" -> "apk"
            "application/zip", "application/x-zip-compressed" -> "zip"
            "video/mp4" -> "mp4"
            "video/webm" -> "webm"
            "audio/mpeg", "audio/mp3" -> "mp3"
            "text/plain" -> "txt"
            "application/json" -> "json"
            else -> ""
        }
    }

    suspend fun resolveSmartDownloadInfo(download: PendingDownload): ResolvedDownloadInfo =
        withContext(Dispatchers.IO) {
            if (!download.localBlobCachePath.isNullOrBlank()) {
                val cachedFile = File(download.localBlobCachePath)
                val headBytes = if (cachedFile.exists()) {
                    runCatching {
                        cachedFile.inputStream().use { input ->
                            val buf = ByteArray(32)
                            val n = input.read(buf)
                            if (n > 0) buf.copyOf(n) else ByteArray(0)
                        }
                    }.getOrDefault(ByteArray(0))
                } else {
                    ByteArray(0)
                }
                val magic = detectMagicMatch(
                    bytes = headBytes,
                    urlHint = download.url,
                    mimeHint = download.mimeType,
                    dispositionHint = download.contentDisposition
                )
                val finalMime = magic?.mimeType
                    ?: download.mimeType.takeIf { it.isNotBlank() && it.lowercase() !in GENERIC_MIMES }
                    ?: "application/octet-stream"
                val ext = magic?.ext ?: extensionFromMime(finalMime)
                val baseGuess = URLUtil.guessFileName(
                    download.url,
                    download.contentDisposition.ifBlank { null },
                    finalMime
                )
                val cleanGuess = if (baseGuess.isBlank() || baseGuess.startsWith("download", true)) {
                    "bluma_${System.currentTimeMillis() / 1000L}"
                } else {
                    baseGuess
                }
                val finalName = if (ext.isNotBlank()) {
                    replaceExtension(sanitizeFileName(cleanGuess), ext)
                } else {
                    sanitizeFileName(cleanGuess)
                }
                return@withContext ResolvedDownloadInfo(fileName = finalName, mimeType = finalMime)
            }

            val url = download.url
            if (url.startsWith("data:", ignoreCase = true)) {
                val parsed = parseDataUri(url)
                val headerMime = parsed?.mimeType?.takeIf { it.isNotBlank() } ?: download.mimeType
                val magic = parsed?.bytes?.let {
                    detectMagicMatch(it, urlHint = "", mimeHint = headerMime, dispositionHint = download.contentDisposition)
                }
                val finalMime = magic?.mimeType ?: headerMime.ifBlank { "application/octet-stream" }
                val ext = magic?.ext ?: extensionFromMime(finalMime)
                val baseName = "bluma_${System.currentTimeMillis() / 1000L}"
                return@withContext ResolvedDownloadInfo(
                    fileName = if (ext.isBlank()) baseName else "$baseName.$ext",
                    mimeType = finalMime
                )
            }

            var effectiveMime = download.mimeType.substringBefore(';').trim()
            var guessed = URLUtil.guessFileName(
                url,
                download.contentDisposition.ifBlank { null },
                effectiveMime.ifBlank { null }
            )

            val ext = guessed.substringAfterLast('.', "").lowercase()
            val needsMagicProbe = ext.isBlank() ||
                ext == "bin" ||
                ext == "dat" ||
                effectiveMime.lowercase() in GENERIC_MIMES

            if (needsMagicProbe && (url.startsWith("http://", true) || url.startsWith("https://", true))) {
                val probe = probeRemoteMagicBytes(url, download.userAgent)
                if (probe != null) {
                    val serverMime = probe.serverMime.substringBefore(';').trim()
                    if (effectiveMime.lowercase() in GENERIC_MIMES && serverMime.isNotBlank() && serverMime.lowercase() !in GENERIC_MIMES) {
                        effectiveMime = serverMime
                    }
                    val magic = detectMagicMatch(
                        bytes = probe.headBytes,
                        urlHint = url,
                        mimeHint = effectiveMime,
                        dispositionHint = download.contentDisposition
                    )
                    if (magic != null) {
                        effectiveMime = magic.mimeType
                        guessed = replaceExtension(guessed, magic.ext)
                    } else {
                        val mimeExt = extensionFromMime(effectiveMime)
                        if (mimeExt.isNotBlank()) {
                            guessed = replaceExtension(guessed, mimeExt)
                        } else if (guessed.substringAfterLast('.', "").lowercase() in setOf("bin", "dat")) {
                            guessed = guessed.substringBeforeLast('.')
                        }
                    }
                }
            }
            if (guessed.substringAfterLast('.', "").lowercase() in setOf("bin", "dat")) {
                guessed = guessed.substringBeforeLast('.')
            }

            ResolvedDownloadInfo(
                fileName = sanitizeFileName(guessed),
                mimeType = effectiveMime
            )
        }

    private data class RemoteProbe(val headBytes: ByteArray, val serverMime: String)

    private fun probeRemoteMagicBytes(rawUrl: String, userAgent: String): RemoteProbe? {
        return runCatching {
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 6_000
                instanceFollowRedirects = true
                setRequestProperty("Range", "bytes=0-31")
                if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
                val cookies = runCatching { CookieManager.getInstance().getCookie(rawUrl) }.getOrNull()
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) return@runCatching null
                val buf = ByteArray(32)
                var readTotal = 0
                conn.inputStream.use { stream ->
                    while (readTotal < buf.size) {
                        val n = stream.read(buf, readTotal, buf.size - readTotal)
                        if (n <= 0) break
                        readTotal += n
                    }
                }
                RemoteProbe(
                    headBytes = buf.copyOf(readTotal),
                    serverMime = conn.contentType.orEmpty()
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    data class ParsedDataUri(val mimeType: String, val bytes: ByteArray)

    fun parseDataUri(dataUrl: String): ParsedDataUri? {
        val commaIdx = dataUrl.indexOf(',')
        if (commaIdx <= 5) return null
        val meta = dataUrl.substring(5, commaIdx)
        val payload = dataUrl.substring(commaIdx + 1)
        val isBase64 = meta.contains(";base64", ignoreCase = true)
        val mime = meta.substringBefore(';').trim().ifBlank { "application/octet-stream" }
        val bytes = runCatching {
            if (isBase64) {
                Base64.decode(payload, Base64.DEFAULT)
            } else {
                Uri.decode(payload).toByteArray(Charsets.UTF_8)
            }
        }.getOrNull() ?: return null
        if (bytes.isEmpty()) return null
        return ParsedDataUri(mime, bytes)
    }

    suspend fun saveCachedBlobToDownloads(
        context: Context,
        cacheFilePath: String,
        requestedFileName: String?,
        fallbackMime: String
    ): SavedLocalDownload? = withContext(Dispatchers.IO) {
        val sourceFile = File(cacheFilePath)
        if (!sourceFile.exists() || sourceFile.length() == 0L) return@withContext null
        try {
            val headBytes = sourceFile.inputStream().use { input ->
                val buf = ByteArray(32)
                val n = input.read(buf)
                if (n > 0) buf.copyOf(n) else ByteArray(0)
            }
            val magic = detectMagicMatch(headBytes, mimeHint = fallbackMime)
            val finalMime = magic?.mimeType
                ?: fallbackMime.takeIf { it.isNotBlank() && it.lowercase() !in GENERIC_MIMES }
                ?: "application/octet-stream"
            val ext = magic?.ext ?: extensionFromMime(finalMime)
            val rawName = requestedFileName?.takeIf { it.isNotBlank() }
                ?: "bluma_${System.currentTimeMillis() / 1000L}${if (ext.isBlank()) "" else ".$ext"}"
            val sanitizedName = sanitizeFileName(rawName, ext)
            val finalName = if (magic != null && ext.isNotBlank()) {
                replaceExtension(sanitizedName, ext)
            } else {
                applyExtension(sanitizedName, ext)
            }

            writeStreamToDownloads(context, finalName, finalMime) { output ->
                sourceFile.inputStream().use { input -> input.copyTo(output) }
            }
        } finally {
            runCatching { sourceFile.delete() }
        }
    }

    suspend fun saveDataUrlToDownloads(
        context: Context,
        dataUrl: String,
        requestedFileName: String?,
        fallbackMime: String
    ): SavedLocalDownload? = withContext(Dispatchers.IO) {
        val parsed = parseDataUri(dataUrl) ?: return@withContext null
        val magic = detectMagicMatch(parsed.bytes, mimeHint = parsed.mimeType.ifBlank { fallbackMime })
        val finalMime = magic?.mimeType
            ?: parsed.mimeType.takeIf { it.isNotBlank() && it !in GENERIC_MIMES }
            ?: fallbackMime.ifBlank { "application/octet-stream" }
        val ext = magic?.ext ?: extensionFromMime(finalMime)
        val rawName = requestedFileName?.takeIf { it.isNotBlank() }
            ?: "bluma_${System.currentTimeMillis() / 1000L}${if (ext.isBlank()) "" else ".$ext"}"
        val sanitizedName = sanitizeFileName(rawName, ext)
        val finalName = if (magic != null) replaceExtension(sanitizedName, ext) else applyExtension(sanitizedName, ext)

        writeStreamToDownloads(context, finalName, finalMime) { output ->
            output.write(parsed.bytes)
        }
    }

    private fun writeStreamToDownloads(
        context: Context,
        finalName: String,
        finalMime: String,
        writer: (java.io.OutputStream) -> Unit
    ): SavedLocalDownload? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, finalName)
                put(MediaStore.Downloads.MIME_TYPE, finalMime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return null
            val wrote = runCatching {
                resolver.openOutputStream(uri)?.use(writer) ?: return@runCatching false
                true
            }.getOrDefault(false)
            if (!wrote) {
                resolver.delete(uri, null, null)
                return null
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return SavedLocalDownload(
                location = uri.toString(),
                fileName = finalName,
                mimeType = finalMime
            )
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).apply { mkdirs() }
            var dest = File(dir, finalName)
            if (dest.exists()) {
                val base = finalName.substringBeforeLast('.', finalName)
                val dotExt = finalName.substringAfterLast('.', "")
                dest = File(dir, "${base}_${System.currentTimeMillis() % 10000}${if (dotExt.isNotEmpty()) ".$dotExt" else ""}")
            }
            dest.outputStream().use(writer)
            MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), arrayOf(finalMime), null)
            return SavedLocalDownload(
                location = dest.absolutePath,
                fileName = dest.name,
                mimeType = finalMime
            )
        }
    }

    /**
     * Captures a blob: URL (including revoked URLs retained in window.__blumaBlobStore)
     * in 256 KB chunks into a temporary cache file and detects real extension via magic bytes.
     */
    fun captureBlobChunked(
        context: Context,
        webView: WebView,
        blobUrl: String,
        onResult: (CapturedBlobFile?) -> Unit
    ) {
        if (!blobUrl.startsWith("blob:", ignoreCase = true)) {
            onResult(null)
            return
        }

        val token = UUID.randomUUID().toString()
        val bridgeName = "BlumaBlob${token.replace("-", "")}"
        val handler = Handler(Looper.getMainLooper())
        val stageDir = File(context.cacheDir, "blob_stage").apply { mkdirs() }
        val destFile = File(stageDir, "blob_$token.tmp")
        lateinit var timeout: Runnable

        val bridge = ChunkedBlobBridge(token, destFile, handler) { captured ->
            webView.removeCallbacks(timeout)
            webView.removeJavascriptInterface(bridgeName)
            onResult(captured)
        }
        timeout = Runnable { bridge.fail(token) }
        webView.addJavascriptInterface(bridge, bridgeName)
        webView.postDelayed(timeout, BLOB_CAPTURE_TIMEOUT_MS)

        val script = """
            (async () => {
              const token = ${JSONObject.quote(token)};
              const blobUrl = ${JSONObject.quote(blobUrl)};
              const bridge = window[${JSONObject.quote(bridgeName)}];
              if (!bridge) return;
              try {
                let blob = (window.__blumaBlobStore && window.__blumaBlobStore[blobUrl]) || null;
                if (!blob) {
                  const res = await fetch(blobUrl);
                  if (!res.ok) throw new Error('Blob read failed');
                  blob = await res.blob();
                }
                if (!blob || blob.size > $MAX_BLOB_BYTES) throw new Error('Blob too large or missing');
                const chunkSize = $BLOB_CHUNK_BYTES;
                for (let offset = 0; offset < blob.size; offset += chunkSize) {
                  const slice = blob.slice(offset, Math.min(offset + chunkSize, blob.size));
                  const buf = await slice.arrayBuffer();
                  const bytes = new Uint8Array(buf);
                  let bin = '';
                  const step = 0x8000;
                  for (let i = 0; i < bytes.length; i += step) {
                    bin += String.fromCharCode.apply(null, bytes.subarray(i, i + step));
                  }
                  bridge.onChunk(token, btoa(bin));
                }
                bridge.onComplete(token, String(blob.type || ''));
              } catch (e) {
                bridge.onError(token);
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private class ChunkedBlobBridge(
        private val expectedToken: String,
        private val destFile: File,
        private val handler: Handler,
        private val onResult: (CapturedBlobFile?) -> Unit
    ) {
        private val completed = AtomicBoolean(false)
        private val bufferLock = Any()
        private var stream = runCatching { destFile.outputStream().buffered() }.getOrNull()
        private var totalBytes = 0L

        @JavascriptInterface
        fun onChunk(token: String, base64Chunk: String) {
            if (token != expectedToken || completed.get()) return
            runCatching {
                val bytes = Base64.decode(base64Chunk, Base64.DEFAULT)
                synchronized(bufferLock) {
                    if (totalBytes + bytes.size > MAX_BLOB_BYTES) {
                        throw IllegalStateException("Blob exceeded limit")
                    }
                    stream?.write(bytes)
                    totalBytes += bytes.size
                }
            }.onFailure { err ->
                KiriLogger.log("DownloadHelper", "Failed decoding blob chunk", err)
                onError(token)
            }
        }

        @JavascriptInterface
        fun onComplete(token: String, rawMime: String) {
            if (token != expectedToken || !completed.compareAndSet(false, true)) return
            val captured = runCatching {
                synchronized(bufferLock) {
                    stream?.flush()
                    stream?.close()
                    stream = null
                }
                if (!destFile.exists() || destFile.length() == 0L) {
                    destFile.delete()
                    return@runCatching null
                }
                val headBytes = destFile.inputStream().use { input ->
                    val buf = ByteArray(32)
                    val n = input.read(buf)
                    if (n > 0) buf.copyOf(n) else ByteArray(0)
                }
                val magic = detectMagicMatch(headBytes, mimeHint = rawMime)
                val finalMime = magic?.mimeType
                    ?: rawMime.takeIf { it.isNotBlank() && it.lowercase() !in GENERIC_MIMES }
                    ?: "application/octet-stream"
                val ext = magic?.ext ?: extensionFromMime(finalMime)
                CapturedBlobFile(
                    cacheFilePath = destFile.absolutePath,
                    mimeType = finalMime,
                    suggestedExtension = ext
                )
            }.onFailure {
                runCatching { destFile.delete() }
            }.getOrNull()
            handler.post { onResult(captured) }
        }

        @JavascriptInterface
        fun onError(token: String) {
            finishFailure(token)
        }

        fun fail(token: String) {
            finishFailure(token)
        }

        private fun finishFailure(token: String) {
            if (token != expectedToken || !completed.compareAndSet(false, true)) return
            synchronized(bufferLock) {
                runCatching { stream?.close() }
                stream = null
            }
            runCatching { destFile.delete() }
            handler.post { onResult(null) }
        }
    }

    private const val BLOB_CHUNK_BYTES = 256 * 1024
    private const val MAX_BLOB_BYTES = 32 * 1024 * 1024
    private const val BLOB_CAPTURE_TIMEOUT_MS = 35_000L
}
