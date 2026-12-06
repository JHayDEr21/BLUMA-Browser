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
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebViewDatabase
import android.widget.Toast
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.frostbrowser.app.R
import com.frostbrowser.app.adblock.UBOLiteEngine
import com.frostbrowser.app.adblock.YouTubeAdShield
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.StartPageMode
import com.frostbrowser.app.settings.TabCloseFocusMode
import org.json.JSONObject

data class PendingDownload(
    val url: String,
    val userAgent: String,
    val contentDisposition: String,
    val mimeType: String
)

@Immutable
data class PendingDownloadPrompt(
    val download: PendingDownload,
    val suggestedFileName: String,
    val resolvedInfo: ResolvedDownloadInfo? = null
)

data class WebPermissionPrompt(
    val origin: String,
    val request: PermissionRequest
)

data class GeolocationPrompt(
    val origin: String,
    val callback: GeolocationPermissions.Callback
)

@Immutable
data class TextSelectionInfo(
    val text: String,
    val topDp: Float,
    val centerXFraction: Float
)

@Immutable
data class LongPressContextTarget(
    val linkUrl: String?,
    val imageUrl: String?
)

@Immutable
data class ClosedTabSnapshot(
    val url: String,
    val title: String,
    val isPrivate: Boolean
)

@Stable
class TabManager(
    private val context: Context,
    val settings: BrowserSettingsStore,
    val dataStore: BrowserDataStore,
    val localeManager: LocaleManager,
    private val onDownloadRequested: (PendingDownload) -> Unit,
    private val onWebScrollDelta: (tab: BrowserTab, dy: Int, scrollY: Int) -> Unit,
    private val onPullProgress: (fraction: Float) -> Unit,
    private val onPullRelease: (triggered: Boolean) -> Unit,
    private val onWebPermissionRequest: (WebPermissionPrompt) -> Unit,
    private val onGeolocationPermissionRequest: (GeolocationPrompt) -> Unit,
    private val onSelectionChanged: (tab: BrowserTab, active: Boolean) -> Unit,
    private val onLongPressContext: (LongPressContextTarget) -> Unit
) {
    val tabs = mutableStateListOf<BrowserTab>()
    var activeTabId by mutableStateOf<String?>(null)
    var lastClosedTab by mutableStateOf<ClosedTabSnapshot?>(null)
        private set

    private val accessOrder = mutableListOf<String>()

    init {
        UBOLiteEngine.initialize(context)
    }

    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    fun defaultStartUrl(): String = when (settings.startPageMode) {
        StartPageMode.FROST_HOME -> FROST_HOME_URL
        StartPageMode.CUSTOM_URL -> normalizeUrlOrSearch(settings.customHomeUrl)
    }

    fun restoreSessionOrOpenDefault(externalTarget: String?) {
        if (!externalTarget.isNullOrBlank()) {
            openNewTab(externalTarget, select = true)
            return
        }
        val restored = settings.loadSavedTabsSession()
        if (restored != null) {
            val (urls, activeIdx) = restored
            urls.forEachIndexed { idx, url ->
                openNewTab(initialInput = url, select = idx == activeIdx)
            }
        } else {
            openNewTab(select = true)
        }
    }

    fun persistSession() {
        val normalTabs = tabs.filter { !it.isPrivate }
        if (normalTabs.isEmpty()) {
            settings.saveOpenTabsSession(emptyList(), 0)
            return
        }
        val urls = normalTabs.map { it.url }
        val activeIdx = normalTabs.indexOfFirst { it.id == activeTabId }.coerceAtLeast(0)
        settings.saveOpenTabsSession(urls, activeIdx)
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
            setActiveTabInternal(tab.id)
        }
        if (targetUrl != FROST_HOME_URL) {
            loadWithHeaders(tab.webView, targetUrl)
        } else {
            tab.title = if (isPrivate) {
                localeManager.resolve("home_private_title", R.string.home_private_title)
            } else {
                localeManager.resolve("home_title", R.string.home_title)
            }
        }
        persistSession()
        return tab
    }

    fun selectTab(tabId: String) {
        if (tabs.any { it.id == tabId }) {
            setActiveTabInternal(tabId)
            persistSession()
        }
    }

    private fun setActiveTabInternal(tabId: String) {
        tabs.firstOrNull { it.id == activeTabId }?.let { prev ->
            prev.lastAccessedAtMs = System.currentTimeMillis()
        }
        activeTabId = tabId
        accessOrder.remove(tabId)
        accessOrder.add(tabId)
        val selected = tabs.firstOrNull { it.id == tabId } ?: return
        selected.lastAccessedAtMs = System.currentTimeMillis()
        if (selected.isSuspended) {
            val restoreUrl = selected.suspendedUrl ?: selected.url
            selected.isSuspended = false
            selected.pendingRestoreScrollY = selected.suspendedScrollY
            selected.suspendedUrl = null
            if (restoreUrl != FROST_HOME_URL) {
                loadWithHeaders(selected.webView, restoreUrl)
            }
        }
    }

    fun suspendIdleTabsIfNeeded(idleMs: Long = 360_000L) {
        if (tabs.size < 3) return
        val now = System.currentTimeMillis()
        tabs.forEach { tab ->
            if (tab.id != activeTabId &&
                !tab.isSuspended &&
                tab.url != FROST_HOME_URL &&
                !tab.isLoading &&
                now - tab.lastAccessedAtMs >= idleMs
            ) {
                tab.suspendedUrl = tab.url
                tab.suspendedScrollY = tab.currentScrollY
                tab.isSuspended = true
                tab.webView.stopLoading()
                tab.webView.loadUrl("about:blank")
            }
        }
    }

    fun switchRelativeTab(offset: Int): Boolean {
        if (tabs.size <= 1) return false
        val currentIndex = tabs.indexOfFirst { it.id == activeTabId }.coerceAtLeast(0)
        val nextIndex = (currentIndex + offset).mod(tabs.size)
        if (nextIndex == currentIndex) return false
        setActiveTabInternal(tabs[nextIndex].id)
        persistSession()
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
        tab.isSuspended = false
        tab.suspendedUrl = null
        tab.suspendedScrollY = 0
        tab.pendingRestoreScrollY = 0
        tab.lastAccessedAtMs = System.currentTimeMillis()
        tab.currentScrollY = 0
        tab.chameleonTopColor = null
        tab.pageErrorMessage = null
        loadWithHeaders(tab.webView, normalized)
        persistSession()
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
        tab.isSuspended = false
        tab.suspendedUrl = null
        tab.suspendedScrollY = 0
        tab.pendingRestoreScrollY = 0
        tab.lastAccessedAtMs = System.currentTimeMillis()
        tab.url = FROST_HOME_URL
        tab.currentScrollY = 0
        tab.chameleonTopColor = null
        tab.pageErrorMessage = null
        tab.title = if (tab.isPrivate) {
            localeManager.resolve("home_private_title", R.string.home_private_title)
        } else {
            localeManager.resolve("home_title", R.string.home_title)
        }
        tab.canGoBack = false
        tab.canGoForward = tab.webView.url != null && tab.webView.url != "about:blank"
        persistSession()
    }

    fun toggleDesktopModeForActiveTab() {
        val tab = activeTab ?: return
        tab.desktopMode = !tab.desktopMode
        applySettingsToTab(tab)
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
            loadsImagesAutomatically = !settings.blockImagesMode
            javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
            setSupportMultipleWindows(settings.blockPopups)
            userAgentString = settings.effectiveUserAgent(tab.desktopMode)
            useWideViewPort = true
            loadWithOverviewMode = true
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

    fun querySelectionInfo(tab: BrowserTab, onResult: (TextSelectionInfo?) -> Unit) {
        tab.webView.evaluateJavascript(SELECTION_BOUNDS_JS) { raw ->
            val parsed = runCatching {
                val clean = raw?.takeIf { it != "null" && it.isNotBlank() } ?: return@runCatching null
                val jsonString = if (clean.startsWith("\"")) JSONObject("{\"v\":$clean}").getString("v") else clean
                val obj = JSONObject(jsonString)
                val text = obj.optString("text").trim()
                if (text.isEmpty()) return@runCatching null
                TextSelectionInfo(
                    text = text,
                    topDp = obj.optDouble("top", 120.0).toFloat(),
                    centerXFraction = obj.optDouble("cx", 0.5).toFloat().coerceIn(0.15f, 0.85f)
                )
            }.getOrNull()
            onResult(parsed)
        }
    }

    fun selectAllInActiveTab() {
        activeTab?.webView?.evaluateJavascript(
            "try{document.execCommand('selectAll');}catch(e){}",
            null
        )
    }

    fun extractReaderArticle(tab: BrowserTab, onResult: (title: String, paragraphs: List<String>) -> Unit) {
        tab.webView.evaluateJavascript(READER_EXTRACT_JS) { raw ->
            val result = runCatching {
                val clean = raw?.takeIf { it != "null" && it.isNotBlank() } ?: return@runCatching null
                val jsonString = if (clean.startsWith("\"")) JSONObject("{\"v\":$clean}").getString("v") else clean
                val obj = JSONObject(jsonString)
                val title = obj.optString("title").ifBlank { tab.title }
                val arr = obj.optJSONArray("paragraphs")
                val list = buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val p = arr.optString(i).trim()
                            if (p.isNotEmpty()) add(p)
                        }
                    }
                }
                title to list
            }.getOrNull()
            onResult(result?.first ?: tab.title, result?.second ?: emptyList())
        }
    }

    fun triggerDirectDownload(url: String, mimeTypeHint: String = "image/jpeg") {
        if (url.isBlank()) return
        onDownloadRequested(
            PendingDownload(
                url = url,
                userAgent = "Bluma/2.1.0 Android",
                contentDisposition = "",
                mimeType = mimeTypeHint
            )
        )
    }

    fun clearSiteData(url: String) {
        runCatching {
            val cm = CookieManager.getInstance()
            val origin = runCatching {
                val u = Uri.parse(url)
                "${u.scheme}://${u.host}"
            }.getOrNull()
            if (origin != null) {
                WebStorage.getInstance().deleteOrigin(origin)
            }
            cm.flush()
        }
    }

    fun clearBrowsingData() {
        runCatching {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebViewDatabase.getInstance(context).clearFormData()
            dataStore.clearHistory()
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
        accessOrder.remove(tabId)
        if (tab.url != FROST_HOME_URL || tabs.isNotEmpty()) {
            lastClosedTab = ClosedTabSnapshot(
                url = tab.url,
                title = tab.title,
                isPrivate = tab.isPrivate
            )
        }
        releaseTabResources(tab)

        if (tabs.isEmpty()) {
            openNewTab(defaultStartUrl(), select = true)
        } else if (activeTabId == tabId) {
            val nextTabId = when (settings.onCloseTabFocus) {
                TabCloseFocusMode.PREVIOUS -> tabs[(index - 1).coerceIn(0, tabs.lastIndex)].id
                TabCloseFocusMode.NEXT -> tabs[index.coerceAtMost(tabs.lastIndex)].id
                TabCloseFocusMode.LAST_ACTIVE -> {
                    accessOrder.lastOrNull { id -> tabs.any { it.id == id } }
                        ?: tabs[index.coerceAtMost(tabs.lastIndex)].id
                }
            }
            setActiveTabInternal(nextTabId)
        }
        persistSession()
    }

    fun undoCloseTab() {
        val snapshot = lastClosedTab ?: return
        lastClosedTab = null
        openNewTab(initialInput = snapshot.url, isPrivate = snapshot.isPrivate, select = true)
    }

    fun dismissUndoClose() {
        lastClosedTab = null
    }

    fun closeAllTabs() {
        val snapshot = tabs.toList()
        tabs.clear()
        accessOrder.clear()
        snapshot.forEach { releaseTabResources(it) }
        activeTabId = null
        lastClosedTab = null
        openNewTab(defaultStartUrl(), select = true)
    }

    fun destroyAll() {
        persistSession()
        if (settings.clearDataOnExit) {
            clearBrowsingData()
        }
        tabs.forEach { releaseTabResources(it) }
        tabs.clear()
        accessOrder.clear()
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
        webView.onSelectionActionModeChange = null
        webView.setOnLongClickListener(null)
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
        YouTubeAdShield.attachToWebView(tab.webView, tab, settings)

        tab.webView.onScrollDelta = { dy, scrollY ->
            tab.currentScrollY = scrollY
            onWebScrollDelta(tab, dy, scrollY)
        }

        tab.webView.onSelectionActionModeChange = { active ->
            onSelectionChanged(tab, active)
        }

        tab.webView.setOnLongClickListener { view ->
            val webView = view as? WebView ?: return@setOnLongClickListener false
            val hit = webView.hitTestResult
            when (hit.type) {
                WebView.HitTestResult.SRC_ANCHOR_TYPE,
                WebView.HitTestResult.ANCHOR_TYPE -> {
                    val url = hit.extra
                    if (!url.isNullOrBlank()) {
                        onLongPressContext(LongPressContextTarget(linkUrl = url, imageUrl = null))
                        return@setOnLongClickListener true
                    }
                }
                WebView.HitTestResult.IMAGE_TYPE -> {
                    val img = hit.extra
                    if (!img.isNullOrBlank()) {
                        onLongPressContext(LongPressContextTarget(linkUrl = null, imageUrl = img))
                        return@setOnLongClickListener true
                    }
                }
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                    val msg = webView.handler?.obtainMessage()
                    if (msg != null) {
                        webView.requestFocusNodeHref(msg)
                        val link = msg.data?.getString("url")
                        val img = msg.data?.getString("src") ?: hit.extra
                        if (!link.isNullOrBlank() || !img.isNullOrBlank()) {
                            onLongPressContext(LongPressContextTarget(linkUrl = link, imageUrl = img))
                            return@setOnLongClickListener true
                        }
                    } else if (!hit.extra.isNullOrBlank()) {
                        onLongPressContext(LongPressContextTarget(linkUrl = null, imageUrl = hit.extra))
                        return@setOnLongClickListener true
                    }
                }
            }
            false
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
                val pageHost = runCatching { Uri.parse(tab.url).host }.getOrNull()
                if (settings.adBlockerEnabled && UBOLiteEngine.isBlocked(
                        url = requestUrl,
                        pageHost = pageHost,
                        level = settings.adBlockLevel,
                        whitelist = settings.whitelistedSites
                    )
                ) {
                    view?.post {
                        tab.blockedAdsCount++
                        settings.incrementTotalBlockedCount()
                    }
                    return UBOLiteEngine.emptyResponse()
                }
                if (settings.blockImagesMode && request != null && !request.isForMainFrame && isImageRequest(request, requestUrl)) {
                    return UBOLiteEngine.emptyResponse()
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
                if (scheme == "http" || scheme == "https" || scheme == "about" ||
                    scheme == "data" || scheme == "blob" || scheme == "view-source"
                ) {
                    return false
                }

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
                            localeManager.resolve("open_link_with", R.string.open_link_with)
                        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        context.startActivity(chooser)
                    }
                }
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (url == "about:blank" || tab.isSuspended) return
                tab.isTranslating = false
                tab.isPageTranslated = false
                tab.showingOriginalTranslation = false
                tab.translatedTargetLang = ""
                if (!url.isNullOrBlank()) {
                    tab.url = url
                }
                tab.lastAccessedAtMs = System.currentTimeMillis()
                tab.isLoading = true
                tab.progress = 0.12f
                tab.blockedAdsCount = 0
                tab.pageErrorMessage = null
                tab.currentScrollY = view?.scrollY ?: 0
                onSelectionChanged(tab, false)
                syncNavFlags(tab)
                YouTubeAdShield.injectFallbackIfNeeded(view, url, settings)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (url == "about:blank" || tab.isSuspended) return
                if (!url.isNullOrBlank()) {
                    tab.url = url
                }
                tab.isLoading = false
                tab.progress = 1f
                tab.currentScrollY = view?.scrollY ?: 0
                syncNavFlags(tab)
                val restoreY = tab.pendingRestoreScrollY
                if (restoreY > 0 && view != null) {
                    tab.pendingRestoreScrollY = 0
                    view.post { view.scrollTo(0, restoreY) }
                }
                val pageTitle = view?.title?.trim()
                if (tab.url != FROST_HOME_URL) {
                    tab.title = if (!pageTitle.isNullOrEmpty() && pageTitle != "about:blank") {
                        pageTitle
                    } else {
                        Uri.parse(tab.url).host ?: tab.url
                    }
                    dataStore.recordHistory(tab.url, tab.title, tab.isPrivate)
                    persistSession()
                    detectChameleonTopColor(tab)

                    val pageHost = runCatching { Uri.parse(tab.url).host }.getOrNull()
                    if (settings.adBlockerEnabled &&
                        settings.javaScriptEnabled &&
                        !UBOLiteEngine.isSiteWhitelisted(pageHost, settings.whitelistedSites)
                    ) {
                        UBOLiteEngine.cosmeticCssScript(settings.adBlockLevel)?.let { script ->
                            view?.evaluateJavascript(script, null)
                        }
                        YouTubeAdShield.injectFallbackIfNeeded(view, tab.url, settings)
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    val code = error?.errorCode ?: WebViewClient.ERROR_UNKNOWN
                    val desc = error?.description?.toString()?.takeIf { it.isNotBlank() }
                    KiriLogger.logWebError(
                        url = request.url?.toString(),
                        code = code,
                        description = desc
                    )
                    if (code != WebViewClient.ERROR_UNKNOWN && tab.url != FROST_HOME_URL) {
                        tab.isLoading = false
                        tab.progress = 1f
                        tab.pageErrorMessage = desc ?: "Error ($code)"
                    }
                }
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                val status = errorResponse?.statusCode ?: return
                if (status >= 400 && request?.isForMainFrame == true) {
                    KiriLogger.logWebError(
                        url = request.url?.toString(),
                        code = status,
                        description = errorResponse.reasonPhrase
                    )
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
                val origin = request.origin?.host ?: request.origin?.toString() ?: tab.url
                onWebPermissionRequest(WebPermissionPrompt(origin = origin, request = request))
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                if (callback == null) return
                val cleanOrigin = origin?.let { runCatching { Uri.parse(it).host ?: it }.getOrDefault(it) } ?: tab.url
                onGeolocationPermissionRequest(GeolocationPrompt(origin = cleanOrigin, callback = callback))
            }
        }

        tab.webView.setDownloadListener(
            DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                if (url.isNullOrBlank()) return@DownloadListener
                if (url.startsWith("blob:", ignoreCase = true)) {
                    DownloadHelper.captureBlobAsDataUrl(tab.webView, url) { dataUrl ->
                        if (dataUrl.isNullOrBlank()) {
                            KiriLogger.log("DownloadHelper", "Could not capture blob download")
                            Toast.makeText(
                                context,
                                localeManager.resolve("error_generic", R.string.error_generic),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val capturedMime = dataUrl.substringAfter("data:", "")
                                .substringBefore(';')
                                .substringBefore(',')
                                .ifBlank { mimeType.orEmpty() }
                            onDownloadRequested(
                                PendingDownload(
                                    url = dataUrl,
                                    userAgent = userAgent.orEmpty(),
                                    contentDisposition = contentDisposition.orEmpty(),
                                    mimeType = capturedMime
                                )
                            )
                        }
                    }
                } else {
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
        if (tab.url == FROST_HOME_URL) return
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
        if (lower.startsWith("https://") || lower.startsWith("about:") || lower.startsWith("view-source:")) {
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

        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp", "svg", "avif", "ico", "bmp")

        private fun isImageRequest(request: WebResourceRequest, url: String?): Boolean {
            val accept = request.requestHeaders?.get("Accept") ?: ""
            if (accept.startsWith("image/") && !accept.contains("text/html")) return true
            val path = runCatching { Uri.parse(url).path?.lowercase() }.getOrNull() ?: return false
            val ext = path.substringAfterLast('.', "")
            return ext in IMAGE_EXTENSIONS
        }

        private val SELECTION_BOUNDS_JS = """
            (function() {
              try {
                var sel = window.getSelection();
                if (!sel || sel.rangeCount === 0) return null;
                var txt = sel.toString().trim();
                if (!txt) return null;
                var rect = sel.getRangeAt(0).getBoundingClientRect();
                var w = window.innerWidth || 1;
                return JSON.stringify({
                  text: txt,
                  top: rect.top,
                  cx: (rect.left + rect.right) / (2 * w)
                });
              } catch (e) { return null; }
            })();
        """.trimIndent()

        private val READER_EXTRACT_JS = """
            (function() {
              try {
                var title = document.title || '';
                var root = document.querySelector('article') || document.querySelector('main') || document.body;
                var nodes = root ? root.querySelectorAll('h1, h2, h3, p, blockquote, li') : [];
                var out = [];
                var seen = {};
                for (var i = 0; i < nodes.length && out.length < 180; i++) {
                  var t = (nodes[i].innerText || '').trim();
                  if (t.length >= 25 && !seen[t]) {
                    seen[t] = true;
                    out.push(t);
                  }
                }
                return JSON.stringify({ title: title, paragraphs: out });
              } catch (e) { return null; }
            })();
        """.trimIndent()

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
                if (htmlBg && htmlBg !== 'transparent' && htmlBg !== 'rgba(0, 0, 0, 0)') return htmlBg;
                return '';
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
