package com.frostbrowser.app.ui

import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.viewinterop.AndroidView
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun BrowserScreen(
    tabManager: TabManager,
    onExitApp: () -> Unit
) {
    val hazeState = rememberHazeState()
    var showTabSwitcher by remember { mutableStateOf(false) }
    var isEditingUrl by remember { mutableStateOf(false) }

    val activeTab = tabManager.activeTab

    BackHandler {
        when {
            showTabSwitcher -> showTabSwitcher = false
            isEditingUrl -> isEditingUrl = false
            activeTab != null && activeTab.webView.canGoBack() -> activeTab.webView.goBack()
            else -> onExitApp()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Contenido Web 100% edge-to-edge capturado como fuente de desenfoque para Haze
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState)
        ) {
            if (activeTab != null) {
                key(activeTab.id) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            (activeTab.webView.parent as? ViewGroup)?.removeView(activeTab.webView)
                            activeTab.webView
                        },
                        update = { webView ->
                            // Mantiene sincronizado el estado de navegacion al volver a enfocar la pestana
                            activeTab.canGoBack = webView.canGoBack()
                            activeTab.canGoForward = webView.canGoForward()
                        }
                    )
                }
            }
        }

        // Gradiente sutil superior para legibilidad de iconos de barra de estado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Barra flotante inferior Frosted Glass tipo pildora
        if (activeTab != null && !showTabSwitcher) {
            FrostedFloatingToolbar(
                hazeState = hazeState,
                url = activeTab.url,
                isLoading = activeTab.isLoading,
                progress = activeTab.progress,
                canGoBack = activeTab.canGoBack,
                canGoForward = activeTab.canGoForward,
                tabCount = tabManager.tabs.size,
                blockedAdsCount = activeTab.blockedAdsCount,
                adBlockerEnabled = tabManager.adBlockerEnabled,
                desktopMode = activeTab.desktopMode,
                isEditingUrl = isEditingUrl,
                onEditingUrlChange = { isEditingUrl = it },
                onBack = { activeTab.webView.goBack() },
                onForward = { activeTab.webView.goForward() },
                onReloadOrStop = {
                    if (activeTab.isLoading) {
                        activeTab.webView.stopLoading()
                        activeTab.isLoading = false
                    } else {
                        activeTab.webView.reload()
                    }
                },
                onSubmitUrl = { query ->
                    tabManager.loadUrlInActiveTab(query)
                },
                onOpenTabSwitcher = { showTabSwitcher = true },
                onNewTab = { tabManager.openNewTab() },
                onToggleAdBlocker = {
                    tabManager.adBlockerEnabled = !tabManager.adBlockerEnabled
                },
                onToggleDesktopMode = {
                    tabManager.toggleDesktopModeForActiveTab()
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Gestor de pestanas Frosted Glass con animaciones de resorte
        TabSwitcherSheet(
            visible = showTabSwitcher,
            hazeState = hazeState,
            tabs = tabManager.tabs,
            activeTabId = tabManager.activeTabId,
            onSelectTab = { tabId ->
                tabManager.selectTab(tabId)
                showTabSwitcher = false
            },
            onCloseTab = { tabId ->
                tabManager.closeTab(tabId)
            },
            onNewTab = {
                tabManager.openNewTab()
                showTabSwitcher = false
            },
            onDismiss = { showTabSwitcher = false }
        )
    }
}
