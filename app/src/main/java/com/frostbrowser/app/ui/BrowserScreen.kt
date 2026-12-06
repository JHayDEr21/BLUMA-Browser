package com.frostbrowser.app.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon as AndroidIcon
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.frostbrowser.app.MainActivity
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.GeolocationPrompt
import com.frostbrowser.app.browser.LongPressContextTarget
import com.frostbrowser.app.browser.PendingDownloadPrompt
import com.frostbrowser.app.browser.SearchSuggestion
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.browser.TextSelectionInfo
import com.frostbrowser.app.browser.WebPermissionPrompt
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.AdBlockLevel
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.SaferiEffectMode
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.components.BookmarksSheet
import com.frostbrowser.app.ui.components.DownloadsSheet
import com.frostbrowser.app.ui.components.FrostHomePage
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.FrostedIcons
import com.frostbrowser.app.ui.components.FrostedPopupMenu
import com.frostbrowser.app.ui.components.HistorySheet
import com.frostbrowser.app.ui.components.LanguagePickerModal
import com.frostbrowser.app.ui.components.ReaderModeSheet
import com.frostbrowser.app.ui.components.SettingsScreen
import com.frostbrowser.app.ui.components.SiteInfoSheet
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import com.frostbrowser.app.ui.components.UboLiteSheet
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.adaptiveLiquidGlass
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import java.util.Locale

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
    pendingDownloadPrompt: PendingDownloadPrompt? = null,
    onDismissSelection: () -> Unit,
    onDismissLongPress: () -> Unit,
    onConfirmDownload: (String) -> Unit = {},
    onDismissDownloadPrompt: () -> Unit = {},
    onResolveWebPermission: (Boolean) -> Unit,
    onResolveGeolocation: (Boolean) -> Unit,
    onExpandCompactBar: () -> Unit,
    onOpenOnboarding: () -> Unit = {},
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val settings = tabManager.settings
    val dataStore = tabManager.dataStore
    val localeManager = tabManager.localeManager
    val hazeState = rememberHazeState()

    LaunchedEffect(tabManager.activeTabId) {
        onDismissSelection()
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            tabManager.suspendIdleTabsIfNeeded()
        }
    }

    var showTabSwitcher by remember { mutableStateOf(false) }
    var showPopupMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var openLogsDirect by remember { mutableStateOf(false) }
    var showReaderMode by remember { mutableStateOf(false) }
    var showSiteInfo by remember { mutableStateOf(false) }
    var showUboPanel by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    var showLanguageModal by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    var readerTitle by remember { mutableStateOf("") }
    var readerParagraphs by remember { mutableStateOf<List<String>>(emptyList()) }
    var isEditingUrl by remember { mutableStateOf(false) }
    var urlDraft by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<SearchSuggestion>>(emptyList()) }
    var isPlaygroundEditing by remember { mutableStateOf(false) }
    var findInPageVisible by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }

    var edgeSwipeSide by remember { mutableStateOf<Int?>(null) }
    var edgeSwipeProgress by remember { mutableFloatStateOf(0f) }

    var ttsReady by remember { mutableStateOf(false) }
    var isTtsSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.getDefault()
                instance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { isTtsSpeaking = true }
                    override fun onDone(utteranceId: String?) { isTtsSpeaking = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { isTtsSpeaking = false }
                })
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    DisposableEffect(isFullscreen) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {}
    }

    LaunchedEffect(urlDraft, isEditingUrl, settings.searchSuggestionsEnabled) {
        if (!isEditingUrl || !settings.searchSuggestionsEnabled || urlDraft.trim().length < 2) {
            suggestions = emptyList()
            return@LaunchedEffect
        }
        delay(180L)
        suggestions = dataStore.querySuggestions(urlDraft)
    }

    val activeTab = tabManager.activeTab
    val isHomePage = activeTab?.url == TabManager.FROST_HOME_URL
    val styleMode = settings.browserStyleMode
    val effectiveStyle = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> if (settings.previewFeaturesEnabled) settings.navBarStyle else NavBarStyle.PILL
        BrowserStyleMode.MATERIAL_CLASSIC -> NavBarStyle.CLASSIC
        BrowserStyleMode.SAFERI_GLASS -> NavBarStyle.PILL
    }
    val isTopNav = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> settings.previewFeaturesEnabled && settings.navBarPosition == NavBarPosition.TOP
        BrowserStyleMode.MATERIAL_CLASSIC -> true
        BrowserStyleMode.SAFERI_GLASS -> false
    }
    val isCompactNow = when (styleMode) {
        BrowserStyleMode.MATERIAL_CLASSIC -> false
        BrowserStyleMode.SAFERI_GLASS -> isScrolledCompact
        BrowserStyleMode.BLUMA_DESIGN -> isScrolledCompact && (!settings.previewFeaturesEnabled || settings.toolbarBehavior == ToolbarBehavior.HIDE_ON_SCROLL)
    }

    LaunchedEffect(activeTab?.id, settings.chameleonTopBarEnabled) {
        if (activeTab != null && !isHomePage && settings.chameleonTopBarEnabled) {
            tabManager.detectChameleonTopColor(activeTab)
        }
    }

    val anyOverlayOpen = showTabSwitcher || showSettings || showReaderMode ||
        showSiteInfo || showUboPanel || showHistory || showBookmarks || showDownloads || showLanguageModal ||
        pendingDownloadPrompt != null

    BackHandler {
        when {
            pendingDownloadPrompt != null -> onDismissDownloadPrompt()
            webPermissionPrompt != null -> onResolveWebPermission(false)
            geolocationPrompt != null -> onResolveGeolocation(false)
            longPressTarget != null -> onDismissLongPress()
            selectionInfo != null -> {
                activeTab?.webView?.clearSelectionAndActionMode()
                onDismissSelection()
            }
            showLanguageModal -> showLanguageModal = false
            showSiteInfo -> showSiteInfo = false
            showUboPanel -> showUboPanel = false
            showDownloads -> showDownloads = false
            showHistory -> showHistory = false
            showBookmarks -> showBookmarks = false
            showReaderMode -> showReaderMode = false
            showSettings -> {
                openLogsDirect = false
                showSettings = false
            }
            showPopupMenu -> showPopupMenu = false
            showTabSwitcher -> showTabSwitcher = false
            isFullscreen -> isFullscreen = false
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
    var measuredTopBarDp by remember { mutableStateOf(0.dp) }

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
        animationSpec = KiriSpring.gentle(),
        label = "chameleonTopColor"
    )
    val statusBarSurfaceBg = when {
        anyOverlayOpen || isHomePage -> surfaceColor
        styleMode == BrowserStyleMode.MATERIAL_CLASSIC -> MaterialTheme.colorScheme.surfaceContainer
        isTopNav && effectiveStyle == NavBarStyle.CLASSIC && !isCompactNow -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> activeTab?.chameleonTopColor ?: surfaceColor
    }
    val useDarkStatusBarIcons = statusBarSurfaceBg.luminance() > 0.52f
    LaunchedEffect(useDarkStatusBarIcons, isFullscreen) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = useDarkStatusBarIcons
    }

    val scrollY = activeTab?.currentScrollY ?: 0
    val classicTopExpandedHeight = measuredTopBarDp
        .coerceAtLeast(statusBarHeightDp + 58.dp)
        .coerceAtLeast(0.dp)
    val pillTopExpandedHeight = (if (measuredTopBarDp > 0.dp) measuredTopBarDp + statusBarHeightDp + 6.dp else statusBarHeightDp + 68.dp)
        .coerceAtLeast(0.dp)

    val topContentPaddingDp by animateDpAsState(
        targetValue = when {
            styleMode == BrowserStyleMode.MATERIAL_CLASSIC && !isFullscreen -> classicTopExpandedHeight
            isHomePage || isFullscreen -> 0.dp
            isTopNav && effectiveStyle == NavBarStyle.CLASSIC ->
                if (!isCompactNow) classicTopExpandedHeight else 0.dp
            isTopNav && effectiveStyle == NavBarStyle.PILL ->
                if (!isCompactNow && scrollY <= 4) pillTopExpandedHeight else 0.dp
            !isTopNav && settings.chameleonTopBarEnabled && scrollY <= 4 -> statusBarHeightDp
            else -> 0.dp
        }.coerceAtLeast(0.dp),
        animationSpec = KiriSpring.noBouncy(),
        label = "webTopPadding"
    )

    val copiedTextMsg = kiriStr("selection_copied", R.string.selection_copied)
    val copiedLinkMsg = kiriStr("menu_copied_link", R.string.menu_copied_link)
    val ttsUnavailableMsg = kiriStr("selection_tts_unavailable", R.string.selection_tts_unavailable)
    val shareTitle = kiriStr("menu_share", R.string.menu_share)
    val launchShare: (String) -> Unit = { targetUrl ->
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, targetUrl)
            }
            context.startActivity(Intent.createChooser(intent, shareTitle))
        }
    }
    val dataClearedMsg = kiriStr("privacy_data_cleared", R.string.privacy_data_cleared)
    val addedHomeMsg = kiriStr("menu_added_home", R.string.menu_added_home)
    val shortcutPinnedMsg = kiriStr("menu_shortcut_pinned", R.string.menu_shortcut_pinned)
    val bookmarkAddedMsg = kiriStr("menu_bookmark_added", R.string.menu_bookmark_added)
    val bookmarkRemovedMsg = kiriStr("menu_bookmark_removed", R.string.menu_bookmark_removed)
    val printErrMsg = kiriStr("menu_print_unavailable", R.string.menu_print_unavailable)
    val uboQuickHighMsg = kiriStr("ubo_quick_high_msg", R.string.ubo_quick_high_msg)
    val uboQuickLowMsg = kiriStr("ubo_quick_low_msg", R.string.ubo_quick_low_msg)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedChameleonColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topContentPaddingDp.coerceAtLeast(0.dp))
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
                            onOpenLanguagePicker = { showLanguageModal = true },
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
                        Box(modifier = Modifier.fillMaxSize()) {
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
                            val pageError = activeTab.pageErrorMessage
                            if (pageError != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 420.dp)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .border(
                                                width = 0.8.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(26.dp)
                                            )
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = FrostedIcons.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Text(
                                            text = kiriStr("offline_error_title", R.string.offline_error_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${activeTab.url}\n$pageError",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    activeTab.pageErrorMessage = null
                                                    activeTab.webView.reload()
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = kiriStr("offline_error_retry", R.string.offline_error_retry),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { launchShare(activeTab.url) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = kiriStr("offline_error_share", R.string.offline_error_share),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isHomePage && !anyOverlayOpen && activeTab != null) {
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

        val animatedEdgeOffset by animateDpAsState(
            targetValue = if (edgeSwipeSide != null) (edgeSwipeProgress.coerceAtMost(1f) * 28f).dp else 0.dp,
            animationSpec = KiriSpring.bouncy(),
            label = "edgeSwipeOffset"
        )
        AnimatedVisibility(
            visible = edgeSwipeSide != null && edgeSwipeProgress > 0.1f,
            enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.7f, animationSpec = KiriSpring.Bouncy),
            exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.7f),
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
            val isDarkEdge = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .offset(x = if (edgeSwipeSide == -1) animatedEdgeOffset else -animatedEdgeOffset)
                    .size(46.dp)
                    .adaptiveLiquidGlass(
                        styleMode = styleMode,
                        saferiEffectMode = settings.saferiEffectMode,
                        shape = CircleShape,
                        hazeState = hazeState,
                        glassStyle = pillStyle,
                        solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        isDarkSurface = isDarkEdge
                    )
                    .border(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (edgeSwipeSide == -1) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = if (edgeSwipeProgress >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (!isHomePage && !anyOverlayOpen && !isFullscreen) {
            val isClassicTop = styleMode == BrowserStyleMode.MATERIAL_CLASSIC || (isTopNav && effectiveStyle == NavBarStyle.CLASSIC)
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
                            progressive = HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f)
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
        } else if (!isFullscreen) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .align(Alignment.TopCenter)
            )
        }

        if (!isHomePage && !anyOverlayOpen &&
            (pullToRefreshState.distanceFraction > 0.02f || isPullRefreshing)
        ) {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isPullRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (statusBarHeightDp + if (isTopNav) 66.dp else 10.dp).coerceAtLeast(0.dp)),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (activeTab != null && !anyOverlayOpen && !isFullscreen && !(isHomePage && isPlaygroundEditing && settings.previewFeaturesEnabled)) {
            val showBar = isHomePage || styleMode == BrowserStyleMode.MATERIAL_CLASSIC || styleMode == BrowserStyleMode.SAFERI_GLASS || !isCompactNow
            FrostedFloatingToolbar(
                styleMode = styleMode,
                previewFeaturesEnabled = settings.previewFeaturesEnabled,
                navBarStyle = settings.navBarStyle,
                navBarPosition = settings.navBarPosition,
                saferiEffectMode = settings.saferiEffectMode,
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
                suggestions = suggestions,
                findInPageVisible = findInPageVisible,
                findQuery = findQuery,
                findActiveMatch = activeTab.findActiveMatch,
                findTotalMatches = activeTab.findTotalMatches,
                onEditingUrlChange = { isEditingUrl = it },
                onUrlDraftChange = { urlDraft = it },
                onExpandFromCompact = onExpandCompactBar,
                onOpenSiteInfo = { showSiteInfo = true },
                onGoHome = {
                    onExpandCompactBar()
                    tabManager.loadUrlInActiveTab(TabManager.FROST_HOME_URL)
                },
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
                onOpenNewTab = {
                    onExpandCompactBar()
                    tabManager.openNewTab()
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
                onExpandedBarHeightDp = { measuredTopBarDp = it },
                showBlumaGestureHint = !settings.blumaGestureHintDismissed,
                onDismissBlumaGestureHint = { settings.dismissBlumaGestureHint() },
                modifier = Modifier.align(
                    if (isTopNav) Alignment.TopCenter else Alignment.BottomCenter
                )
            )
        }

        AnimatedVisibility(
            visible = isFullscreen && !anyOverlayOpen,
            enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.85f, animationSpec = KiriSpring.Standard),
            exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            val pillColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
            val pillStyle = remember(pillColor) {
                HazeStyle(backgroundColor = pillColor, tint = HazeTint(pillColor), blurRadius = 16.dp)
            }
            val isDarkFs = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            Row(
                modifier = Modifier
                    .adaptiveLiquidGlass(
                        styleMode = styleMode,
                        saferiEffectMode = settings.saferiEffectMode,
                        shape = CircleShape,
                        hazeState = hazeState,
                        glassStyle = pillStyle,
                        solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        isDarkSurface = isDarkFs
                    )
                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                    .clickable { isFullscreen = false }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = kiriStr("nav_exit_fullscreen", R.string.nav_exit_fullscreen),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        AnimatedVisibility(
            visible = selectionInfo != null && !isHomePage && !anyOverlayOpen,
            enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.88f, animationSpec = KiriSpring.Standard),
            exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.90f),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            selectionInfo?.let { sel ->
                val targetYDp = (topContentPaddingDp + sel.topDp.dp - 62.dp)
                    .coerceAtLeast(statusBarHeightDp + 12.dp)
                    .coerceAtLeast(0.dp)
                val pillColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (settings.glassOpacity + 0.08f).coerceIn(0.4f, 0.96f))
                val pillStyle = remember(pillColor, settings.blurRadiusDp) {
                    HazeStyle(
                        backgroundColor = pillColor,
                        tint = HazeTint(pillColor),
                        blurRadius = settings.blurRadiusDp.coerceAtLeast(14f).dp
                    )
                }
                val isDarkSel = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                Row(
                    modifier = Modifier
                        .padding(top = targetYDp.coerceAtLeast(0.dp), start = 12.dp, end = 12.dp)
                        .adaptiveLiquidGlass(
                            styleMode = styleMode,
                            saferiEffectMode = settings.saferiEffectMode,
                            shape = CircleShape,
                            hazeState = hazeState,
                            glassStyle = pillStyle,
                            solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            isDarkSurface = isDarkSel
                        )
                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SelectionActionChip(FrostedIcons.Copy, kiriStr("selection_copy", R.string.selection_copy)) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Text", sel.text))
                        Toast.makeText(context, copiedTextMsg, Toast.LENGTH_SHORT).show()
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                    }
                    SelectionActionChip(Icons.Filled.Search, kiriStr("selection_search", R.string.selection_search)) {
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                        tabManager.openNewTab(sel.text, select = !settings.openLinksInBackground)
                    }
                    SelectionActionChip(FrostedIcons.Share, kiriStr("selection_share", R.string.selection_share)) {
                        runCatching {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, sel.text)
                            }
                            context.startActivity(Intent.createChooser(intent, shareTitle))
                        }
                        activeTab?.webView?.clearSelectionAndActionMode()
                        onDismissSelection()
                    }
                    SelectionActionChip(FrostedIcons.SelectAll, kiriStr("selection_select_all", R.string.selection_select_all)) {
                        tabManager.selectAllInActiveTab()
                    }
                    SelectionActionChip(FrostedIcons.VolumeUp, kiriStr("selection_read_aloud", R.string.selection_read_aloud)) {
                        if (ttsReady) {
                            tts.speak(sel.text, TextToSpeech.QUEUE_FLUSH, null, "kiri_tts")
                        } else {
                            Toast.makeText(context, ttsUnavailableMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        if (activeTab != null && !anyOverlayOpen) {
            FrostedPopupMenu(
                visible = showPopupMenu,
                styleMode = styleMode,
                saferiEffectMode = settings.saferiEffectMode,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp.dp,
                glassOpacity = settings.glassOpacity,
                navBarPosition = if (isTopNav) NavBarPosition.TOP else NavBarPosition.BOTTOM,
                tabCount = tabManager.tabs.size,
                isWebPage = !isHomePage,
                isLoading = activeTab.isLoading,
                canGoForward = activeTab.canGoForward,
                isBookmarked = !isHomePage && dataStore.isBookmarked(activeTab.url),
                isSpeaking = isTtsSpeaking,
                adBlockerEnabled = settings.adBlockerEnabled,
                blockedAdsCount = activeTab.blockedAdsCount,
                blockImagesMode = settings.blockImagesMode,
                desktopMode = activeTab.desktopMode,
                isFullscreen = isFullscreen,
                onDismiss = { showPopupMenu = false },
                onOpenTabSwitcher = {
                    tabManager.captureAllPreviews()
                    showPopupMenu = false
                    showTabSwitcher = true
                },
                onForward = { tabManager.goForwardInActiveTab() },
                onReloadOrStop = {
                    if (activeTab.isLoading) {
                        activeTab.webView.stopLoading()
                        activeTab.isLoading = false
                    } else {
                        activeTab.webView.reload()
                    }
                },
                onToggleBookmark = {
                    val saved = dataStore.toggleBookmark(activeTab.url, activeTab.title)
                    Toast.makeText(context, if (saved) bookmarkAddedMsg else bookmarkRemovedMsg, Toast.LENGTH_SHORT).show()
                },
                onShareUrl = {
                    val shareTarget = if (isHomePage) "https://github.com/JHayDEr21/KIRI-Browser" else activeTab.url
                    launchShare(shareTarget)
                },
                onFindInPage = { findInPageVisible = true },
                onReaderMode = {
                    tabManager.extractReaderArticle(activeTab) { title, paragraphs ->
                        readerTitle = title
                        readerParagraphs = paragraphs
                        showReaderMode = true
                    }
                },
                onListenPage = {
                    if (isTtsSpeaking) {
                        tts.stop()
                        isTtsSpeaking = false
                    } else if (!ttsReady) {
                        Toast.makeText(context, ttsUnavailableMsg, Toast.LENGTH_SHORT).show()
                    } else {
                        tabManager.extractReaderArticle(activeTab) { title, paragraphs ->
                            val fullText = (listOf(title) + paragraphs).joinToString(". ").take(3800)
                            if (fullText.isNotBlank()) {
                                tts.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, "bluma_page_tts")
                            }
                        }
                    }
                },
                onPrintPdf = {
                    val pm = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (pm != null && !isHomePage) {
                        val jobName = activeTab.title.ifBlank { "Bluma Page" }
                        val adapter = activeTab.webView.createPrintDocumentAdapter(jobName)
                        pm.print(jobName, adapter, PrintAttributes.Builder().build())
                    } else {
                        Toast.makeText(context, printErrMsg, Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenSiteInfo = { showSiteInfo = true },
                onNewTab = {
                    onExpandCompactBar()
                    tabManager.openNewTab()
                },
                onNewPrivateTab = {
                    onExpandCompactBar()
                    tabManager.openNewTab(isPrivate = true)
                },
                onToggleDesktopMode = { tabManager.toggleDesktopModeForActiveTab() },
                onToggleFullscreen = { isFullscreen = !isFullscreen },
                onTranslatePage = {
                    val targetLang = localeManager.activeLocale.let { if (it == "custom") "en" else it }
                    val translateUrl = "https://translate.google.com/translate?sl=auto&tl=$targetLang&u=${Uri.encode(activeTab.url)}"
                    tabManager.loadUrlInActiveTab(translateUrl)
                },
                onAddToBlumaHome = {
                    settings.addShortcut(activeTab.title.ifBlank { activeTab.url }, activeTab.url)
                    Toast.makeText(context, addedHomeMsg, Toast.LENGTH_SHORT).show()
                },
                onAddToLauncher = {
                    val sm = context.getSystemService(ShortcutManager::class.java)
                    if (sm != null && sm.isRequestPinShortcutSupported) {
                        val launchIntent = Intent(context, MainActivity::class.java).apply {
                            action = Intent.ACTION_VIEW
                            data = Uri.parse(activeTab.url)
                        }
                        val pinInfo = ShortcutInfo.Builder(context, "bluma_${activeTab.url.hashCode()}")
                            .setShortLabel(activeTab.title.ifBlank { activeTab.url }.take(24))
                            .setIcon(AndroidIcon.createWithResource(context, R.mipmap.ic_launcher))
                            .setIntent(launchIntent)
                            .build()
                        sm.requestPinShortcut(pinInfo, null)
                        Toast.makeText(context, shortcutPinnedMsg, Toast.LENGTH_SHORT).show()
                    }
                },
                onViewSource = {
                    tabManager.openNewTab("view-source:${activeTab.url}", isPrivate = activeTab.isPrivate, select = true)
                },
                onToggleBlockImages = {
                    settings.updateBlockImagesMode(!settings.blockImagesMode)
                    tabManager.applySettingsToAllTabs()
                    if (!isHomePage) activeTab.webView.reload()
                },
                onOpenDownloads = { showDownloads = true },
                onOpenHistory = { showHistory = true },
                onOpenBookmarks = { showBookmarks = true },
                onOpenUboPanel = { showUboPanel = true },
                onQuickToggleUboHighLow = {
                    val nextLevel = if (settings.adBlockLevel == AdBlockLevel.HIGH) {
                        AdBlockLevel.LOW
                    } else {
                        AdBlockLevel.HIGH
                    }
                    settings.updateAdBlockerEnabled(true)
                    settings.updateAdBlockLevel(nextLevel)
                    Toast.makeText(
                        context,
                        if (nextLevel == AdBlockLevel.HIGH) uboQuickHighMsg else uboQuickLowMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                    if (!isHomePage) {
                        activeTab.webView.reload()
                    }
                },
                developerMode = settings.developerMode,
                onOpenLogs = {
                    openLogsDirect = true
                    showSettings = true
                },
                onOpenSettings = {
                    openLogsDirect = false
                    showSettings = true
                }
            )
        }

        AnimatedVisibility(
            visible = longPressTarget != null,
            enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.90f, animationSpec = KiriSpring.Standard),
            exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.92f)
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
                    val lpShape = RoundedCornerShape(28.dp)
                    val isDarkLp = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp)
                            .adaptiveLiquidGlass(
                                styleMode = styleMode,
                                saferiEffectMode = settings.saferiEffectMode,
                                shape = lpShape,
                                hazeState = hazeState,
                                glassStyle = cardStyle,
                                solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                isDarkSurface = isDarkLp
                            )
                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), lpShape)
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
                            ContextActionRow(Icons.Filled.Add, kiriStr("ctx_open_new_tab", R.string.ctx_open_new_tab)) {
                                onDismissLongPress()
                                tabManager.openNewTab(link, select = true)
                            }
                            ContextActionRow(FrostedIcons.Grid, kiriStr("ctx_open_bg_tab", R.string.ctx_open_bg_tab)) {
                                onDismissLongPress()
                                tabManager.openNewTab(link, select = false)
                            }
                            ContextActionRow(FrostedIcons.Incognito, kiriStr("ctx_open_private_tab", R.string.ctx_open_private_tab)) {
                                onDismissLongPress()
                                tabManager.openNewTab(link, isPrivate = true, select = true)
                            }
                        }
                        val copyOrShareUrl = target.linkUrl ?: target.imageUrl
                        if (copyOrShareUrl != null) {
                            ContextActionRow(FrostedIcons.Copy, kiriStr("ctx_copy_link", R.string.ctx_copy_link)) {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("URL", copyOrShareUrl))
                                Toast.makeText(context, copiedLinkMsg, Toast.LENGTH_SHORT).show()
                                onDismissLongPress()
                            }
                        }
                        target.imageUrl?.let { img ->
                            ContextActionRow(FrostedIcons.Wallpaper, kiriStr("ctx_download_image", R.string.ctx_download_image)) {
                                tabManager.triggerDirectDownload(img, "image/*")
                                onDismissLongPress()
                            }
                        }
                        if (copyOrShareUrl != null) {
                            ContextActionRow(FrostedIcons.Share, kiriStr("ctx_share", R.string.ctx_share)) {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, copyOrShareUrl)
                                    }
                                    context.startActivity(Intent.createChooser(intent, shareTitle))
                                }
                                onDismissLongPress()
                            }
                        }
                    }
                }
            }
        }

        if (activeTab != null) {
            SiteInfoSheet(
                visible = showSiteInfo,
                hazeState = hazeState,
                settings = settings,
                url = activeTab.url,
                certificate = activeTab.webView.certificate,
                blockedAdsCount = activeTab.blockedAdsCount,
                onToggleSiteShield = {
                    val host = runCatching { Uri.parse(activeTab.url).host }.getOrNull()
                    if (!host.isNullOrBlank()) {
                        settings.toggleSiteWhitelist(host)
                        if (!isHomePage) activeTab.webView.reload()
                    }
                },
                onToggleJavaScript = {
                    settings.updateJavaScriptEnabled(!settings.javaScriptEnabled)
                    tabManager.applySettingsToAllTabs()
                    if (!isHomePage) activeTab.webView.reload()
                },
                onTogglePopups = {
                    settings.updateBlockPopups(!settings.blockPopups)
                    tabManager.applySettingsToAllTabs()
                },
                onClearSiteData = {
                    tabManager.clearSiteData(activeTab.url)
                    if (!isHomePage) activeTab.webView.reload()
                },
                onDismiss = { showSiteInfo = false }
            )

            UboLiteSheet(
                visible = showUboPanel,
                hazeState = hazeState,
                settings = settings,
                url = activeTab.url,
                blockedAdsCount = activeTab.blockedAdsCount,
                onToggleGlobalShield = {
                    settings.updateAdBlockerEnabled(!settings.adBlockerEnabled)
                },
                onToggleSiteShield = {
                    val host = runCatching { Uri.parse(activeTab.url).host }.getOrNull()
                    if (!host.isNullOrBlank()) {
                        settings.toggleSiteWhitelist(host)
                    }
                },
                onReloadPage = {
                    if (!isHomePage) activeTab.webView.reload()
                },
                onDismiss = { showUboPanel = false }
            )
        }

        ReaderModeSheet(
            visible = showReaderMode,
            hazeState = hazeState,
            settings = settings,
            articleTitle = readerTitle,
            paragraphs = readerParagraphs,
            onClose = { showReaderMode = false }
        )

        HistorySheet(
            visible = showHistory,
            styleMode = styleMode,
            saferiEffectMode = settings.saferiEffectMode,
            hazeState = hazeState,
            dataStore = dataStore,
            onOpenUrl = { url -> tabManager.loadUrlInActiveTab(url) },
            onDismiss = { showHistory = false }
        )

        BookmarksSheet(
            visible = showBookmarks,
            styleMode = styleMode,
            saferiEffectMode = settings.saferiEffectMode,
            hazeState = hazeState,
            dataStore = dataStore,
            currentUrl = activeTab?.url,
            currentTitle = activeTab?.title,
            canAddCurrent = activeTab != null && !isHomePage,
            onOpenUrl = { url -> tabManager.loadUrlInActiveTab(url) },
            onDismiss = { showBookmarks = false }
        )

        DownloadsSheet(
            visible = showDownloads,
            styleMode = styleMode,
            saferiEffectMode = settings.saferiEffectMode,
            hazeState = hazeState,
            settings = settings,
            dataStore = dataStore,
            onDismiss = { showDownloads = false }
        )

        LanguagePickerModal(
            visible = showLanguageModal,
            styleMode = styleMode,
            saferiEffectMode = settings.saferiEffectMode,
            hazeState = hazeState,
            localeManager = localeManager,
            onDismiss = { showLanguageModal = false }
        )

        TabSwitcherSheet(
            visible = showTabSwitcher && !showSettings,
            styleMode = styleMode,
            saferiEffectMode = settings.saferiEffectMode,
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
            enter = fadeIn(KiriSpring.Standard) + slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = KiriSpring.standard()),
            exit = fadeOut(KiriSpring.Tight) + slideOutHorizontally(targetOffsetX = { it / 4 })
        ) {
            SettingsScreen(
                settings = settings,
                openLogsInitially = openLogsDirect,
                onSettingsApplied = { tabManager.applySettingsToAllTabs() },
                onClearBrowsingData = {
                    tabManager.clearBrowsingData()
                    Toast.makeText(context, dataClearedMsg, Toast.LENGTH_SHORT).show()
                },
                onOpenPlaygroundEdit = {
                    openLogsDirect = false
                    showSettings = false
                    tabManager.loadUrlInActiveTab(TabManager.FROST_HOME_URL)
                    isPlaygroundEditing = true
                },
                onOpenUrlInBrowser = { targetUrl ->
                    openLogsDirect = false
                    showSettings = false
                    tabManager.openNewTab(targetUrl, select = true)
                },
                onOpenOnboarding = {
                    openLogsDirect = false
                    showSettings = false
                    onOpenOnboarding()
                },
                onBack = {
                    openLogsDirect = false
                    showSettings = false
                }
            )
        }

        webPermissionPrompt?.let { prompt ->
            val cameraLabel = kiriStr("perm_camera", R.string.perm_camera)
            val micLabel = kiriStr("perm_microphone", R.string.perm_microphone)
            val mediaLabel = kiriStr("perm_media", R.string.perm_media)
            val labels = remember(prompt, cameraLabel, micLabel, mediaLabel) {
                prompt.request.resources.map {
                    when (it) {
                        PermissionRequest.RESOURCE_VIDEO_CAPTURE -> cameraLabel
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE -> micLabel
                        else -> mediaLabel
                    }
                }.distinct().joinToString(" & ")
            }
            FrostedPermissionDialog(
                styleMode = styleMode,
                saferiEffectMode = settings.saferiEffectMode,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                title = kiriFmt("perm_media_title", R.string.perm_media_title, labels),
                message = kiriFmt("perm_media_msg", R.string.perm_media_msg, prompt.origin, labels),
                allowLabel = kiriStr("perm_allow", R.string.perm_allow),
                denyLabel = kiriStr("perm_deny", R.string.perm_deny),
                onAllow = { onResolveWebPermission(true) },
                onDeny = { onResolveWebPermission(false) }
            )
        }

        geolocationPrompt?.let { prompt ->
            FrostedPermissionDialog(
                styleMode = styleMode,
                saferiEffectMode = settings.saferiEffectMode,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                title = kiriStr("perm_location_title", R.string.perm_location_title),
                message = kiriFmt("perm_location_msg", R.string.perm_location_msg, prompt.origin),
                allowLabel = kiriStr("perm_allow", R.string.perm_allow),
                denyLabel = kiriStr("perm_deny", R.string.perm_deny),
                onAllow = { onResolveGeolocation(true) },
                onDeny = { onResolveGeolocation(false) }
            )
        }

        pendingDownloadPrompt?.let { prompt ->
            PreDownloadRenameDialog(
                styleMode = styleMode,
                saferiEffectMode = settings.saferiEffectMode,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                prompt = prompt,
                onConfirm = onConfirmDownload,
                onDismiss = onDismissDownloadPrompt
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
private fun PreDownloadRenameDialog(
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    blurRadius: Float,
    glassOpacity: Float,
    prompt: PendingDownloadPrompt,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var fileNameDraft by remember(prompt) { mutableStateOf(prompt.suggestedFileName) }
    val sourceHost = remember(prompt.download.url) {
        runCatching { Uri.parse(prompt.download.url).host }.getOrNull().orEmpty()
    }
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
    val dialogShape = RoundedCornerShape(28.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .adaptiveLiquidGlass(
                    styleMode = styleMode,
                    saferiEffectMode = saferiEffectMode,
                    shape = dialogShape,
                    hazeState = hazeState,
                    glassStyle = style,
                    solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    isDarkSurface = isDark
                )
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = dialogShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = kiriStr("download_prompt_title", R.string.download_prompt_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (sourceHost.isNotBlank()) {
                Text(
                    text = sourceHost,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedTextField(
                value = fileNameDraft,
                onValueChange = { fileNameDraft = it },
                label = { Text(kiriStr("download_prompt_name_label", R.string.download_prompt_name_label)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                    Text(kiriStr("cancel", R.string.cancel))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onConfirm(fileNameDraft) },
                    enabled = fileNameDraft.isNotBlank(),
                    shape = CircleShape
                ) {
                    Text(kiriStr("download_prompt_confirm", R.string.download_prompt_confirm))
                }
            }
        }
    }
}

@Composable
private fun FrostedPermissionDialog(
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    blurRadius: Float,
    glassOpacity: Float,
    title: String,
    message: String,
    allowLabel: String,
    denyLabel: String,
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
    val dialogShape = RoundedCornerShape(28.dp)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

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
                .adaptiveLiquidGlass(
                    styleMode = styleMode,
                    saferiEffectMode = saferiEffectMode,
                    shape = dialogShape,
                    hazeState = hazeState,
                    glassStyle = style,
                    solidFallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    isDarkSurface = isDark
                )
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = dialogShape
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
                    Text(denyLabel)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(onClick = onAllow, shape = CircleShape) {
                    Text(allowLabel)
                }
            }
        }
    }
}
