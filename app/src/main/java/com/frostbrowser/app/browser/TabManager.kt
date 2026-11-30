package com.frostbrowser.app.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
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
import androidx.compose.ui.graphics.Color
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

data class WebPermissionPrompt(
    val origin: String,
    val request: PermissionRequest
)

data class GeolocationPrompt(
    val origin: String,
    val callback: GeolocationPermissions.Callback
)

/**
 * Gestor multi-pestaña en memoria de Kiri con esquemas externos, permisos web,
 * muestreo camaleónico superior y liberación completa de RAM.
 */
@Stable
class TabManager(
    private val context: Context,
    val settings: BrowserSettingsStore,
    private val onDownloadRequested: (PendingDownload) -> Unit,
    private val onWebScrollDelta: (tab: BrowserTab, dy: Int, scrollY: Int) -> Unit,
    private val onPullProgress: (fraction: Float) -> Unit,
    private val onPullRelease: (triggered: Boolean) -> Unit,
    private val onWebPermissionRequest: (WebPermissionPrompt) -> Unit,
    private val onGeolocationPermissionRequest: (GeolocationPrompt) -> Unit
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
            tab.title = if (isPrivate) "Pestaña privada" else "Inicio Kiri"
        }
        return tab
    }

    fun selectTab(tabId: String) {
        if (tabs.any { it.id == tabId }) {
            activeTabId = tabId
        }
    }

    fun switchRelativeTab(offset: Int): Boolean {
        if (tabs.size <= 1) return false
        val currentIndex = tabs.indexOfFirst { it.id == activeTabId }.coerceAtLeast(0)
        val nextIndex = (currentIndex + offset).mod(tabs.size)
        if (nextIndex == currentIndex) return false
        activeTabId = tabs[nextIndex].id
        return true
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
        tab.currentScrollY = 0
        tab.chameleonTopColor = null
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
        tab.currentScrollY = 0
        tab.chameleonTopColor = null
        tab.title = if (tab.isPrivate) "Pestaña privada" else "Inicio Kiri"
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
        webView.pullToRefreshEnabled = settings.pullToRefreshEnabled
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
        webView.onPullProgress = null
        webView.onPullRelease = null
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
            pullToRefreshEnabled = this@TabManager.settings.pullToRefreshEnabled
            onPullProgress = this@TabManager.onPullProgress
            onPullRelease = this@TabManager.onPullRelease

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
                setGeolocationEnabled(true)
            }
        }
    }

    private fun attachClients(tab: BrowserTab) {
        tab.webView.onScrollDelta = { dy, scrollY ->
            tab.currentScrollY = scrollY
            onWebScrollDelta(tab, dy, scrollY)
        }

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
                val urlString = uri.toString()
                val scheme = uri.scheme?.lowercase() ?: return false

                if (scheme == "http" && settings.httpsOnlyMode && !isLocalHost(uri.host)) {
                    val upgraded = uri.buildUpon().scheme("https").build().toString()
                    loadWithHeaders(tab.webView, upgraded)
                    return true
                }
                if (scheme == "http" || scheme == "https" || scheme == "about" || scheme == "data" || scheme == "blob") {
                    return false
                }

                // Manejo de intent:// y esquemas externos (tel:, mailto:, market:, whatsapp:, etc.)
                if (scheme == "intent") {
                    runCatching {
                        val parsedIntent = Intent.parseUri(urlString, Intent.URI_INTENT_SCHEME).apply {
                            addCategory(Intent.CATEGORY_BROWSABLE)
                            component = null
                            selector = null
                        }
                        if (parsedIntent.resolveActivity(context.packageManager) != null) {
                            parsedIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(parsedIntent)
                        } else {
                            val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")
                            if (!fallbackUrl.isNullOrBlank()) {
                                loadWithHeaders(tab.webView, fallbackUrl)
                            }
                        }
                    }
                    return true
                }

                runCatching {
                    val externalIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(externalIntent)
                }.onFailure {
                    runCatching {
                        val chooser = Intent.createChooser(
                            Intent(Intent.ACTION_VIEW, uri),
                            "Abrir enlace con"
                        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        context.startActivity(chooser)
                    }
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
                tab.currentScrollY = view?.scrollY ?: 0
                syncNavFlags(tab)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank() && url != "about:blank") {
                    tab.url = url
                }
                tab.isLoading = false
                tab.progress = 1f
                tab.currentScrollY = view?.scrollY ?: 0
                syncNavFlags(tab)
                val pageTitle = view?.title?.trim()
                if (tab.url != FROST_HOME_URL) {
                    tab.title = if (!pageTitle.isNullOrEmpty() && pageTitle != "about:blank") {
                        pageTitle
                    } else {
                        Uri.parse(tab.url).host ?: tab.url
                    }
                    detectChameleonTopColor(tab)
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

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val origin = request.origin?.host ?: request.origin?.toString() ?: "este sitio"
                onWebPermissionRequest(WebPermissionPrompt(origin = origin, request = request))
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                if (callback == null) return
                val cleanOrigin = origin?.let { runCatching { Uri.parse(it).host ?: it }.getOrDefault(it) } ?: "este sitio"
                onGeolocationPermissionRequest(GeolocationPrompt(origin = cleanOrigin, callback = callback))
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

    fun detectChameleonTopColor(tab: BrowserTab) {
        if (!settings.chameleonTopBarEnabled || tab.url == FROST_HOME_URL) return
        if (settings.javaScriptEnabled) {
            tab.webView.evaluateJavascript(CHAMELEON_JS) { result ->
                val cleaned = result?.trim('"')?.takeIf { it.isNotBlank() && it != "null" }
                val parsed = cleaned?.let(::parseCssColor)
                tab.chameleonTopColor = parsed ?: tab.sampleTopEdgePixelColor()
            }
        } else {
            tab.chameleonTopColor = tab.sampleTopEdgePixelColor()
        }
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

        private val CHAMELEON_JS = """
            (function() {
              try {
                var m = document.querySelector('meta[name="theme-color"]');
                if (m && m.content) return m.content.trim();
                var el = document.elementFromPoint(Math.floor(window.innerWidth / 2), 4);
                while (el) {
                  var bg = getComputedStyle(el).backgroundColor;
                  if (bg && bg !== 'transparent' && bg !== 'rgba(0, 0, 0, 0)') {
                    return bg;
                  }
                  el = el.parentElement;
                }
                var bodyBg = document.body ? getComputedStyle(document.body).backgroundColor : '';
                if (bodyBg && bodyBg !== 'transparent' && bodyBg !== 'rgba(0, 0, 0, 0)') return bodyBg;
                var htmlBg = document.documentElement ? getComputedStyle(document.documentElement).backgroundColor : '';
                return htmlBg || '';
              } catch (e) { return ''; }
            })();
        """.trimIndent()

        private fun parseCssColor(raw: String): Color? {
            val text = raw.trim().lowercase()
            if (text.startsWith("#")) {
                return runCatching {
                    val hex = text.removePrefix("#")
                    when (hex.length) {
                        3 -> {
                            val r = hex[0].toString().repeat(2).toInt(16)
                            val g = hex[1].toString().repeat(2).toInt(16)
                            val b = hex[2].toString().repeat(2).toInt(16)
                            Color(r, g, b)
                        }
                        6 -> Color((0xFF000000L or hex.toLong(16)).toInt())
                        8 -> {
                            val r = hex.substring(0, 2).toInt(16)
                            val g = hex.substring(2, 4).toInt(16)
                            val b = hex.substring(4, 6).toInt(16)
                            val a = hex.substring(6, 8).toInt(16)
                            if (a < 32) null else Color(r, g, b, a)
                        }
                        else -> null
                    }
                }.getOrNull()
            }
            if (text.startsWith("rgb")) {
                val inner = text.substringAfter("(").substringBefore(")")
                val parts = inner.split(",").map { it.trim() }
                if (parts.size >= 3) {
                    val r = parts[0].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val g = parts[1].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val b = parts[2].toFloatOrNull()?.toInt()?.coerceIn(0, 255) ?: return null
                    val a = parts.getOrNull(3)?.toFloatOrNull() ?: 1f
                    if (a < 0.15f) return null
                    return Color(r, g, b)
                }
            }
            return null
        }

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
