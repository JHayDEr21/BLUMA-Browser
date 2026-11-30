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
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebViewDatabase
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.frostbrowser.app.adblock.AdBlocker
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.StartPageMode

data class PendingDownload(
    val url: String,
    val userAgent: String,
    val contentDisposition: String,
    val mimeType: String
)

/**
 * Gestor multi-pestana en memoria con soporte de Inicio Frost, pestanas privadas,
 * configuracion dinamica de WebView y liberacion completa de RAM al cerrar.
 */
@Stable
class TabManager(
    private val context: Context,
    val settings: BrowserSettingsStore,
    private val onDownloadRequested: (PendingDownload) -> Unit,
    private val onWebScrollDelta: (dy: Int, scrollY: Int) -> Unit
) {
    val tabs = mutableStateListOf<BrowserTab>()
    var activeTabId by mutableStateOf<String?>(null)

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    fun defaultStartUrl(): String = when (settings.startPageMode) {
        StartPageMode.FROST_HOME -> FROST_HOME_URL
        StartPageMode.CUSTOM_URL -> normalizeUrlOrSearch(settings.customHomeUrl)
    }

    fun openNewTab(
        initialInput: String? = null,
        isPrivate: Boolean = false,
        select: Boolean = true
    ): BrowserTab {
        val raw = initialInput ?: defaultStartUrl()
        val targetUrl = if (raw == FROST_HOME_URL) FROST_HOME_URL else normalizeUrlOrSearch(raw)
        val webView = createConfiguredWebView()
        val tab = BrowserTab(
            webView = webView,
            initialUrl = targetUrl,
            isPrivate = isPrivate
        )
        attachClients(tab)
        applySettingsToTab(tab)
        tabs.add(tab)
        if (select || activeTabId == null) {
            activeTabId = tab.id
        }
        if (targetUrl != FROST_HOME_URL) {
            loadWithHeaders(tab.webView, targetUrl)
        } else {
            tab.title = if (isPrivate) "Pestaña privada" else "Inicio Frost"
        }
        return tab
    }

    fun selectTab(tabId: String) {
        if (tabs.any { it.id == tabId }) {
            activeTabId = tabId
        }
    }

    fun captureAllPreviews() {
        activeTab?.captureLightweightPreview()
    }

    fun loadUrlInActiveTab(input: String) {
        val trimmed = input.trim()
        val tab = activeTab ?: openNewTab(trimmed)
        if (trimmed.equals(FROST_HOME_URL, ignoreCase = true)) {
            goToFrostHome(tab)
            return
        }
        val normalized = normalizeUrlOrSearch(trimmed)
        tab.url = normalized
        loadWithHeaders(tab.webView, normalized)
    }

    fun goBackInActiveTab(): Boolean {
        val tab = activeTab ?: return false
        if (tab.url == FROST_HOME_URL) return false

        if (tab.webView.canGoBack()) {
            tab.webView.goBack()
            return true
        }
        if (tab.startedOnFrostHome) {
            goToFrostHome(tab)
            return true
        }
        return false
    }

    fun goForwardInActiveTab() {
        val tab = activeTab ?: return
        if (tab.url == FROST_HOME_URL && tab.webView.url != null && tab.webView.url != "about:blank") {
            tab.url = tab.webView.url ?: FROST_HOME_URL
            tab.title = tab.webView.title?.takeIf { it.isNotBlank() } ?: tab.url
            syncNavFlags(tab)
        } else if (tab.webView.canGoForward()) {
            tab.webView.goForward()
        }
    }

    private fun goToFrostHome(tab: BrowserTab) {
        tab.webView.stopLoading()
        tab.isLoading = false
        tab.progress = 1f
        tab.url = FROST_HOME_URL
        tab.title = if (tab.isPrivate) "Pestaña privada" else "Inicio Frost"
        tab.canGoBack = false
        tab.canGoForward = tab.webView.url != null && tab.webView.url != "about:blank"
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
        if (tab.url != FROST_HOME_URL) {
            tab.webView.reload()
        }
    }

    fun applySettingsToAllTabs() {
        tabs.forEach { applySettingsToTab(it) }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applySettingsToTab(tab: BrowserTab) {
        val webView = tab.webView
        CookieManager.getInstance().setAcceptThirdPartyCookies(
            webView,
            !settings.blockThirdPartyCookies && !tab.isPrivate
        )
        webView.settings.apply {
            javaScriptEnabled = settings.javaScriptEnabled
            textZoom = settings.webTextZoom
            javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
            setSupportMultipleWindows(settings.blockPopups)
            if (tab.isPrivate) {
                cacheMode = WebSettings.LOAD_NO_CACHE
            }
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(
                webView.settings,
                settings.webDarkeningEnabled
            )
        }
    }

    fun findInActivePage(query: String) {
        val tab = activeTab ?: return
        if (query.isBlank()) {
            clearFindInActivePage()
            return
        }
        tab.webView.findAllAsync(query)
    }

    fun findNextInActivePage(forward: Boolean) {
        activeTab?.webView?.findNext(forward)
    }

    fun clearFindInActivePage() {
        val tab = activeTab ?: return
        tab.webView.clearMatches()
        tab.findActiveMatch = 0
        tab.findTotalMatches = 0
    }

    fun clearBrowsingData() {
        runCatching {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebViewDatabase.getInstance(context).clearFormData()
            tabs.forEach { tab ->
                tab.webView.clearCache(true)
                tab.webView.clearHistory()
                tab.webView.clearFormData()
                tab.canGoBack = false
                tab.canGoForward = false
            }
        }
    }

    /**
     * Libera completamente el WebView y su miniatura para evitar fugas de memoria RAM.
     */
    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        val tab = tabs.removeAt(index)
        releaseTabResources(tab)

        if (tabs.isEmpty()) {
            openNewTab(defaultStartUrl(), select = true)
        } else if (activeTabId == tabId) {
            val nextIndex = index.coerceAtMost(tabs.lastIndex)
            activeTabId = tabs[nextIndex].id
        }
    }

    fun closeAllTabs() {
        val snapshot = tabs.toList()
        tabs.clear()
        snapshot.forEach { releaseTabResources(it) }
        activeTabId = null
        openNewTab(defaultStartUrl(), select = true)
    }

    fun destroyAll() {
        if (settings.clearDataOnExit) {
            clearBrowsingData()
        }
        tabs.forEach { releaseTabResources(it) }
        tabs.clear()
        activeTabId = null
    }

    private fun releaseTabResources(tab: BrowserTab) {
        tab.recyclePreview()
        val webView = tab.webView
        if (tab.isPrivate) {
            runCatching {
                webView.clearCache(false)
                webView.clearHistory()
                webView.clearFormData()
            }
        }
        webView.onScrollDelta = null
        webView.stopLoading()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createConfiguredWebView(): ObservableWebView {
        return ObservableWebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
            CookieManager.getInstance().setAcceptCookie(true)
            onScrollDelta = onWebScrollDelta

            settings.apply {
                javaScriptEnabled = this@TabManager.settings.javaScriptEnabled
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                mediaPlaybackRequiresUserGesture = true
            }
        }
    }

    private fun attachClients(tab: BrowserTab) {
        tab.webView.setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            tab.findTotalMatches = numberOfMatches
            tab.findActiveMatch = if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0
        }

        tab.webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val requestUrl = request?.url?.toString()
                if (settings.adBlockerEnabled && AdBlocker.isBlocked(requestUrl)) {
                    view?.post {
                        tab.blockedAdsCount++
                        settings.incrementTotalBlockedCount()
                    }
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
                if (scheme == "http" && settings.httpsOnlyMode && !isLocalHost(uri.host)) {
                    val upgraded = uri.buildUpon().scheme("https").build().toString()
                    loadWithHeaders(tab.webView, upgraded)
                    return true
                }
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
                if (!url.isNullOrBlank() && url != "about:blank") {
                    tab.url = url
                }
                tab.isLoading = true
                tab.progress = 0.12f
                tab.blockedAdsCount = 0
                syncNavFlags(tab)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank() && url != "about:blank") {
                    tab.url = url
                }
                tab.isLoading = false
                tab.progress = 1f
                syncNavFlags(tab)
                val pageTitle = view?.title?.trim()
                if (tab.url != FROST_HOME_URL) {
                    tab.title = if (!pageTitle.isNullOrEmpty() && pageTitle != "about:blank") {
                        pageTitle
                    } else {
                        Uri.parse(tab.url).host ?: tab.url
                    }
                }
            }
        }

        tab.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                tab.progress = newProgress / 100f
                tab.isLoading = newProgress < 100
                syncNavFlags(tab)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank() && title != "about:blank" && tab.url != FROST_HOME_URL) {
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

    private fun syncNavFlags(tab: BrowserTab) {
        tab.canGoBack = tab.url != FROST_HOME_URL &&
            (tab.webView.canGoBack() || tab.startedOnFrostHome)
        tab.canGoForward = if (tab.url == FROST_HOME_URL) {
            tab.webView.url != null && tab.webView.url != "about:blank"
        } else {
            tab.webView.canGoForward()
        }
    }

    private fun loadWithHeaders(webView: WebView, url: String) {
        if (settings.sendDoNotTrack) {
            webView.loadUrl(url, mapOf("DNT" to "1"))
        } else {
            webView.loadUrl(url)
        }
    }

    fun normalizeUrlOrSearch(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return defaultStartUrl()
        val lower = trimmed.lowercase()
        if (lower == FROST_HOME_URL) return FROST_HOME_URL
        if (lower.startsWith("https://") || lower.startsWith("about:")) {
            return trimmed
        }
        if (lower.startsWith("http://")) {
            val host = runCatching { Uri.parse(trimmed).host }.getOrNull()
            return if (settings.httpsOnlyMode && !isLocalHost(host)) {
                "https://" + trimmed.substring(7)
            } else {
                trimmed
            }
        }
        val looksLikeHost = !trimmed.contains(' ') &&
            (trimmed.contains('.') || lower.startsWith("localhost"))
        return if (looksLikeHost) {
            val host = trimmed.substringBefore('/')
            val scheme = if (!settings.httpsOnlyMode && isLocalHost(host)) "http" else "https"
            "$scheme://$trimmed"
        } else {
            settings.searchEngine.searchUrlTemplate.replace("%s", Uri.encode(trimmed))
        }
    }

    companion object {
        const val FROST_HOME_URL = "frost://home"
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

        private fun isLocalHost(host: String?): Boolean {
            if (host.isNullOrBlank()) return false
            val h = host.lowercase()
            return h == "localhost" ||
                h == "127.0.0.1" ||
                h.startsWith("192.168.") ||
                h.startsWith("10.")
        }
    }
}
