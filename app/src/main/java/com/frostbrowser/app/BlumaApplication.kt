package com.frostbrowser.app

import android.app.Application
import android.content.Context
import android.os.Build
import android.webkit.WebView
import java.io.File

class BlumaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (isIncognitoProcess(this)) {
            ensureIncognitoWebViewSuffix()
        }
    }

    companion object {
        const val INCOGNITO_PROCESS_SUFFIX = ":incognito"
        const val INCOGNITO_DATA_SUFFIX = "incognito"

        @Volatile
        private var suffixApplied = false

        fun currentProcessName(): String {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val name = getProcessName()
                if (!name.isNullOrBlank()) return name
            }
            return runCatching {
                File("/proc/self/cmdline").readText().trim { it <= ' ' || it == '\u0000' }
            }.getOrDefault("")
        }

        fun isIncognitoProcess(context: Context? = null): Boolean {
            val processName = currentProcessName()
            if (processName.endsWith(INCOGNITO_PROCESS_SUFFIX)) return true
            val pkg = context?.packageName
            return pkg != null && processName == "$pkg$INCOGNITO_PROCESS_SUFFIX"
        }

        fun ensureIncognitoWebViewSuffix() {
            if (suffixApplied) return
            synchronized(this) {
                if (suffixApplied) return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    runCatching {
                        WebView.setDataDirectorySuffix(INCOGNITO_DATA_SUFFIX)
                    }
                }
                suffixApplied = true
            }
        }
    }
}
