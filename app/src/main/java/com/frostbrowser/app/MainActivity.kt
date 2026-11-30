package com.frostbrowser.app

import android.Manifest
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.frostbrowser.app.browser.BrowserTab
import com.frostbrowser.app.browser.PendingDownload
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.BrowserScreen
import com.frostbrowser.app.ui.theme.FrostBrowserTheme
import com.frostbrowser.app.ui.theme.resolveDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private lateinit var settingsStore: BrowserSettingsStore
    private lateinit var tabManager: TabManager
    private var deferredDownload: PendingDownload? = null
    private var isScrolledCompact by mutableStateOf(false)
    private var isPullRefreshing by mutableStateOf(false)
    private var pullSnapTarget by mutableFloatStateOf(0f)
    private var isPullDragging by mutableStateOf(false)
    private var accumulatedScrollDy = 0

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
            enqueueDownload(pending)
        } else if (!granted) {
            Toast.makeText(this, "Permiso de almacenamiento denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsStore = BrowserSettingsStore(this)
        tabManager = TabManager(
            context = this,
            settings = settingsStore,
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
            }
        )

        val initialUrl = intent?.dataString
        if (!initialUrl.isNullOrBlank()) {
            tabManager.openNewTab(initialUrl, select = true)
        } else {
            tabManager.openNewTab(select = true)
        }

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
                dynamicColors = settingsStore.dynamicColors,
                customFontPath = settingsStore.customFontPath
            ) {
                BrowserScreen(
                    tabManager = tabManager,
                    isScrolledCompact = isScrolledCompact,
                    pullToRefreshState = pullToRefreshState,
                    isPullRefreshing = isPullRefreshing,
                    onExpandCompactBar = {
                        accumulatedScrollDy = 0
                        isScrolledCompact = false
                    },
                    onExitApp = { moveTaskToBack(true) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val url = intent.dataString
        if (!url.isNullOrBlank()) {
            isScrolledCompact = false
            tabManager.openNewTab(url, select = true)
        }
    }

    override fun onDestroy() {
        if (::tabManager.isInitialized) {
            tabManager.destroyAll()
        }
        super.onDestroy()
    }

    private fun handleWebScrollDelta(tab: BrowserTab, dy: Int, scrollY: Int) {
        if (tab.id != tabManager.activeTabId) return
        if (settingsStore.toolbarBehavior == ToolbarBehavior.FIXED) {
            if (isScrolledCompact) isScrolledCompact = false
            return
        }
        if (scrollY <= 12) {
            accumulatedScrollDy = 0
            isScrolledCompact = false
            return
        }
        if ((dy > 0 && accumulatedScrollDy < 0) || (dy < 0 && accumulatedScrollDy > 0)) {
            accumulatedScrollDy = 0
        }
        accumulatedScrollDy += dy
        if (accumulatedScrollDy > 28) {
            isScrolledCompact = true
            accumulatedScrollDy = 0
        } else if (accumulatedScrollDy < -18) {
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
        enqueueDownload(download)
    }

    private fun enqueueDownload(download: PendingDownload) {
        runCatching {
            val fileName = URLUtil.guessFileName(
                download.url,
                download.contentDisposition.ifBlank { null },
                download.mimeType.ifBlank { null }
            )
            val request = DownloadManager.Request(Uri.parse(download.url)).apply {
                setTitle(fileName)
                setDescription("Descargando con Frost Browser")
                if (download.mimeType.isNotBlank()) {
                    setMimeType(download.mimeType)
                }
                if (download.userAgent.isNotBlank()) {
                    addRequestHeader("User-Agent", download.userAgent)
                }
                val cookies = CookieManager.getInstance().getCookie(download.url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookies)
                }
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Descargando $fileName", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(this, "No se pudo iniciar la descarga", Toast.LENGTH_SHORT).show()
        }
    }
}
