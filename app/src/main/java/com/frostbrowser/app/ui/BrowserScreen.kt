package com.frostbrowser.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.frostbrowser.app.browser.GeolocationPrompt
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.browser.WebPermissionPrompt
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.components.FrostHomePage
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.FrostedPopupMenu
import com.frostbrowser.app.ui.components.SettingsScreen
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    tabManager: TabManager,
    isScrolledCompact: Boolean,
    pullToRefreshState: PullToRefreshState,
    isPullRefreshing: Boolean,
    webPermissionPrompt: WebPermissionPrompt?,
    geolocationPrompt: GeolocationPrompt?,
    onResolveWebPermission: (Boolean) -> Unit,
    onResolveGeolocation: (Boolean) -> Unit,
    onExpandCompactBar: () -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val settings = tabManager.settings
    val hazeState = rememberHazeState()

    var showTabSwitcher by remember { mutableStateOf(false) }
    var showPopupMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var isEditingUrl by remember { mutableStateOf(false) }
    var isPlaygroundEditing by remember { mutableStateOf(false) }
    var findInPageVisible by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }

    val activeTab = tabManager.activeTab
    val isHomePage = activeTab?.url == TabManager.FROST_HOME_URL
    val isTopNav = settings.navBarPosition == NavBarPosition.TOP
    val isCompactNow = isScrolledCompact && settings.toolbarBehavior == ToolbarBehavior.HIDE_ON_SCROLL

    LaunchedEffect(activeTab?.id, settings.chameleonTopBarEnabled) {
        if (activeTab != null && !isHomePage && settings.chameleonTopBarEnabled) {
            tabManager.detectChameleonTopColor(activeTab)
        }
    }

    BackHandler {
        when {
            webPermissionPrompt != null -> onResolveWebPermission(false)
            geolocationPrompt != null -> onResolveGeolocation(false)
            showSettings -> showSettings = false
            showPopupMenu -> showPopupMenu = false
            showTabSwitcher -> showTabSwitcher = false
            isPlaygroundEditing -> isPlaygroundEditing = false
            findInPageVisible -> {
                findInPageVisible = false
                findQuery = ""
                tabManager.clearFindInActivePage()
            }
            isEditingUrl -> isEditingUrl = false
            tabManager.goBackInActiveTab() -> onExpandCompactBar()
            else -> onExitApp()
        }
    }

    val density = LocalDensity.current
    val statusBarHeightDp = with(density) {
        WindowInsets.statusBars.getTop(density).toDp()
    }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val chameleonTarget = if (
        settings.chameleonTopBarEnabled &&
        !isHomePage &&
        activeTab?.chameleonTopColor != null
    ) {
        activeTab.chameleonTopColor!!
    } else {
        surfaceColor
    }
    val animatedChameleonColor by animateColorAsState(
        targetValue = chameleonTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chameleonTopColor"
    )

    val scrollY = activeTab?.currentScrollY ?: 0
    val useInitialTopMargin = !isHomePage && (
        (isTopNav && !isCompactNow) ||
            (!isTopNav && settings.chameleonTopBarEnabled && scrollY <= 4)
        )

    val topContentPaddingDp by animateDpAsState(
        targetValue = when {
            isHomePage -> 0.dp
            isTopNav && settings.navBarStyle == NavBarStyle.CLASSIC ->
                if (isCompactNow) statusBarHeightDp + 38.dp else statusBarHeightDp + 58.dp
            isTopNav && settings.navBarStyle == NavBarStyle.PILL ->
                if (isCompactNow) 0.dp else statusBarHeightDp + 64.dp
            useInitialTopMargin -> statusBarHeightDp
            else -> 0.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "webTopPadding"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedChameleonColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topContentPaddingDp)
                .hazeSource(state = hazeState)
        ) {
            if (activeTab != null) {
                key(activeTab.id) {
                    if (isHomePage) {
                        FrostHomePage(
                            settings = settings,
                            isPrivate = activeTab.isPrivate,
                            isPlaygroundEditing = isPlaygroundEditing,
                            onPlaygroundEditingChange = { isPlaygroundEditing = it },
                            onNavigate = { target ->
                                onExpandCompactBar()
                                tabManager.loadUrlInActiveTab(target)
                            },
                            onSearchClick = {
                                onExpandCompactBar()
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

        // Blur Camaleónico / Progresivo superior
        if (!isHomePage && !showTabSwitcher && !showSettings) {
            val isClassicTop = isTopNav && settings.navBarStyle == NavBarStyle.CLASSIC
            val isMiniPillShrunk = isTopNav && settings.navBarStyle == NavBarStyle.PILL && isCompactNow

            if (!isClassicTop) {
                val topBlurRadius = if (isMiniPillShrunk) {
                    (settings.blurRadiusDp * 0.7f).coerceAtLeast(10f).dp
                } else {
                    settings.blurRadiusDp.dp
                }
                val overlayHeight = when {
                    isMiniPillShrunk -> statusBarHeightDp + 6.dp
                    scrollY > 4 -> statusBarHeightDp + 16.dp
                    else -> statusBarHeightDp
                }
                val topAlpha = if (scrollY > 4) settings.topFadeIntensity else 0.72f

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(overlayHeight)
                        .align(Alignment.TopCenter)
                        .hazeEffect(state = hazeState) {
                            backgroundColor = Color.Transparent
                            blurRadius = topBlurRadius
                            progressive = HazeProgressive.verticalGradient(
                                startIntensity = 1f,
                                endIntensity = 0f
                            )
                        }
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    animatedChameleonColor.copy(alpha = topAlpha),
                                    if (scrollY > 4) Color.Transparent else animatedChameleonColor.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
            }
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .align(Alignment.TopCenter)
            )
        }

        if (!isHomePage && !showTabSwitcher && !showSettings &&
            (pullToRefreshState.distanceFraction > 0.02f || isPullRefreshing)
        ) {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isPullRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = statusBarHeightDp + if (isTopNav) 66.dp else 10.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (activeTab != null && !showTabSwitcher && !showSettings && !(isHomePage && isPlaygroundEditing)) {
            val showBottomBar = isHomePage || !isCompactNow
            FrostedFloatingToolbar(
                navBarStyle = settings.navBarStyle,
                navBarPosition = settings.navBarPosition,
                visible = showBottomBar,
                isCompactOnScroll = !isHomePage && isCompactNow,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp.dp,
                glassOpacity = settings.glassOpacity,
                swipeToSwitchTabsEnabled = settings.swipeBarToSwitchTabs,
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
                onExpandFromCompact = onExpandCompactBar,
                onBack = {
                    if (tabManager.goBackInActiveTab()) onExpandCompactBar()
                },
                onForward = {
                    tabManager.goForwardInActiveTab()
                    onExpandCompactBar()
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
                    onExpandCompactBar()
                    tabManager.loadUrlInActiveTab(query)
                },
                onOpenTabSwitcher = {
                    tabManager.captureAllPreviews()
                    showPopupMenu = false
                    showTabSwitcher = true
                },
                onOpenPopupMenu = { showPopupMenu = !showPopupMenu },
                onSwitchTabRelative = { delta ->
                    if (tabManager.switchRelativeTab(delta)) {
                        findInPageVisible = false
                        findQuery = ""
                    }
                },
                onFindQueryChange = { query ->
                    findQuery = query
                    tabManager.findInActivePage(query)
                },
                onFindNext = { forward -> tabManager.findNextInActivePage(forward) },
                onCloseFindInPage = {
                    findInPageVisible = false
                    findQuery = ""
                    tabManager.clearFindInActivePage()
                },
                modifier = Modifier.align(
                    if (isTopNav) Alignment.TopCenter else Alignment.BottomCenter
                )
            )
        }

        if (activeTab != null && !showTabSwitcher && !showSettings) {
            FrostedPopupMenu(
                visible = showPopupMenu,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp.dp,
                glassOpacity = settings.glassOpacity,
                navBarPosition = settings.navBarPosition,
                adBlockerEnabled = settings.adBlockerEnabled,
                blockedAdsCount = activeTab.blockedAdsCount,
                desktopMode = activeTab.desktopMode,
                canFindInPage = !isHomePage,
                onDismiss = { showPopupMenu = false },
                onNewTab = {
                    onExpandCompactBar()
                    tabManager.openNewTab()
                },
                onNewPrivateTab = {
                    onExpandCompactBar()
                    tabManager.openNewTab(isPrivate = true)
                },
                onToggleAdBlocker = {
                    settings.updateAdBlockerEnabled(!settings.adBlockerEnabled)
                },
                onToggleDesktopMode = {
                    tabManager.toggleDesktopModeForActiveTab()
                },
                onFindInPage = { findInPageVisible = true },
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
                onOpenSettings = { showSettings = true }
            )
        }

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
                onExpandCompactBar()
                showTabSwitcher = false
            },
            onCloseTab = { tabId -> tabManager.closeTab(tabId) },
            onCloseAllTabs = {
                tabManager.closeAllTabs()
                onExpandCompactBar()
                showTabSwitcher = false
            },
            onNewTab = {
                tabManager.openNewTab()
                onExpandCompactBar()
                showTabSwitcher = false
            },
            onNewPrivateTab = {
                tabManager.openNewTab(isPrivate = true)
                onExpandCompactBar()
                showTabSwitcher = false
            },
            onDismiss = { showTabSwitcher = false }
        )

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
                onOpenPlaygroundEdit = {
                    showSettings = false
                    tabManager.loadUrlInActiveTab(TabManager.FROST_HOME_URL)
                    isPlaygroundEditing = true
                },
                onBack = { showSettings = false }
            )
        }

        // Diálogos Frosted Glass para permisos web (Cámara/Micrófono y Ubicación)
        webPermissionPrompt?.let { prompt ->
            val labels = remember(prompt) {
                prompt.request.resources.map {
                    when (it) {
                        PermissionRequest.RESOURCE_VIDEO_CAPTURE -> "Cámara"
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE -> "Micrófono"
                        else -> "Recursos multimedia"
                    }
                }.distinct().joinToString(" y ")
            }
            FrostedPermissionDialog(
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                title = "Permiso de $labels",
                message = "¿Permitir que ${prompt.origin} acceda a $labels?",
                onAllow = { onResolveWebPermission(true) },
                onDeny = { onResolveWebPermission(false) }
            )
        }

        geolocationPrompt?.let { prompt ->
            FrostedPermissionDialog(
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                title = "Permiso de Ubicación",
                message = "¿Permitir que ${prompt.origin} conozca tu ubicación aproximada?",
                onAllow = { onResolveGeolocation(true) },
                onDeny = { onResolveGeolocation(false) }
            )
        }
    }
}

@Composable
private fun FrostedPermissionDialog(
    hazeState: HazeState,
    blurRadius: Float,
    glassOpacity: Float,
    title: String,
    message: String,
    onAllow: () -> Unit,
    onDeny: () -> Unit
) {
    val glassColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
        alpha = (glassOpacity + 0.08f).coerceIn(0.45f, 0.96f)
    )
    val style = remember(glassColor, blurRadius) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = blurRadius.coerceAtLeast(14f).dp
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(28.dp))
                .hazeEffect(state = hazeState, style = style)
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(onClick = onDeny, shape = CircleShape) {
                    Text("Rechazar")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(onClick = onAllow, shape = CircleShape) {
                    Text("Permitir")
                }
            }
        }
    }
}
