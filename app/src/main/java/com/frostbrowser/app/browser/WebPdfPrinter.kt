package com.frostbrowser.app.browser

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebView
import com.frostbrowser.app.diagnostics.KiriLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream

sealed interface PrintOrPdfOutcome {
    data object LaunchedSystemPrint : PrintOrPdfOutcome
    data class SavedFallbackPdf(val saved: SavedLocalDownload) : PrintOrPdfOutcome
    data object Failed : PrintOrPdfOutcome
}

/**
 * Safely invokes Android's PrintManager when Print Spooler is installed and enabled,
 * falling back cleanly to native PdfDocument export into Downloads/ without crashing.
 */
object WebPdfPrinter {

    private const val PRINT_SPOOLER_PKG = "com.android.printspooler"

    fun isPrintSpoolerAvailable(context: Context): Boolean {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getApplicationInfo(
                    PRINT_SPOOLER_PKG,
                    PackageManager.ApplicationInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(PRINT_SPOOLER_PKG, 0)
            }
            info.enabled
        }.getOrDefault(false)
    }

    suspend fun printOrExportPdf(
        context: Context,
        webView: WebView,
        pageTitle: String
    ): PrintOrPdfOutcome {
        val jobName = pageTitle.ifBlank { "Bluma Page" }
        val pm = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager

        if (pm != null && isPrintSpoolerAvailable(context)) {
            val printLaunched = try {
                val adapter = webView.createPrintDocumentAdapter(jobName)
                pm.print(jobName, adapter, PrintAttributes.Builder().build())
                true
            } catch (error: ActivityNotFoundException) {
                KiriLogger.log("WebPdfPrinter", "PrintSpooler activity unavailable; falling back to PDF", error)
                false
            } catch (error: RuntimeException) {
                KiriLogger.log("WebPdfPrinter", "PrintManager failed; falling back to PDF", error)
                false
            }
            if (printLaunched) {
                return PrintOrPdfOutcome.LaunchedSystemPrint
            }
        } else {
            KiriLogger.log("WebPdfPrinter", "PrintSpooler not installed/enabled; exporting PDF directly")
        }

        val saved = exportWebViewToPdfDownloads(context, webView, jobName)
        return if (saved != null) {
            PrintOrPdfOutcome.SavedFallbackPdf(saved)
        } else {
            PrintOrPdfOutcome.Failed
        }
    }

    private suspend fun exportWebViewToPdfDownloads(
        context: Context,
        webView: WebView,
        title: String
    ): SavedLocalDownload? {
        val contentWidth = webView.width.coerceAtLeast(720)
        val viewportHeight = webView.height.coerceAtLeast(1080)
        @Suppress("DEPRECATION")
        val fullContentPx = (webView.contentHeight * webView.scale).toInt().coerceAtLeast(viewportHeight)
        val pageWidth = 595
        val pageHeight = 842
        val scale = pageWidth.toFloat() / contentWidth.toFloat()
        val sliceContentHeight = (pageHeight / scale).toInt().coerceAtLeast(1)
        val maxPages = 16
        val pageCount = ((fullContentPx + sliceContentHeight - 1) / sliceContentHeight).coerceIn(1, maxPages)

        val document = PdfDocument()
        val originalScrollX = webView.scrollX
        val originalScrollY = webView.scrollY

        try {
            for (pageIndex in 0 until pageCount) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                val offsetContentY = pageIndex * sliceContentHeight
                canvas.save()
                canvas.scale(scale, scale)
                canvas.translate(-originalScrollX.toFloat(), -offsetContentY.toFloat())
                webView.draw(canvas)
                canvas.restore()
                document.finishPage(page)
            }
        } catch (error: RuntimeException) {
            KiriLogger.log("WebPdfPrinter", "Failed drawing WebView into PdfDocument", error)
            document.close()
            return null
        }

        val baseFileName = DownloadHelper.sanitizeFileName(title, "pdf")
            .let { if (it.endsWith(".pdf", ignoreCase = true)) it else "${it.substringBeforeLast('.')}.pdf" }

        return withContext(Dispatchers.IO) {
            try {
                writePdfDocument(context, document, baseFileName)
            } finally {
                document.close()
            }
        }
    }

    private fun writePdfDocument(
        context: Context,
        document: PdfDocument,
        fileName: String
    ): SavedLocalDownload? {
        val mime = "application/pdf"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            val ok = runCatching {
                resolver.openOutputStream(uri)?.use { stream: OutputStream ->
                    document.writeTo(stream)
                } ?: return@runCatching false
                true
            }.getOrDefault(false)
            if (!ok) {
                resolver.delete(uri, null, null)
                return null
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return SavedLocalDownload(
                location = uri.toString(),
                fileName = fileName,
                mimeType = mime
            )
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).apply { mkdirs() }
            var dest = File(dir, fileName)
            if (dest.exists()) {
                val base = fileName.substringBeforeLast('.')
                dest = File(dir, "${base}_${System.currentTimeMillis() % 10000}.pdf")
            }
            val ok = runCatching {
                dest.outputStream().use { document.writeTo(it) }
                true
            }.getOrDefault(false)
            if (!ok) return null
            MediaScannerConnection.scanFile(context, arrayOf(dest.absolutePath), arrayOf(mime), null)
            return SavedLocalDownload(
                location = dest.absolutePath,
                fileName = dest.name,
                mimeType = mime
            )
        }
    }
}
