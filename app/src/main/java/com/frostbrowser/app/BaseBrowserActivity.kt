package com.frostbrowser.app

import android.Manifest
import android.app.DownloadManager
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import android.webkit.PermissionRequest
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.frostbrowser.app.browser.BrowserDataStore
import com.frostbrowser.app.browser.BrowserTab
import com.frostbrowser.app.browser.DownloadHelper
import com.frostbrowser.app.browser.FormResubmissionPrompt
import com.frostbrowser.app.browser.GeolocationPrompt
import com.frostbrowser.app.browser.HttpAuthPrompt
import com.frostbrowser.app.browser.IncognitoCleaner
import com.frostbrowser.app.browser.LongPressContextTarget
import com.frostbrowser.app.browser.PendingDownload
import com.frostbrowser.app.browser.PendingDownloadPrompt
import com.frostbrowser.app.browser.ResolvedDownloadInfo
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.browser.TextSelectionInfo
import com.frostbrowser.app.browser.WebPermissionPrompt
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.i18n.LocalLocaleManager
import com.frostbrowser.app.i18n.LocaleManager
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.BrowserScreen
import com.frostbrowser.app.ui.onboarding.OnboardingScreen
import com.frostbrowser.app.ui.theme.FrostBrowserTheme
import com.frostbrowser.app.ui.theme.LocalThemePackManager
import com.frostbrowser.app.ui.theme.ThemePackManager
import com.frostbrowser.app.ui.theme.resolveDarkTheme
import com.frostbrowser.app.update.AppUpdater
import kotlinx.coroutines.launch
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
open class BaseBrowserActivity(
    protected open val isIncognitoProcess: Boolean = false
) : ComponentActivity() {

    protected lateinit var settingsStore: BrowserSettingsStore
    protected lateinit var dataStore: BrowserDataStore
    protected lateinit var tabManager: TabManager
    protected lateinit var localeManager: LocaleManager
    protected lateinit var themePackManager: ThemePackManager

    private var deferredDownload: PendingDownload? = null
    private var isScrolledCompact by mutableStateOf(false)
    private var isPullRefreshing by mutableStateOf(false)
    private var pullSnapTarget by mutableFloatStateOf(0f)
    private var isPullDragging by mutableStateOf(false)
    private var accumulatedScrollDy = 0
    private var hasCleanedIncognito = false

    private var activeWebPermissionPrompt by mutableStateOf<WebPermissionPrompt?>(null)
    private var activeGeolocationPrompt by mutableStateOf<GeolocationPrompt?>(null)
    private var activeHttpAuthPrompt by mutableStateOf<HttpAuthPrompt?>(null)
    private var activeFormResubmissionPrompt by mutableStateOf<FormResubmissionPrompt?>(null)
    private var activeSelectionInfo by mutableStateOf<TextSelectionInfo?>(null)
    private var activeLongPressTarget by mutableStateOf<LongPressContextTarget?>(null)
    private var activePendingDownloadPrompt by mutableStateOf<PendingDownloadPrompt?>(null)
    private var activeCustomVideoView by mutableStateOf<View?>(null)
    private var activeCustomVideoCallback: WebChromeClient.CustomViewCallback? = null
    private var pendingAndroidPermissionAction: ((Boolean) -> Unit)? = null
    private var pendingFileChooserCallback: ValueCallback<Array<Uri>>? = null

    private val pullAnim = Animatable(0f, Float.VectorConverter)
    private val pullToRefreshState = object : PullToRefreshState {
        override val distanceFraction: Float get() = pullAnim.value
        override val isAnimating: Boolean get() = pullAnim.isRunning
        override suspend fun animateToThreshold() {
            pullAnim.animateTo(1f, spring())
        }
        override suspend fun animateToHidden() {
            pullAnim.animateTo(0f, spring())
        }
        override suspend fun snapTo(targetValue: Float) {
            pullAnim.snapTo(targetValue)
        }
    }

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = deferredDownload
        deferredDownload = null
        if (granted && pending != null) {
            promptOrEnqueueDownload(pending)
        } else if (!granted) {
            Toast.makeText(
                this,
                localeManager.resolve("perm_storage_denied", R.string.perm_storage_denied),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val webRuntimePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allGranted = grants.values.isNotEmpty() && grants.values.all { it }
        val action = pendingAndroidPermissionAction
        pendingAndroidPermissionAction = null
        action?.invoke(allGranted)
    }

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val callback = pendingFileChooserCallback
        pendingFileChooserCallback = null
        val result = if (uris.isNullOrEmpty()) null else uris.toTypedArray()
        runCatching { callback?.onReceiveValue(result) }
    }

    protected open fun prepareProcessWebStorage() {
        if (isIncognitoProcess || BlumaApplication.isIncognitoProcess(this)) {
            BlumaApplication.ensureIncognitoWebViewSuffix()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prepareProcessWebStorage()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsStore = BrowserSettingsStore(this)
        KiriLogger.init(this, settingsStore.developerMode)
        dataStore = BrowserDataStore(this)
        localeManager = LocaleManager(this)
        themePackManager = ThemePackManager(this)
        tabManager = TabManager(
            context = this,
            settings = settingsStore,
            dataStore = dataStore,
            localeManager = localeManager,
            isIncognitoProcess = isIncognitoProcess,
            onIncognitoSessionEnded = ::endIncognitoSession,
            onDownloadRequested = ::handleDownload,
            onWebScrollDelta = ::handleWebScrollDelta,
            onPullProgress = { fraction ->
                isPullDragging = true
                pullSnapTarget = fraction
            },
            onPullRelease = { triggered ->
                isPullDragging = false
                if (triggered) {
                    isPullRefreshing = true
                    tabManager.activeTab?.webView?.reload()
                } else {
                    isPullRefreshing = false
                    pullSnapTarget = 0f
                }
            },
            onShowCustomView = { view, callback ->
                activeCustomVideoCallback?.onCustomViewHidden()
                activeCustomVideoView = view
                activeCustomVideoCallback = callback
            },
            onHideCustomView = {
                activeCustomVideoView = null
                activeCustomVideoCallback = null
            },
            onShowFileChooser = ::handleWebFileChooser,
            onWebPermissionRequest = { prompt ->
                activeWebPermissionPrompt = prompt
            },
            onWebPermissionCanceled = { request ->
                if (activeWebPermissionPrompt?.request === request) {
                    activeWebPermissionPrompt = null
                }
            },
            onGeolocationPermissionRequest = { prompt ->
                activeGeolocationPrompt = prompt
            },
            onGeolocationPermissionCanceled = {
                activeGeolocationPrompt = null
            },
            onHttpAuthRequest = { prompt ->
                activeHttpAuthPrompt = prompt
            },
            onFormResubmissionRequest = { prompt ->
                activeFormResubmissionPrompt = prompt
            },
            onSelectionChanged = { tab, active ->
                if (!active) {
                    activeSelectionInfo = null
                } else {
                    tabManager.querySelectionInfo(tab) { info ->
                        activeSelectionInfo = info
                    }
                }
            },
            onLongPressContext = { target ->
                activeLongPressTarget = target
            }
        )

        val initialInput = extractTargetFromIntent(intent)
        tabManager.restoreSessionOrOpenDefault(initialInput)

        setContent {
            val isDark = resolveDarkTheme(settingsStore.themeMode)
            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            LaunchedEffect(isPullDragging, pullSnapTarget) {
                if (isPullDragging) {
                    pullToRefreshState.snapTo(pullSnapTarget)
                } else if (!isPullRefreshing) {
                    pullToRefreshState.animateToHidden()
                }
            }

            val activeLoading = tabManager.activeTab?.isLoading == true
            var showWelcomeOnboarding by remember {
                mutableStateOf(!isIncognitoProcess && !settingsStore.hasCompletedOnboarding)
            }
            LaunchedEffect(Unit) {
                localeManager.refreshActiveLocaleIfNeeded()
                themePackManager.activateTheme(this)
                if (!isIncognitoProcess && settingsStore.autoCheckUpdates) {
                    AppUpdater.checkForUpdates(this@BaseBrowserActivity, settingsStore, silent = true)
                }
            }

            LaunchedEffect(activeLoading, isPullRefreshing) {
                if (isPullRefreshing) {
                    if (activeLoading) {
                        pullToRefreshState.animateToThreshold()
                    } else {
                        isPullRefreshing = false
                        pullSnapTarget = 0f
                        pullToRefreshState.animateToHidden()
                    }
                }
            }

            FrostBrowserTheme(
                themeMode = settingsStore.themeMode,
                accentStyle = settingsStore.blumaAccentStyle,
                colorSourceMode = settingsStore.colorSourceMode,
                customColorArgb = settingsStore.customColorArgb,
                packTokens = themePackManager.activePack,
                fontBundle = themePackManager.fontBundle,
                customFontPath = settingsStore.customFontPath
            ) {
                CompositionLocalProvider(
                    LocalLocaleManager provides localeManager,
                    LocalThemePackManager provides themePackManager
                ) {
                    if (showWelcomeOnboarding) {
                        OnboardingScreen(
                            settings = settingsStore,
                            localeManager = localeManager,
                            onFinished = {
                                settingsStore.completeOnboarding()
                                dataStore.markVersionSeen(BuildConfig.VERSION_CODE)
                                showWelcomeOnboarding = false
                            },
                            onOpenUrl = { url ->
                                settingsStore.completeOnboarding()
                                dataStore.markVersionSeen(BuildConfig.VERSION_CODE)
                                showWelcomeOnboarding = false
                                tabManager.openNewTab(url, select = true)
                            }
                        )
                    } else {
                        BrowserScreen(
                            tabManager = tabManager,
                            isScrolledCompact = isScrolledCompact,
                            pullToRefreshState = pullToRefreshState,
                            isPullRefreshing = isPullRefreshing,
                            webPermissionPrompt = activeWebPermissionPrompt,
                            geolocationPrompt = activeGeolocationPrompt,
                            httpAuthPrompt = activeHttpAuthPrompt,
                            formResubmissionPrompt = activeFormResubmissionPrompt,
                            customVideoView = activeCustomVideoView,
                            selectionInfo = activeSelectionInfo,
                            longPressTarget = activeLongPressTarget,
                            pendingDownloadPrompt = activePendingDownloadPrompt,
                            onDismissSelection = { activeSelectionInfo = null },
                            onDismissLongPress = { activeLongPressTarget = null },
                            onDismissCustomVideo = {
                                val cb = activeCustomVideoCallback
                                activeCustomVideoCallback = null
                                activeCustomVideoView = null
                                runCatching { cb?.onCustomViewHidden() }
                            },
                            onResolveHttpAuth = { user, pass ->
                                val prompt = activeHttpAuthPrompt
                                activeHttpAuthPrompt = null
                                if (prompt != null) {
                                    if (user != null && pass != null) {
                                        prompt.handler.proceed(user, pass)
                                    } else {
                                        prompt.handler.cancel()
                                    }
                                }
                            },
                            onResolveFormResubmission = { resend ->
                                val prompt = activeFormResubmissionPrompt
                                activeFormResubmissionPrompt = null
                                if (prompt != null) {
                                    if (resend) prompt.resend.sendToTarget() else prompt.dontResend.sendToTarget()
                                }
                            },
                            onConfirmDownload = { customFileName ->
                                val prompt = activePendingDownloadPrompt
                                activePendingDownloadPrompt = null
                                if (prompt != null) {
                                    enqueueDownload(
                                        prompt.download,
                                        customFileName,
                                        prompt.resolvedInfo
                                    )
                                }
                            },
                            onDismissDownloadPrompt = { activePendingDownloadPrompt = null },
                            onResolveWebPermission = { allow ->
                                val prompt = activeWebPermissionPrompt
                                activeWebPermissionPrompt = null
                                if (prompt != null) {
                                    handleWebPermissionDecision(prompt, allow)
                                }
                            },
                            onResolveGeolocation = { allow ->
                                val prompt = activeGeolocationPrompt
                                activeGeolocationPrompt = null
                                if (prompt != null) {
                                    handleGeolocationDecision(prompt, allow)
                                }
                            },
                            onExpandCompactBar = {
                                accumulatedScrollDy = 0
                                isScrolledCompact = false
                            },
                            onLaunchIncognitoTab = { initialUrl ->
                                if (isIncognitoProcess) {
                                    tabManager.openNewTab(initialInput = initialUrl, isPrivate = true, select = true)
                                } else {
                                    IncognitoActivity.launch(this@BaseBrowserActivity, initialUrl)
                                }
                            },
                            onOpenOnboarding = {
                                settingsStore.reopenOnboarding()
                                showWelcomeOnboarding = true
                            },
                            onExitApp = {
                                if (isIncognitoProcess) {
                                    endIncognitoSession()
                                } else {
                                    moveTaskToBack(true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    protected fun endIncognitoSession() {
        if (!isIncognitoProcess || hasCleanedIncognito) return
        hasCleanedIncognito = true
        val webViews = if (::tabManager.isInitialized) {
            tabManager.collectActiveWebViews()
        } else {
            emptyList()
        }
        IncognitoCleaner.wipeAll(this, webViews = webViews, killProcess = true)
    }

    private fun handleWebFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?
    ): Boolean {
        pendingFileChooserCallback?.let { stale ->
            runCatching { stale.onReceiveValue(null) }
        }
        pendingFileChooserCallback = filePathCallback

        val mimeTypes = resolveAcceptedMimeTypes(params?.acceptTypes)
        return try {
            fileChooserLauncher.launch(mimeTypes)
            true
        } catch (error: ActivityNotFoundException) {
            KiriLogger.log("FileChooser", "No document picker available", error)
            pendingFileChooserCallback = null
            runCatching { filePathCallback.onReceiveValue(null) }
            false
        }
    }

    private fun resolveAcceptedMimeTypes(rawAcceptTypes: Array<String>?): Array<String> {
        if (rawAcceptTypes.isNullOrEmpty()) return arrayOf("*/*")
        val mimeMap = MimeTypeMap.getSingleton()
        val resolved = rawAcceptTypes
            .flatMap { it.split(',') }
            .mapNotNull { entry ->
                val token = entry.trim()
                when {
                    token.isEmpty() -> null
                    token.contains('/') -> token
                    token.startsWith('.') -> mimeMap.getMimeTypeFromExtension(token.removePrefix(".").lowercase())
                    else -> mimeMap.getMimeTypeFromExtension(token.lowercase())
                }
            }
            .distinct()
        return if (resolved.isEmpty()) arrayOf("*/*") else resolved.toTypedArray()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val target = extractTargetFromIntent(intent)
        if (!target.isNullOrBlank()) {
            isScrolledCompact = false
            tabManager.openNewTab(target, isPrivate = isIncognitoProcess, select = true)
        } else if (isIncognitoProcess) {
            isScrolledCompact = false
            tabManager.openNewTab(isPrivate = true, select = true)
        }
    }

    override fun onPause() {
        super.onPause()
        if (!isIncognitoProcess) {
            tabManager.persistSession()
        }
    }

    override fun onDestroy() {
        pendingFileChooserCallback?.let { cb ->
            runCatching { cb.onReceiveValue(null) }
        }
        pendingFileChooserCallback = null
        val incognitoWebViews = if (isIncognitoProcess && ::tabManager.isInitialized) {
            tabManager.collectActiveWebViews()
        } else {
            emptyList()
        }
        if (::tabManager.isInitialized && !isIncognitoProcess) {
            tabManager.destroyAll()
        }
        super.onDestroy()
        if (isIncognitoProcess && !hasCleanedIncognito) {
            hasCleanedIncognito = true
            IncognitoCleaner.wipeAll(this, webViews = incognitoWebViews, killProcess = true)
        }
    }

    private fun extractTargetFromIntent(intent: Intent?): String? {
        if (intent == null) return null
        intent.getStringExtra(IncognitoActivity.EXTRA_INCOGNITO_URL)?.takeIf { it.isNotBlank() }?.let {
            return it
        }
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.dataString?.takeIf { it.isNotBlank() }
            Intent.ACTION_WEB_SEARCH -> intent.getStringExtra(SearchManager.QUERY)?.takeIf { it.isNotBlank() }
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.takeIf { it.isNotBlank() }
            else -> intent.dataString?.takeIf { it.isNotBlank() }
        }
    }

    private fun handleWebPermissionDecision(prompt: WebPermissionPrompt, allow: Boolean) {
        if (!allow) {
            prompt.request.deny()
            return
        }
        val needed = mutableListOf<String>()
        prompt.request.resources.forEach { res ->
            if (res == PermissionRequest.RESOURCE_VIDEO_CAPTURE) {
                needed += Manifest.permission.CAMERA
            } else if (res == PermissionRequest.RESOURCE_AUDIO_CAPTURE) {
                needed += Manifest.permission.RECORD_AUDIO
            }
        }
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            prompt.request.grant(prompt.request.resources)
        } else {
            pendingAndroidPermissionAction = { granted ->
                if (granted) prompt.request.grant(prompt.request.resources) else prompt.request.deny()
            }
            webRuntimePermissionsLauncher.launch(missing.toTypedArray())
        }
    }

    private fun handleGeolocationDecision(prompt: GeolocationPrompt, allow: Boolean) {
        if (!allow || isIncognitoProcess) {
            prompt.callback.invoke(prompt.origin, false, false)
            return
        }
        val perms = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        val hasLocation = perms.any {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
        if (hasLocation) {
            prompt.callback.invoke(prompt.origin, true, false)
        } else {
            pendingAndroidPermissionAction = { granted ->
                prompt.callback.invoke(prompt.origin, granted, false)
            }
            webRuntimePermissionsLauncher.launch(perms)
        }
    }

    private fun handleWebScrollDelta(tab: BrowserTab, dy: Int, scrollY: Int) {
        if (tab.id != tabManager.activeTabId) return
        if (activeSelectionInfo != null && kotlin.math.abs(dy) > 12) {
            activeSelectionInfo = null
        }
        val compactEnabled = !settingsStore.previewFeaturesEnabled || settingsStore.toolbarBehavior != ToolbarBehavior.FIXED
        if (!compactEnabled) {
            if (isScrolledCompact) isScrolledCompact = false
            return
        }
        if (scrollY <= 4) {
            accumulatedScrollDy = 0
            isScrolledCompact = false
            return
        }
        if ((dy > 0 && accumulatedScrollDy < 0) || (dy < 0 && accumulatedScrollDy > 0)) {
            accumulatedScrollDy = 0
        }
        accumulatedScrollDy += dy
        if (accumulatedScrollDy > 10) {
            isScrolledCompact = true
            accumulatedScrollDy = 0
        } else if (accumulatedScrollDy < -14) {
            isScrolledCompact = false
            accumulatedScrollDy = 0
        }
    }

    private fun handleDownload(download: PendingDownload) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val permission = Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                deferredDownload = download
                storagePermissionLauncher.launch(permission)
                return
            }
        }
        promptOrEnqueueDownload(download)
    }

    private fun promptOrEnqueueDownload(download: PendingDownload) {
        lifecycleScope.launch {
            val resolved = DownloadHelper.resolveSmartDownloadInfo(download)
            if (settingsStore.openDownloadsExternally && download.localBlobCachePath == null) {
                enqueueDownload(download, resolvedInfo = resolved)
            } else {
                activePendingDownloadPrompt = PendingDownloadPrompt(
                    download = download,
                    suggestedFileName = resolved.fileName,
                    resolvedInfo = resolved
                )
            }
        }
    }

    private fun enqueueDownload(
        download: PendingDownload,
        overrideFileName: String? = null,
        resolvedInfo: ResolvedDownloadInfo? = null
    ) {
        val info = resolvedInfo ?: ResolvedDownloadInfo(
            fileName = URLUtil.guessFileName(
                download.url,
                download.contentDisposition.ifBlank { null },
                download.mimeType.ifBlank { null }
            ),
            mimeType = download.mimeType
        )
        val sanitizedName = overrideFileName
            ?.trim()
            ?.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            ?.takeIf { it.isNotBlank() }
            ?: info.fileName

        if (!download.localBlobCachePath.isNullOrBlank()) {
            lifecycleScope.launch {
                val saved = try {
                    DownloadHelper.saveCachedBlobToDownloads(
                        context = this@BaseBrowserActivity,
                        cacheFilePath = download.localBlobCachePath,
                        requestedFileName = sanitizedName,
                        fallbackMime = info.mimeType
                    )
                } catch (error: IOException) {
                    KiriLogger.log("DownloadHelper", "Could not save blob download", error)
                    null
                } catch (error: SecurityException) {
                    KiriLogger.log("DownloadHelper", "Permission denied saving blob download", error)
                    null
                }
                if (saved == null) {
                    Toast.makeText(
                        this@BaseBrowserActivity,
                        localeManager.resolve("error_generic", R.string.error_generic),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    if (!isIncognitoProcess) {
                        dataStore.recordDownload(
                            url = download.url,
                            fileName = saved.fileName,
                            mimeType = saved.mimeType,
                            downloadManagerId = -1L,
                            localPath = saved.location
                        )
                    }
                    Toast.makeText(
                        this@BaseBrowserActivity,
                        localeManager.resolve("download_started", R.string.download_started, saved.fileName),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            return
        }

        if (download.url.startsWith("data:", ignoreCase = true)) {
            lifecycleScope.launch {
                val saved = try {
                    DownloadHelper.saveDataUrlToDownloads(
                        context = this@BaseBrowserActivity,
                        dataUrl = download.url,
                        requestedFileName = sanitizedName,
                        fallbackMime = info.mimeType
                    )
                } catch (error: IOException) {
                    KiriLogger.log("DownloadHelper", "Could not save data URL download", error)
                    null
                } catch (error: SecurityException) {
                    KiriLogger.log("DownloadHelper", "Permission denied saving data URL download", error)
                    null
                }
                if (saved == null) {
                    Toast.makeText(
                        this@BaseBrowserActivity,
                        localeManager.resolve("error_generic", R.string.error_generic),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    if (!isIncognitoProcess) {
                        dataStore.recordDownload(
                            url = download.url.substringBefore(','),
                            fileName = saved.fileName,
                            mimeType = saved.mimeType,
                            downloadManagerId = -1L,
                            localPath = saved.location
                        )
                    }
                    Toast.makeText(
                        this@BaseBrowserActivity,
                        localeManager.resolve("download_started", R.string.download_started, saved.fileName),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            return
        }
        if (settingsStore.openDownloadsExternally) {
            val handledExternally = runCatching {
                val extIntent = Intent(Intent.ACTION_VIEW, Uri.parse(download.url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(Intent.createChooser(extIntent, localeManager.resolve("open_link_with", R.string.open_link_with)))
                true
            }.getOrDefault(false)
            if (handledExternally) return
        }
        runCatching {
            val request = DownloadManager.Request(Uri.parse(download.url)).apply {
                setTitle(sanitizedName)
                setDescription(localeManager.resolve("download_started", R.string.download_started, sanitizedName))
                val finalMime = info.mimeType.ifBlank { download.mimeType }
                if (finalMime.isNotBlank()) {
                    setMimeType(finalMime)
                }
                if (download.userAgent.isNotBlank()) {
                    addRequestHeader("User-Agent", download.userAgent)
                }
                val cookies = CookieManager.getInstance().getCookie(download.url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookies)
                }
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, sanitizedName)
            }
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = manager.enqueue(request)
            if (!isIncognitoProcess) {
                dataStore.recordDownload(download.url, sanitizedName, download.mimeType, downloadId)
            }
            Toast.makeText(
                this,
                localeManager.resolve("download_started", R.string.download_started, sanitizedName),
                Toast.LENGTH_SHORT
            ).show()
        }.onFailure {
            Toast.makeText(this, localeManager.resolve("error_generic", R.string.error_generic), Toast.LENGTH_SHORT).show()
        }
    }
}
