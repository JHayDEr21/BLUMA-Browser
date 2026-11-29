package com.frostbrowser.app.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.frostbrowser.app.adblock.AdBlocker

data class PendingDownload(
    val url: String,
    val userAgent: String,
    val contentDisposition: String,
    val mimeType: String
)

/**
 * Gestor multi-pestana en memoria con creacion, navegacion y liberacion completa de WebView.
 */
@Stable
class TabManager(
    private val context: Context,
    private val onDownloadRequested: (PendingDownload) -> Unit
) {
    val tabs = mutableStateListOf<BrowserTab>()
    var activeTabId by mutableStateOf<String?>(null)
    var adBlockerEnabled by mutableStateOf(true)

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    fun openNewTab(
        initialInput: String = DEFAULT_HOME_URL,
        select: Boolean = true
    ): BrowserTab {
        val targetUrl = normalizeUrlOrSearch(initialInput)
        val webView = createConfiguredWebView()
        val tab = BrowserTab(webView = webView, initialUrl = targetUrl)
        attachClients(tab)
        tabs.add(tab)
        if (select || activeTabId == null) {
            activeTabId = tab.id
        }
        webView.loadUrl(targetUrl)
        return tab
    }

    fun selectTab(tabId: String) {
        if (tabs.any { it.id == tabId }) {
            activeTabId = tabId
        }
    }

    fun loadUrlInActiveTab(input: String) {
        val tab = activeTab ?: openNewTab(input)
        val normalized = normalizeUrlOrSearch(input)
        tab.url = normalized
        tab.webView.loadUrl(normalized)
    }

    fun toggleDesktopModeForActiveTab() {
        val tab = activeTab ?: return
        val nextMode = !tab.desktopMode
        tab.desktopMode = nextMode
        tab.webView.settings.apply {
            userAgentString = if (nextMode) DESKTOP_USER_AGENT else null
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        tab.webView.reload()
    }

    /**
     * Libera completamente el WebView para evitar fugas de memoria RAM al cerrar la pestana.
     */
    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        val tab = tabs.removeAt(index)
        releaseWebView(tab.webView)

        if (tabs.isEmpty()) {
            openNewTab(DEFAULT_HOME_URL, select = true)
        } else if (activeTabId == tabId) {
            val nextIndex = index.coerceAtMost(tabs.lastIndex)
            activeTabId = tabs[nextIndex].id
        }
    }

    fun destroyAll() {
        tabs.forEach { releaseWebView(it.webView) }
        tabs.clear()
        activeTabId = null
    }

    private fun releaseWebView(webView: WebView) {
        webView.stopLoading()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createConfiguredWebView(): WebView {
        return WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                setSupportMultipleWindows(false)
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                mediaPlaybackRequiresUserGesture = true
            }
        }
    }

    private fun attachClients(tab: BrowserTab) {
        tab.webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val requestUrl = request?.url?.toString()
                if (adBlockerEnabled && AdBlocker.isBlocked(requestUrl)) {
                    view?.post { tab.blockedAdsCount++ }
                    return AdBlocker.emptyResponse()
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: return false
                if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "data" || scheme == "blob") {
                    return false
                }
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (!url.isNullOrBlank()) {
                    tab.url = url
                }
                tab.isLoading = true
                tab.progress = 0.1f
                tab.blockedAdsCount = 0
                tab.canGoBack = view?.canGoBack() == true
                tab.canGoForward = view?.canGoForward() == true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank()) {
                    tab.url = url
                }
                tab.isLoading = false
                tab.progress = 1f
                tab.canGoBack = view?.canGoBack() == true
                tab.canGoForward = view?.canGoForward() == true
                val pageTitle = view?.title?.trim()
                tab.title = if (!pageTitle.isNullOrEmpty()) {
                    pageTitle
                } else {
                    Uri.parse(tab.url).host ?: tab.url
                }
            }
        }

        tab.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                tab.progress = newProgress / 100f
                tab.isLoading = newProgress < 100
                tab.canGoBack = view?.canGoBack() == true
                tab.canGoForward = view?.canGoForward() == true
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    tab.title = title
                }
            }
        }

        tab.webView.setDownloadListener(
            DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                if (!url.isNullOrBlank()) {
                    onDownloadRequested(
                        PendingDownload(
                            url = url,
                            userAgent = userAgent.orEmpty(),
                            contentDisposition = contentDisposition.orEmpty(),
                            mimeType = mimeType.orEmpty()
                        )
                    )
                }
            }
        )
    }

    companion object {
        const val DEFAULT_HOME_URL = "https://duckduckgo.com"
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

        fun normalizeUrlOrSearch(rawInput: String): String {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) return DEFAULT_HOME_URL
            val lower = trimmed.lowercase()
            if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("about:")) {
                return trimmed
            }
            val looksLikeHost = !trimmed.contains(' ') &&
                (trimmed.contains('.') || lower.startsWith("localhost"))
            return if (looksLikeHost) {
                "https://$trimmed"
            } else {
                "https://duckduckgo.com/?q=${Uri.encode(trimmed)}"
            }
        }
    }
}
