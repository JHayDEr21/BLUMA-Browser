package com.frostbrowser.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.frostbrowser.app.browser.GeolocationPrompt
import com.frostbrowser.app.browser.LongPressContextTarget
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.browser.TextSelectionInfo
import com.frostbrowser.app.browser.WebPermissionPrompt
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.components.FrostHomePage
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.FrostedIcons
import com.frostbrowser.app.ui.components.FrostedPopupMenu
import com.frostbrowser.app.ui.components.ReaderModeSheet
import com.frostbrowser.app.ui.components.SettingsScreen
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    tabManager: TabManager,
    isScrolledCompact: Boolean,
    pullToRefreshState: PullToRefreshState,
    isPullRefreshing: Boolean,
    webPermissionPrompt: WebPermissionPrompt?,
    geolocationPrompt: GeolocationPrompt?,
    selectionInfo: TextSelectionInfo?,
    longPressTarget: LongPressContextTarget?,
    onDismissSelection: () -> Unit,
    onDismissLongPress: () -> Unit,
    onResolveWebPermission: (Boolean) -> Unit,
    onResolveGeolocation: (Boolean) -> Unit,
    onExpandCompactBar: () -> Unit,
    onOpenOnboarding: () -> Unit = {},
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings = tabManager.settings
    val hazeState = rememberHazeState()

    LaunchedEffect(tabManager.activeTabId) {
        onDismissSelection()
    }

    var showTabSwitcher by remember { mutableStateOf(false) }
    var showPopupMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showReaderMode by remember { mutableStateOf(false) }
    var readerTitle by remember { mutableStateOf("") }
    var readerParagraphs by remember { mutableStateOf<List<String>>(emptyList()) }
    var isEditingUrl by remember { mutableStateOf(false) }
    var isPlaygroundEditing by remember { mutableStateOf(false) }
    var findInPageVisible by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }

    var edgeSwipeSide by remember { mutableStateOf<Int?>(null) } // -1 izquierda, 1 derecha
    var edgeSwipeProgress by remember { mutableFloatStateOf(0f) }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.getDefault()
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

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
            longPressTarget != null -> onDismissLongPress()
            selectionInfo != null -> {
                activeTab?.webView?.clearSelectionAndActionMode()
                onDismissSelection()
            }
            showReaderMode -> showReaderMode = false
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
        (!isTopNav && settings.chameleonTopBarEnabled && scrollY <= 4) ||
            (isTopNav && settings.navBarStyle == NavBarStyle.PILL && !isCompactNow && scrollY <= 4)
        )

    // En modo Clásico, el WebView ocupa fillMaxSize() pasando detrás de la barra para blur real
    val topContentPaddingDp by animateDpAsState(
        targetValue = when {
            isHomePage -> 0.dp
            settings.navBarStyle == NavBarStyle.CLASSIC -> 0.dp
            isTopNav && settings.navBarStyle == NavBarStyle.PILL ->
                if (!isCompactNow && scrollY <= 4) statusBarHeightDp + 64.dp else 0.dp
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

        // Gestos de borde izquierdo y derecho para Atrás / Adelante con indicador Frosted Glass
        if (!isHomePage && !showTabSwitcher && !showSettings && !showReaderMode && activeTab != null) {
            val edgeTriggerPx = with(density) { 64.dp.toPx() }
            if (activeTab.canGoBack) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(20.dp)
                        .fillMaxHeight(0.7f)
                        .pointerInput(activeTab.id, activeTab.canGoBack) {
                            var dragX = 0f
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    dragX = 0f
                                    edgeSwipeSide = -1
                                    edgeSwipeProgress = 0f
                                },
                                onHorizontalDrag = { _, amount ->
                                    dragX = (dragX + amount).coerceAtLeast(0f)
                                    edgeSwipeProgress = (dragX / edgeTriggerPx).coerceIn(0f, 1.2f)
                                },
                                onDragEnd = {
                                    if (edgeSwipeProgress >= 1f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        tabManager.goBackInActiveTab()
                                    }
                                    edgeSwipeSide = null
                                    edgeSwipeProgress = 0f
                                },
                                onDragCancel = {
                                    edgeSwipeSide = null
                                    edgeSwipeProgress = 0f
                                }
                            )
                        }
                )
            }
            if (activeTab.canGoForward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(20.dp)
                        .fillMaxHeight(0.7f)
                        .pointerInput(activeTab.id, activeTab.canGoForward) {
                            var dragX = 0f
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    dragX = 0f
                                    edgeSwipeSide = 1
                                    edgeSwipeProgress = 0f
                                },
                                onHorizontalDrag = { _, amount ->
                                    dragX = (dragX - amount).coerceAtLeast(0f)
                                    edgeSwipeProgress = (dragX / edgeTriggerPx).coerceIn(0f, 1.2f)
                                },
                                onDragEnd = {
                                    if (edgeSwipeProgress >= 1f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        tabManager.goForwardInActiveTab()
                                    }
                                    edgeSwipeSide = null
                                    edgeSwipeProgress = 0f
                                },
                                onDragCancel = {
                                    edgeSwipeSide = null
                                    edgeSwipeProgress = 0f
                                }
                            )
                        }
                )
            }
        }

        // Micro-píldora animada con spring() para Edge Swipe
        val animatedEdgeOffset by animateDpAsState(
            targetValue = if (edgeSwipeSide != null) (edgeSwipeProgress.coerceAtMost(1f) * 28f).dp else 0.dp,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
            label = "edgeSwipeOffset"
        )
        AnimatedVisibility(
            visible = edgeSwipeSide != null && edgeSwipeProgress > 0.1f,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.7f),
            modifier = Modifier.align(if (edgeSwipeSide == -1) Alignment.CenterStart else Alignment.CenterEnd)
        ) {
            val pillColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = settings.glassOpacity)
            val pillStyle = remember(pillColor, settings.blurRadiusDp) {
                HazeStyle(
                    backgroundColor = pillColor,
                    tint = HazeTint(pillColor),
                    blurRadius = settings.blurRadiusDp.coerceAtLeast(14f).dp
                )
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .offset(x = if (edgeSwipeSide == -1) animatedEdgeOffset else -animatedEdgeOffset)
                    .size(46.dp)
                    .clip(CircleShape)
                    .hazeEffect(state = hazeState, style = pillStyle)
                    .border(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (edgeSwipeSide == -1) {
                        Icons.AutoMirrored.Filled.ArrowBack
                    } else {
                        Icons.AutoMirrored.Filled.ArrowForward
                    },
                    contentDescription = null,
                    tint = if (edgeSwipeProgress >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Blur Camaleónico / Progresivo superior (activo también cuando la Píldora Superior se oculta al scrollear)
        if (!isHomePage && !showTabSwitcher && !showSettings && !showReaderMode) {
            val isClassicTop = isTopNav && settings.navBarStyle == NavBarStyle.CLASSIC
            if (!isClassicTop) {
                val overlayHeight = if (scrollY > 4) statusBarHeightDp + 16.dp else statusBarHeightDp
                val topAlpha = if (scrollY > 4) settings.topFadeIntensity else 0.72f

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(overlayHeight)
                        .align(Alignment.TopCenter)
                        .hazeEffect(state = hazeState) {
                            backgroundColor = Color.Transparent
                            blurRadius = settings.blurRadiusDp.dp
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

        if (!isHomePage && !showTabSwitcher && !showSettings && !showReaderMode &&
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

        if (activeTab != null && !showTabSwitcher && !showSettings && !showReaderMode && !(isHomePage && isPlaygroundEditing)) {
            val showBar = isHomePage || !isCompactNow
            FrostedFloatingToolbar(
                navBarStyle = settings.navBarStyle,
                navBarPosition = settings.navBarPosition,
                visible = showBar,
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

        // Píldora flotante Frosted Glass de Selección de Texto (reemplaza la barra blanca de Android)
        AnimatedVisibility(
            visible = selectionInfo != null && !isHomePage && !showTabSwitcher && !showSettings && !showReaderMode,
            enter = fadeIn(spring()) + scaleIn(initialScale = 0.88f, animationSpec = spring()),
            exit = fadeOut() + scaleOut(targetScale = 0.90f),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            selectionInfo?.let { sel ->
                val targetYDp = (topContentPaddingDp + sel.topDp.dp - 62.dp).coerceAtLeast(statusBarHeightDp + 12.dp)
                val pillColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (settings.glassOpacity + 0.08f).coerceIn(0.4f, 0.96f))
                val pillStyle = remember(pillColor, settings.blurRadiusDp) {
                    HazeStyle(
                        backgroundColor = pillColor,
                        tint = HazeTint(pillColor),
                        blurRadius = settings.blurRadiusDp.coerceAtLeast(14f).dp
                    )
                }
                Row(
                    modifier = Modifier
                        .padding(top = targetYDp, start = 12.dp, end = 12.dp)
                        .clip(CircleShape)
                        .hazeEffect(state = hazeState, style = pillStyle)
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SelectionActionChip(FrostedIcons.Copy, "Copiar") {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Texto", sel.text))
                        Toast.makeText(context, "Texto copiado", Toast.LENGTH_SHORT).show()
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                    }
                    SelectionActionChip(Icons.Filled.Search, "Buscar") {
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                        tabManager.openNewTab(sel.text, select = true)
                    }
                    SelectionActionChip(FrostedIcons.Share, "Compartir") {
                        runCatching {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, sel.text)
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartir texto"))
                        }
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                    }
                    SelectionActionChip(FrostedIcons.SelectAll, "Todo") {
                        tabManager.selectAllInActiveTab()
                    }
                    SelectionActionChip(FrostedIcons.VolumeUp, "Leer") {
                        if (ttsReady) {
                            tts.speak(sel.text, TextToSpeech.QUEUE_FLUSH, null, "kiri_tts")
                        } else {
                            Toast.makeText(context, "Motor de voz no disponible", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        // Menú pop-up flotante Frosted Glass
        if (activeTab != null && !showTabSwitcher && !showSettings && !showReaderMode) {
            FrostedPopupMenu(
                visible = showPopupMenu,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp.dp,
                glassOpacity = settings.glassOpacity,
                navBarPosition = settings.navBarPosition,
                adBlockerEnabled = settings.adBlockerEnabled,
                blockedAdsCount = activeTab.blockedAdsCount,
                blockImagesMode = settings.blockImagesMode,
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
                onToggleBlockImages = {
                    settings.updateBlockImagesMode(!settings.blockImagesMode)
                    tabManager.applySettingsToAllTabs()
                    if (!isHomePage) activeTab.webView.reload()
                },
                onToggleDesktopMode = {
                    tabManager.toggleDesktopModeForActiveTab()
                },
                onReaderMode = {
                    tabManager.extractReaderArticle(activeTab) { title, paragraphs ->
                        readerTitle = title
                        readerParagraphs = paragraphs
                        showReaderMode = true
                    }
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

        // Menú Contextual Frosted Glass al mantener presionado sobre enlaces o imágenes
        AnimatedVisibility(
            visible = longPressTarget != null,
            enter = fadeIn(spring()) + scaleIn(initialScale = 0.90f, animationSpec = spring()),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            longPressTarget?.let { target ->
                val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                    alpha = (settings.glassOpacity + 0.12f).coerceIn(0.45f, 0.96f)
                )
                val cardStyle = remember(cardColor, settings.blurRadiusDp) {
                    HazeStyle(
                        backgroundColor = cardColor,
                        tint = HazeTint(cardColor),
                        blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissLongPress
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .hazeEffect(state = hazeState, style = cardStyle)
                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val previewText = target.linkUrl ?: target.imageUrl ?: ""
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        target.linkUrl?.let { link ->
                            ContextActionRow(Icons.Filled.Add, "Abrir en nueva pestaña") {
                                onDismissLongPress()
                                tabManager.openNewTab(link, select = true)
                            }
                            ContextActionRow(FrostedIcons.Incognito, "Abrir en pestaña privada") {
                                onDismissLongPress()
                                tabManager.openNewTab(link, isPrivate = true, select = true)
                            }
                        }
                        val copyOrShareUrl = target.linkUrl ?: target.imageUrl
                        if (copyOrShareUrl != null) {
                            ContextActionRow(FrostedIcons.Copy, "Copiar enlace") {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Enlace", copyOrShareUrl))
                                Toast.makeText(context, "Enlace copiado", Toast.LENGTH_SHORT).show()
                                onDismissLongPress()
                            }
                        }
                        target.imageUrl?.let { img ->
                            ContextActionRow(FrostedIcons.Wallpaper, "Descargar imagen") {
                                tabManager.triggerDirectDownload(img, "image/*")
                                onDismissLongPress()
                            }
                        }
                        if (copyOrShareUrl != null) {
                            ContextActionRow(FrostedIcons.Share, "Compartir") {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, copyOrShareUrl)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Compartir"))
                                }
                                onDismissLongPress()
                            }
                        }
                    }
                }
            }
        }

        // Modo Lectura "Niebla"
        ReaderModeSheet(
            visible = showReaderMode,
            hazeState = hazeState,
            settings = settings,
            articleTitle = readerTitle,
            paragraphs = readerParagraphs,
            onClose = { showReaderMode = false }
        )

        TabSwitcherSheet(
            visible = showTabSwitcher && !showSettings,
            hazeState = hazeState,
            tabs = tabManager.tabs,
            activeTabId = tabManager.activeTabId,
            lastClosedTab = tabManager.lastClosedTab,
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
            onUndoCloseTab = { tabManager.undoCloseTab() },
            onDismissUndo = { tabManager.dismissUndoClose() },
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
                onOpenUrlInBrowser = { targetUrl ->
                    showSettings = false
                    tabManager.openNewTab(targetUrl, select = true)
                },
                onOpenOnboarding = {
                    showSettings = false
                    onOpenOnboarding()
                },
                onBack = { showSettings = false }
            )
        }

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
private fun SelectionActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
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
