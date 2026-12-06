package com.frostbrowser.app.browser

import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class DownloadPreview(
    val bitmap: Bitmap,
    val durationLabel: String? = null
)

/**
 * Asynchronous real-file thumbnail & metadata loader using Android built-in APIs
 * (BitmapFactory, MediaMetadataRetriever, PackageManager, PdfRenderer) with an in-memory LruCache.
 */
object DownloadPreviewLoader {

    private val cache = object : LruCache<String, DownloadPreview>(32) {}

    suspend fun loadPreview(context: Context, entry: DownloadEntry, kind: PreviewKind): DownloadPreview? {
        if (kind == PreviewKind.OTHER) return null
        val key = "${entry.id}_${entry.downloadManagerId}_${entry.localPath}"
        cache.get(key)?.let { cached ->
            if (!cached.bitmap.isRecycled) return cached
            cache.remove(key)
        }

        val loaded = withContext(Dispatchers.IO) {
            val uri = resolveEntryUri(context, entry) ?: return@withContext null
            val result = when (kind) {
                PreviewKind.IMAGE -> decodeImageThumbnail(context, uri)
                PreviewKind.VIDEO -> decodeVideoThumbnail(context, uri)
                PreviewKind.APK -> decodeApkIcon(context, entry, uri)
                PreviewKind.PDF -> decodePdfPageOne(context, uri)
                PreviewKind.OTHER -> null
            }
            if (result != null && !result.bitmap.isRecycled) {
                cache.put(key, result)
            }
            result
        }
        return loaded
    }

    enum class PreviewKind { IMAGE, VIDEO, APK, PDF, OTHER }

    fun resolveEntryUri(context: Context, entry: DownloadEntry): Uri? {
        if (entry.localPath.isNotBlank()) {
            return if (entry.localPath.startsWith("content://") || entry.localPath.startsWith("file://")) {
                Uri.parse(entry.localPath)
            } else {
                val f = File(entry.localPath)
                if (f.exists()) Uri.fromFile(f) else null
            }
        }
        if (entry.downloadManagerId > 0L) {
            return runCatching {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.getUriForDownloadedFile(entry.downloadManagerId)
            }.getOrNull()
        }
        return null
    }

    private fun decodeImageThumbnail(context: Context, uri: Uri): DownloadPreview? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            if (maxDim <= 0) return@runCatching null
            var sample = 1
            while (maxDim / sample > 360) sample *= 2
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val bmp = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@runCatching null
            DownloadPreview(bitmap = bmp)
        }.getOrNull()
    }

    private fun decodeVideoThumbnail(context: Context, uri: Uri): DownloadPreview? {
        val retriever = MediaMetadataRetriever()
        return runCatching {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.coerceAtLeast(0L)
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return@runCatching null
            DownloadPreview(
                bitmap = scaleDownIfNeeded(frame, 360),
                durationLabel = durationMs?.let(::formatDuration)
            )
        }.also {
            runCatching { retriever.release() }
        }.getOrNull()
    }

    private fun decodeApkIcon(context: Context, entry: DownloadEntry, uri: Uri): DownloadPreview? {
        return runCatching {
            val pm = context.packageManager
            val directFile = entry.localPath.takeIf { it.isNotBlank() && !it.startsWith("content://") }?.let(::File)
            var tempFile: File? = null
            val apkPath = if (directFile != null && directFile.exists()) {
                directFile.absolutePath
            } else {
                val tmp = File(context.cacheDir, "apk_preview_${entry.id}.apk")
                tempFile = tmp
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                } ?: return@runCatching null
                tmp.absolutePath
            }

            try {
                @Suppress("DEPRECATION")
                val pkgInfo = pm.getPackageArchiveInfo(apkPath, PackageManager.GET_ACTIVITIES)
                    ?: return@runCatching null
                val appInfo = pkgInfo.applicationInfo ?: return@runCatching null
                appInfo.sourceDir = apkPath
                appInfo.publicSourceDir = apkPath
                val icon = appInfo.loadIcon(pm) ?: return@runCatching null
                DownloadPreview(bitmap = drawableToBitmap(icon, 160))
            } finally {
                tempFile?.delete()
            }
        }.getOrNull()
    }

    private fun decodePdfPageOne(context: Context, uri: Uri): DownloadPreview? {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        return runCatching {
            pfd = if (uri.scheme == "file") {
                val file = uri.path?.let(::File) ?: return@runCatching null
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")
            } ?: return@runCatching null
            renderer = PdfRenderer(pfd!!)
            if (renderer!!.pageCount <= 0) return@runCatching null
            renderer!!.openPage(0).use { page ->
                val targetW = 320
                val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                val targetH = (targetW * ratio).toInt().coerceIn(180, 480)
                val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(AndroidColor.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                DownloadPreview(bitmap = bmp)
            }
        }.also {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
            return scaleDownIfNeeded(drawable.bitmap, sizePx)
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bmp
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val curMax = maxOf(src.width, src.height)
        if (curMax <= maxDim) return src
        val scale = maxDim.toFloat() / curMax.toFloat()
        val w = (src.width * scale).toInt().coerceAtLeast(1)
        val h = (src.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true).also {
            if (it !== src) src.recycle()
        }
    }

    private fun formatDuration(ms: Long): String {
        val totalSec = ms / 1000L
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return if (h > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%d:%02d", m, s)
        }
    }
}
