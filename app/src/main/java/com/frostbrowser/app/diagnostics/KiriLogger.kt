package com.frostbrowser.app.diagnostics

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.frostbrowser.app.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Circular in-memory + disk diagnostic logger (capped at 200 KB) gated by Developer Mode.
 */
object KiriLogger {

    private const val MAX_MEMORY_ENTRIES = 250
    private const val MAX_LOG_BYTES = 200 * 1024
    private val KIRI_VERSION = BuildConfig.VERSION_NAME

    private val lock = Any()
    private val ringBuffer = ArrayDeque<String>(MAX_MEMORY_ENTRIES)
    private var logFile: File? = null
    private var crashHandlerInstalled = false

    @Volatile
    var isEnabled: Boolean = false

    var versionCounter by mutableIntStateOf(0)
        private set

    fun init(context: Context, enabled: Boolean) {
        val dir = File(context.applicationContext.filesDir, "logs").apply { mkdirs() }
        val file = File(dir, "kiri_diagnostics.log")
        synchronized(lock) {
            logFile = file
            isEnabled = enabled
            if (enabled && file.exists() && ringBuffer.isEmpty()) {
                runCatching {
                    file.readLines().takeLast(MAX_MEMORY_ENTRIES).forEach { ringBuffer.addLast(it) }
                }
            }
        }
        installCrashHandler()
    }

    fun setDeveloperMode(enabled: Boolean) {
        isEnabled = enabled
        if (enabled) {
            log("DEV", "Developer Mode enabled (${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} / SDK ${Build.VERSION.SDK_INT}, Bluma $KIRI_VERSION)")
        }
    }

    fun log(tag: String, message: String, throwable: Throwable? = null) {
        if (!isEnabled) return
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        val entry = buildString {
            append("[$timestamp] [$tag] $message")
            if (throwable != null) {
                append('\n')
                append(Log.getStackTraceString(throwable).trimEnd())
            }
        }
        synchronized(lock) {
            while (ringBuffer.size >= MAX_MEMORY_ENTRIES) {
                ringBuffer.removeFirst()
            }
            ringBuffer.addLast(entry)
            appendToDisk(entry)
        }
        versionCounter++
    }

    fun logWebError(url: String?, code: Int, description: String?) {
        if (!isEnabled) return
        val target = url?.take(140) ?: "unknown"
        log("WEBVIEW", "code=$code desc=${description ?: "n/a"} url=$target")
    }

    fun readLogs(): String {
        synchronized(lock) {
            val fileText = runCatching { logFile?.takeIf { it.exists() }?.readText() }.getOrNull()
            if (!fileText.isNullOrBlank()) return fileText
            return ringBuffer.joinToString("\n")
        }
    }

    fun clearLogs() {
        synchronized(lock) {
            ringBuffer.clear()
            runCatching { logFile?.delete() }
        }
        versionCounter++
    }

    fun buildGitHubIssueUrl(): String {
        val deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · Bluma v$KIRI_VERSION"
        val rawTail = readLogs().takeLast(2400).ifBlank { "(no diagnostic entries recorded)" }
        val title = Uri.encode("Bug report: Bluma v$KIRI_VERSION (${Build.MODEL})")
        val body = Uri.encode(
            "### Environment\n- Device: $deviceInfo\n\n### Steps to Reproduce\n1. \n\n### Diagnostic Logs\n```\n$rawTail\n```"
        )
        return "https://github.com/JHayDEr21/KIRI-Browser/issues/new?labels=bug&title=$title&body=$body"
    }

    private fun appendToDisk(entry: String) {
        val file = logFile ?: return
        runCatching {
            file.appendText("$entry\n")
            if (file.length() > MAX_LOG_BYTES) {
                val content = file.readText()
                val half = content.takeLast(MAX_LOG_BYTES / 2)
                val trimmed = half.substringAfter('\n', half)
                file.writeText(trimmed)
            }
        }
    }

    private fun installCrashHandler() {
        if (crashHandlerInstalled) return
        crashHandlerInstalled = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            if (isEnabled) {
                log(
                    "CRASH",
                    "Uncaught exception on thread '${thread.name}' | ${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) | Bluma v$KIRI_VERSION",
                    throwable
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }
}
