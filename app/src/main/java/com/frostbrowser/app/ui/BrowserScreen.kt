package com.frostbrowser.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.ui.components.FrostHomePage
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.FrostedPopupMenu
import com.frostbrowser.app.ui.components.SettingsScreen
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun BrowserScreen(
    tabManager: TabManager,
    isToolbarVisible: Boolean,
    onShowToolbar: () -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val settings = tabManager.settings
    val hazeState = rememberHazeState()

    var showTabSwitcher by remember { mutableStateOf(false) }
    var showPopupMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var isEditingUrl by remember { mutableStateOf(false) }
    var findInPageVisible by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }

    val activeTab = tabManager.activeTab
    val isHomePage = activeTab?.url == TabManager.FROST_HOME_URL

    BackHandler {
        when {
            showSettings -> showSettings = false
            showPopupMenu -> showPopupMenu = false
            showTabSwitcher -> showTabSwitcher = false
            findInPageVisible -> {
                findInPageVisible = false
                findQuery = ""
                tabManager.clearFindInActivePage()
            }
            isEditingUrl -> isEditingUrl = false
            tabManager.goBackInActiveTab() -> onShowToolbar()
            else -> onExitApp()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Contenido Web / Inicio Frost capturado como fuente de desenfoque para Haze
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        ) {
            if (activeTab != null) {
                key(activeTab.id) {
                    if (isHomePage) {
                        FrostHomePage(
                            settings = settings,
                            isPrivate = activeTab.isPrivate,
                            onNavigate = { target ->
                                onShowToolbar()
                                tabManager.loadUrlInActiveTab(target)
                            },
                            onSearchClick = {
                                onShowToolbar()
                                isEditingUrl = true
                            }
                        )
                    } else {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = {
                                (activeTab.webView.parent as? ViewGroup)?.removeView(activeTab.webView)
                                activeTab.webView
                            },
                            update = { webView ->
                                activeTab.canGoBack = webView.canGoBack() || activeTab.startedOnFrostHome
                                activeTab.canGoForward = webView.canGoForward()
                            }
                        )
                    }
                }
            }
        }

        // Capa de transición suave con desenfoque progresivo en la barra de estado superior
        val density = LocalDensity.current
        val surfaceColor = MaterialTheme.colorScheme.surface
        val statusBarHeightDp = with(density) {
            WindowInsets.statusBars.getTop(density).toDp()
        }
        val topBlurStyle = remember(settings.frostIntensity, surfaceColor) {
            HazeStyle(
                backgroundColor = Color.Transparent,
                tint = HazeTint(Color.Transparent),
                blurRadius = settings.frostIntensity.blurRadius
            )
        }
        if (!isHomePage && !showTabSwitcher && !showSettings) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarHeightDp + 16.dp)
                    .align(Alignment.TopCenter)
                    .hazeEffect(state = hazeState, style = topBlurStyle) {
                        progressive = HazeProgressive.verticalGradient(
                            startIntensity = 1f,
                            endIntensity = 0f
                        )
                    }
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .align(Alignment.TopCenter)
            )
        }

        // Barra flotante inferior Frosted Glass tipo píldora
        if (activeTab != null && !showTabSwitcher && !showSettings) {
            FrostedFloatingToolbar(
                visible = isToolbarVisible || isHomePage,
                hazeState = hazeState,
                frostIntensity = settings.frostIntensity,
                url = activeTab.url,
                isPrivate = activeTab.isPrivate,
                isLoading = activeTab.isLoading,
                progress = activeTab.progress,
                canGoBack = activeTab.canGoBack,
                canGoForward = activeTab.canGoForward,
                tabCount = tabManager.tabs.size,
                blockedAdsCount = activeTab.blockedAdsCount,
                adBlockerEnabled = settings.adBlockerEnabled,
                isEditingUrl = isEditingUrl,
                findInPageVisible = findInPageVisible,
                findQuery = findQuery,
                findActiveMatch = activeTab.findActiveMatch,
                findTotalMatches = activeTab.findTotalMatches,
                onEditingUrlChange = { isEditingUrl = it },
                onBack = {
                    if (tabManager.goBackInActiveTab()) {
                        onShowToolbar()
                    }
                },
                onForward = {
                    tabManager.goForwardInActiveTab()
                    onShowToolbar()
                },
                onReloadOrStop = {
                    if (activeTab.isLoading) {
                        activeTab.webView.stopLoading()
                        activeTab.isLoading = false
                    } else {
                        activeTab.webView.reload()
                    }
                },
                onSubmitUrl = { query ->
                    onShowToolbar()
                    tabManager.loadUrlInActiveTab(query)
                },
                onOpenTabSwitcher = {
                    tabManager.captureAllPreviews()
                    showPopupMenu = false
                    showTabSwitcher = true
                },
                onOpenPopupMenu = {
                    showPopupMenu = !showPopupMenu
                },
                onFindQueryChange = { query ->
                    findQuery = query
                    tabManager.findInActivePage(query)
                },
                onFindNext = { forward ->
                    tabManager.findNextInActivePage(forward)
                },
                onCloseFindInPage = {
                    findInPageVisible = false
                    findQuery = ""
                    tabManager.clearFindInActivePage()
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Menú pop-up flotante Frosted Glass
        if (activeTab != null && !showTabSwitcher && !showSettings) {
            FrostedPopupMenu(
                visible = showPopupMenu,
                hazeState = hazeState,
                frostIntensity = settings.frostIntensity,
                adBlockerEnabled = settings.adBlockerEnabled,
                blockedAdsCount = activeTab.blockedAdsCount,
                desktopMode = activeTab.desktopMode,
                canFindInPage = !isHomePage,
                onDismiss = { showPopupMenu = false },
                onNewTab = {
                    onShowToolbar()
                    tabManager.openNewTab()
                },
                onNewPrivateTab = {
                    onShowToolbar()
                    tabManager.openNewTab(isPrivate = true)
                },
                onToggleAdBlocker = {
                    settings.updateAdBlockerEnabled(!settings.adBlockerEnabled)
                },
                onToggleDesktopMode = {
                    tabManager.toggleDesktopModeForActiveTab()
                },
                onFindInPage = {
                    findInPageVisible = true
                },
                onShareUrl = {
                    val shareUrl = if (isHomePage) "https://github.com/JHayDEr21/Frost-Browser" else activeTab.url
                    runCatching {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareUrl)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir enlace"))
                    }
                },
                onCopyUrl = {
                    val copyUrl = if (isHomePage) TabManager.FROST_HOME_URL else activeTab.url
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("URL", copyUrl))
                    Toast.makeText(context, "Enlace copiado", Toast.LENGTH_SHORT).show()
                },
                onOpenSettings = {
                    showSettings = true
                }
            )
        }

        // Gestor de pestañas Frosted Glass
        TabSwitcherSheet(
            visible = showTabSwitcher && !showSettings,
            hazeState = hazeState,
            tabs = tabManager.tabs,
            activeTabId = tabManager.activeTabId,
            layout = settings.tabSwitcherLayout,
            onToggleLayout = {
                val next = if (settings.tabSwitcherLayout == TabSwitcherLayout.GRID) {
                    TabSwitcherLayout.LIST
                } else {
                    TabSwitcherLayout.GRID
                }
                settings.updateTabSwitcherLayout(next)
            },
            onSelectTab = { tabId ->
                findInPageVisible = false
                findQuery = ""
                tabManager.selectTab(tabId)
                onShowToolbar()
                showTabSwitcher = false
            },
            onCloseTab = { tabId ->
                tabManager.closeTab(tabId)
            },
            onCloseAllTabs = {
                tabManager.closeAllTabs()
                onShowToolbar()
                showTabSwitcher = false
            },
            onNewTab = {
                tabManager.openNewTab()
                onShowToolbar()
                showTabSwitcher = false
            },
            onNewPrivateTab = {
                tabManager.openNewTab(isPrivate = true)
                onShowToolbar()
                showTabSwitcher = false
            },
            onDismiss = { showTabSwitcher = false }
        )

        // Pantalla completa de Configuración Material 3 Expressive
        AnimatedVisibility(
            visible = showSettings,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 4 }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 4 })
        ) {
            SettingsScreen(
                settings = settings,
                onSettingsApplied = { tabManager.applySettingsToAllTabs() },
                onClearBrowsingData = {
                    tabManager.clearBrowsingData()
                    Toast.makeText(context, "Datos de navegación borrados", Toast.LENGTH_SHORT).show()
                },
                onBack = { showSettings = false }
            )
        }
    }
}
