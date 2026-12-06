package com.frostbrowser.app.browser

import android.app.Activity
import android.content.Context
import android.os.Process
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewDatabase
import java.io.File

/**
 * Performs an aggressive teardown of all WebView storage and process state
 * associated with the isolated :incognito process.
 */
object IncognitoCleaner {

    @Volatile
    private var cleanedOnce = false

    fun wipeAll(context: Context, webViews: List<WebView> = emptyList(), killProcess: Boolean = true) {
        if (killProcess && cleanedOnce) {
            Process.killProcess(Process.myPid())
            return
        }
        cleanedOnce = true

        webViews.forEach { webView ->
            runCatching {
                webView.stopLoading()
                webView.clearCache(true)
                webView.clearHistory()
                webView.clearFormData()
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView.removeAllViews()
                webView.destroy()
            }
        }

        runCatching {
            CookieManager.getInstance().apply {
                removeAllCookies(null)
                removeSessionCookies(null)
                flush()
            }
        }
        runCatching { WebStorage.getInstance().deleteAllData() }
        runCatching { WebViewDatabase.getInstance(context).clearFormData() }

        runCatching {
            val incognitoDir = File(context.dataDir, "app_webview_incognito")
            if (incognitoDir.exists()) {
                incognitoDir.deleteRecursively()
            }
        }
        runCatching {
            val webViewCache = File(context.cacheDir, "WebView")
            if (webViewCache.exists()) {
                webViewCache.deleteRecursively()
            }
        }

        if (killProcess) {
            (context as? Activity)?.finishAndRemoveTask()
            Process.killProcess(Process.myPid())
        }
    }
}
