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
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.View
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.frostbrowser.app.BuildConfig
import com.frostbrowser.app.MainActivity
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.FormResubmissionPrompt
import com.frostbrowser.app.browser.GeolocationPrompt
import com.frostbrowser.app.browser.HttpAuthPrompt
import com.frostbrowser.app.browser.InPageTranslator
import com.frostbrowser.app.browser.LongPressContextTarget
import com.frostbrowser.app.browser.PendingDownloadPrompt
import com.frostbrowser.app.browser.PrintOrPdfOutcome
import com.frostbrowser.app.browser.ReaderArticle
import com.frostbrowser.app.browser.SearchSuggestion
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.browser.TextSelectionInfo
import com.frostbrowser.app.browser.WebPdfPrinter
import com.frostbrowser.app.browser.WebPermissionPrompt
import com.frostbrowser.app.diagnostics.KiriLogger
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.AdBlockLevel
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.settings.ToolbarBehavior
import com.frostbrowser.app.ui.components.BookmarksSheet
import com.frostbrowser.app.ui.components.DownloadsSheet
import com.frostbrowser.app.ui.components.EditorialErrorPage
import com.frostbrowser.app.ui.components.FrostHomePage
import com.frostbrowser.app.ui.components.FrostedFloatingToolbar
import com.frostbrowser.app.ui.components.FrostedIcons
import com.frostbrowser.app.ui.components.FrostedPopupMenu
import com.frostbrowser.app.ui.components.HistorySheet
import com.frostbrowser.app.ui.components.LanguagePickerModal
import com.frostbrowser.app.ui.components.ReaderModeSheet
import com.frostbrowser.app.ui.components.SettingsScreen
import com.frostbrowser.app.ui.components.SiteInfoSheet
import com.frostbrowser.app.ui.components.TabPeekInfo
import com.frostbrowser.app.ui.components.TabSwitcherSheet
import com.frostbrowser.app.ui.components.UboLiteSheet
import com.frostbrowser.app.ui.components.WebViewHitTestSheet
import com.frostbrowser.app.ui.components.WhatsNewModal
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import com.frostbrowser.app.update.AppUpdater
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    httpAuthPrompt: HttpAuthPrompt? = null,
    formResubmissionPrompt: FormResubmissionPrompt? = null,
    customVideoView: View? = null,
    selectionInfo: TextSelectionInfo?,
    longPressTarget: LongPressContextTarget?,
    pendingDownloadPrompt: PendingDownloadPrompt? = null,
    onDismissSelection: () -> Unit,
    onDismissLongPress: () -> Unit,
    onDismissCustomVideo: () -> Unit = {},
    onResolveHttpAuth: (username: String?, password: String?) -> Unit = { _, _ -> },
    onResolveFormResubmission: (resend: Boolean) -> Unit = {},
    onConfirmDownload: (String) -> Unit = {},
    onDismissDownloadPrompt: () -> Unit = {},
    onResolveWebPermission: (Boolean) -> Unit,
    onResolveGeolocation: (Boolean) -> Unit,
    onExpandCompactBar: () -> Unit,
    onLaunchIncognitoTab: (String?) -> Unit = {},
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
    val translationScope = rememberCoroutineScope()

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
    var showWhatsNew by remember { mutableStateOf(false) }
    var whatsNewNotes by remember { mutableStateOf("") }
    var isFullscreen by remember { mutableStateOf(false) }

    var readerArticle by remember { mutableStateOf(ReaderArticle("", "", emptyList())) }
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

    LaunchedEffect(Unit) {
        if (settings.hasCompletedOnboarding && BuildConfig.VERSION_CODE > dataStore.lastSeenVersionCode) {
            whatsNewNotes = AppUpdater.fetchCurrentVersionNotes(context, localeManager.activeLocale)
            showWhatsNew = true
        }
    }

    DisposableEffect(isFullscreen, customVideoView) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullscreen || customVideoView != null) {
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
    val effectiveStyle = if (settings.previewFeaturesEnabled) settings.navBarStyle else NavBarStyle.PILL
    val isTopNav = settings.previewFeaturesEnabled && settings.navBarPosition == NavBarPosition.TOP
    val isCompactNow = isScrolledCompact && (!settings.previewFeaturesEnabled || settings.toolbarBehavior == ToolbarBehavior.HIDE_ON_SCROLL)

    LaunchedEffect(activeTab?.id, settings.chameleonTopBarEnabled) {
        if (activeTab != null && !isHomePage && settings.chameleonTopBarEnabled) {
            tabManager.detectChameleonTopColor(activeTab)
        }
    }

    val anyOverlayOpen = showTabSwitcher || showSettings || showReaderMode ||
        showSiteInfo || showUboPanel || showHistory || showBookmarks || showDownloads || showLanguageModal ||
        showWhatsNew || pendingDownloadPrompt != null || httpAuthPrompt != null ||
        formResubmissionPrompt != null || customVideoView != null

    BackHandler {
        when {
            customVideoView != null -> onDismissCustomVideo()
            pendingDownloadPrompt != null -> onDismissDownloadPrompt()
            httpAuthPrompt != null -> onResolveHttpAuth(null, null)
            formResubmissionPrompt != null -> onResolveFormResubmission(false)
            webPermissionPrompt != null -> onResolveWebPermission(false)
            geolocationPrompt != null -> onResolveGeolocation(false)
            longPressTarget != null -> onDismissLongPress()
            selectionInfo != null -> {
                activeTab?.webView?.clearSelectionAndActionMode()
                onDismissSelection()
            }
            showWhatsNew -> {
                dataStore.markVersionSeen(BuildConfig.VERSION_CODE)
                showWhatsNew = false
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
    val pdfSavedMsg = kiriStr("pdf_saved_downloads", R.string.pdf_saved_downloads)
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
                key(activeTab.id, activeTab.webViewGeneration) {
                    if (isHomePage) {
                        FrostHomePage(
                            settings = settings,
                            dataStore = dataStore,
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
                            val currentWebView = activeTab.webView
                            if (currentWebView != null) {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = {
                                        (currentWebView.parent as? ViewGroup)?.removeView(currentWebView)
                                        currentWebView
                                    },
                                    update = { webView ->
                                        activeTab.canGoBack = webView.canGoBack() || activeTab.startedOnFrostHome
                                        activeTab.canGoForward = webView.canGoForward()
                                    }
                                )
                            }
                            val pageError = activeTab.pageErrorMessage
                            if (pageError != null) {
                                EditorialErrorPage(
                                    url = activeTab.failedUrl ?: activeTab.url,
                                    errorCode = activeTab.pageErrorCode,
                                    errorMessage = pageError,
                                    onRetry = { tabManager.retryActiveTab() },
                                    onShare = { launchShare(activeTab.failedUrl ?: activeTab.url) }
                                )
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
                    .blumaLiquidGlass(
                        shape = CircleShape,
                        hazeState = hazeState,
                        glassStyle = pillStyle,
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
            val isClassicTop = isTopNav && effectiveStyle == NavBarStyle.CLASSIC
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
            val showBar = isHomePage || !isCompactNow
            val prevPeek = tabManager.peekRelativeTab(-1)?.let {
                TabPeekInfo(title = it.title, url = it.url, isPrivate = it.isPrivate)
            }
            val nextPeek = tabManager.peekRelativeTab(1)?.let {
                TabPeekInfo(title = it.title, url = it.url, isPrivate = it.isPrivate)
            }
            FrostedFloatingToolbar(
                visible = showBar,
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp.dp,
                glassOpacity = settings.glassOpacity,
                swipeToSwitchTabsEnabled = settings.swipeBarToSwitchTabs,
                showReloadButton = settings.showPillReloadButton,
                showTabsButton = settings.showPillTabsButton,
                url = activeTab.url,
                isPrivate = activeTab.isPrivate,
                isLoading = activeTab.isLoading,
                progress = activeTab.progress,
                tabCount = tabManager.tabs.size,
                prevTabPeek = prevPeek,
                nextTabPeek = nextPeek,
                blockedAdsCount = activeTab.blockedAdsCount,
                adBlockerEnabled = settings.adBlockerEnabled,
                isEditingUrl = isEditingUrl,
                suggestions = suggestions,
                findInPageVisible = findInPageVisible,
                findQuery = findQuery,
                findActiveMatch = activeTab.findActiveMatch,
                findTotalMatches = activeTab.findTotalMatches,
                isTranslating = activeTab.isTranslating,
                isPageTranslated = activeTab.isPageTranslated,
                showingOriginalTranslation = activeTab.showingOriginalTranslation,
                onToggleTranslationOriginal = {
                    val webView = activeTab.webView
                    if (webView != null && !activeTab.isTranslating && activeTab.isPageTranslated) {
                        val showOriginal = !activeTab.showingOriginalTranslation
                        InPageTranslator.showOriginal(webView, showOriginal)
                        activeTab.showingOriginalTranslation = showOriginal
                    }
                },
                onEditingUrlChange = { isEditingUrl = it },
                onUrlDraftChange = { urlDraft = it },
                onOpenSiteInfo = { showSiteInfo = true },
                onReloadOrStop = {
                    val webView = activeTab.webView
                    if (activeTab.isLoading) {
                        webView?.stopLoading()
                        activeTab.isLoading = false
                    } else if (activeTab.pageErrorMessage != null) {
                        tabManager.retryActiveTab()
                    } else {
                        webView?.reload()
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
                    .blumaLiquidGlass(
                        shape = CircleShape,
                        hazeState = hazeState,
                        glassStyle = pillStyle,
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
                        .blumaLiquidGlass(
                            shape = CircleShape,
                            hazeState = hazeState,
                            glassStyle = pillStyle,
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
                    val webView = activeTab.webView
                    if (activeTab.isLoading) {
                        webView?.stopLoading()
                        activeTab.isLoading = false
                    } else if (activeTab.pageErrorMessage != null) {
                        tabManager.retryActiveTab()
                    } else {
                        webView?.reload()
                    }
                },
                onToggleBookmark = {
                    val saved = dataStore.toggleBookmark(activeTab.url, activeTab.title)
                    Toast.makeText(context, if (saved) bookmarkAddedMsg else bookmarkRemovedMsg, Toast.LENGTH_SHORT).show()
                },
                onShareUrl = {
                    val shareTarget = if (isHomePage) "https://github.com/JHayDEr21/BLUMA-Browser" else activeTab.url
                    launchShare(shareTarget)
                },
                onFindInPage = { findInPageVisible = true },
                onReaderMode = {
                    tabManager.extractReaderArticle(activeTab) { article ->
                        readerArticle = article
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
                        tabManager.extractReaderArticle(activeTab) { article ->
                            val fullText = (listOf(article.title) + article.blocks.map { it.text })
                                .joinToString(". ")
                                .take(3800)
                            if (fullText.isNotBlank()) {
                                tts.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, "bluma_page_tts")
                            }
                        }
                    }
                },
                onPrintPdf = {
                    val webView = activeTab.webView
                    if (webView != null && !isHomePage) {
                        translationScope.launch {
                            when (val outcome = WebPdfPrinter.printOrExportPdf(context, webView, activeTab.title)) {
                                is PrintOrPdfOutcome.SavedFallbackPdf -> {
                                    dataStore.recordDownload(
                                        url = activeTab.url,
                                        fileName = outcome.saved.fileName,
                                        mimeType = outcome.saved.mimeType,
                                        downloadManagerId = -1L,
                                        localPath = outcome.saved.location
                                    )
                                    Toast.makeText(
                                        context,
                                        String.format(pdfSavedMsg, outcome.saved.fileName),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                PrintOrPdfOutcome.Failed -> {
                                    Toast.makeText(context, printErrMsg, Toast.LENGTH_SHORT).show()
                                }
                                PrintOrPdfOutcome.LaunchedSystemPrint -> Unit
                            }
                        }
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
                    if (tabManager.isIncognitoProcess) {
                        tabManager.openNewTab(isPrivate = true)
                    } else {
                        onLaunchIncognitoTab(null)
                    }
                },
                onToggleDesktopMode = { tabManager.toggleDesktopModeForActiveTab() },
                onToggleFullscreen = { isFullscreen = !isFullscreen },
                onTranslatePage = {
                    val webView = activeTab.webView
                    if (webView != null) {
                        if (activeTab.isPageTranslated) {
                            InPageTranslator.showOriginal(webView, false)
                            activeTab.showingOriginalTranslation = false
                        } else if (!activeTab.isTranslating) {
                            translationScope.launch {
                                activeTab.isTranslating = true
                                try {
                                    val result = InPageTranslator.translate(
                                        webView = webView,
                                        targetLanguage = localeManager.activeLocale
                                    )
                                    activeTab.isPageTranslated = result.translatedCount > 0
                                    activeTab.translatedTargetLang = localeManager.activeLocale
                                    if (result.translatedCount == 0) {
                                        Toast.makeText(
                                            context,
                                            localeManager.resolve("translate_error", R.string.translate_error),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } catch (error: org.json.JSONException) {
                                    KiriLogger.log("InPageTranslator", "Could not read page text for translation", error)
                                    Toast.makeText(
                                        context,
                                        localeManager.resolve("translate_error", R.string.translate_error),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } finally {
                                    activeTab.isTranslating = false
                                }
                            }
                        }
                    }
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
                    if (!isHomePage) activeTab.webView?.reload()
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
                        activeTab.webView?.reload()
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

        WebViewHitTestSheet(
            target = longPressTarget,
            hazeState = hazeState,
            settings = settings,
            onOpenNewTab = { url, isPrivate, select ->
                if (isPrivate && !tabManager.isIncognitoProcess) {
                    onLaunchIncognitoTab(url)
                } else {
                    tabManager.openNewTab(url, isPrivate = isPrivate, select = select)
                }
            },
            onSaveImage = { img ->
                tabManager.triggerDirectDownload(img, "image/*")
            },
            onDismiss = onDismissLongPress
        )

        if (activeTab != null) {
            SiteInfoSheet(
                visible = showSiteInfo,
                hazeState = hazeState,
                settings = settings,
                url = activeTab.url,
                certificate = activeTab.webView?.certificate,
                blockedAdsCount = activeTab.blockedAdsCount,
                desktopMode = activeTab.desktopMode,
                onToggleDesktopMode = { tabManager.toggleDesktopModeForActiveTab() },
                onToggleWebDarkening = {
                    settings.updateWebDarkeningEnabled(!settings.webDarkeningEnabled)
                    tabManager.applySettingsToAllTabs()
                },
                onToggleSiteShield = {
                    val host = runCatching { Uri.parse(activeTab.url).host }.getOrNull()
                    if (!host.isNullOrBlank()) {
                        settings.toggleSiteWhitelist(host)
                        if (!isHomePage) activeTab.webView?.reload()
                    }
                },
                onToggleJavaScript = {
                    settings.updateJavaScriptEnabled(!settings.javaScriptEnabled)
                    tabManager.applySettingsToAllTabs()
                    if (!isHomePage) activeTab.webView?.reload()
                },
                onTogglePopups = {
                    settings.updateBlockPopups(!settings.blockPopups)
                    tabManager.applySettingsToAllTabs()
                },
                onClearSiteData = {
                    tabManager.clearSiteData(activeTab.url)
                    if (!isHomePage) activeTab.webView?.reload()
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
                    if (!isHomePage) activeTab.webView?.reload()
                },
                onDismiss = { showUboPanel = false }
            )
        }

        ReaderModeSheet(
            visible = showReaderMode,
            hazeState = hazeState,
            settings = settings,
            dataStore = dataStore,
            article = readerArticle,
            onClose = { showReaderMode = false }
        )

        HistorySheet(
            visible = showHistory,
            hazeState = hazeState,
            dataStore = dataStore,
            onOpenUrl = { url -> tabManager.loadUrlInActiveTab(url) },
            onDismiss = { showHistory = false }
        )

        BookmarksSheet(
            visible = showBookmarks,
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
            hazeState = hazeState,
            settings = settings,
            dataStore = dataStore,
            onDismiss = { showDownloads = false }
        )

        LanguagePickerModal(
            visible = showLanguageModal,
            hazeState = hazeState,
            localeManager = localeManager,
            onDismiss = { showLanguageModal = false }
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
                if (tabManager.isIncognitoProcess) {
                    tabManager.openNewTab(isPrivate = true)
                } else {
                    onLaunchIncognitoTab(null)
                }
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
                onOpenReleaseNotes = {
                    translationScope.launch {
                        whatsNewNotes = AppUpdater.fetchCurrentVersionNotes(context, localeManager.activeLocale)
                        showWhatsNew = true
                    }
                },
                onBack = {
                    openLogsDirect = false
                    showSettings = false
                }
            )
        }

        WhatsNewModal(
            visible = showWhatsNew,
            hazeState = hazeState,
            settings = settings,
            notesText = whatsNewNotes,
            onDismiss = {
                dataStore.markVersionSeen(BuildConfig.VERSION_CODE)
                showWhatsNew = false
            }
        )

        customVideoView?.let { videoView ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        (videoView.parent as? ViewGroup)?.removeView(videoView)
                        videoView
                    }
                )
            }
        }

        httpAuthPrompt?.let { prompt ->
            FrostedHttpAuthDialog(
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                prompt = prompt,
                onSubmit = { user, pass -> onResolveHttpAuth(user, pass) },
                onCancel = { onResolveHttpAuth(null, null) }
            )
        }

        formResubmissionPrompt?.let {
            FrostedPermissionDialog(
                hazeState = hazeState,
                blurRadius = settings.blurRadiusDp,
                glassOpacity = settings.glassOpacity,
                title = kiriStr("form_resubmit_title", R.string.form_resubmit_title),
                message = kiriStr("form_resubmit_msg", R.string.form_resubmit_msg),
                allowLabel = kiriStr("form_resubmit_confirm", R.string.form_resubmit_confirm),
                denyLabel = kiriStr("cancel", R.string.cancel),
                onAllow = { onResolveFormResubmission(true) },
                onDeny = { onResolveFormResubmission(false) }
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
private fun FrostedHttpAuthDialog(
    hazeState: HazeState,
    blurRadius: Float,
    glassOpacity: Float,
    prompt: HttpAuthPrompt,
    onSubmit: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var username by remember(prompt) { mutableStateOf("") }
    var password by remember(prompt) { mutableStateOf("") }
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
                .padding(horizontal = 24.dp)
                .blumaLiquidGlass(
                    shape = dialogShape,
                    hazeState = hazeState,
                    glassStyle = style,
                    isDarkSurface = isDark
                )
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = dialogShape
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = kiriStr("http_auth_title", R.string.http_auth_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (prompt.realm.isNotBlank()) "${prompt.host} · ${prompt.realm}" else prompt.host,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(kiriStr("http_auth_user", R.string.http_auth_user)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(kiriStr("http_auth_pass", R.string.http_auth_pass)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(onClick = onCancel, shape = CircleShape) {
                    Text(kiriStr("cancel", R.string.cancel))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(onClick = { onSubmit(username, password) }, shape = CircleShape) {
                    Text(kiriStr("http_auth_sign_in", R.string.http_auth_sign_in))
                }
            }
        }
    }
}

@Composable
private fun PreDownloadRenameDialog(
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
                .blumaLiquidGlass(
                    shape = dialogShape,
                    hazeState = hazeState,
                    glassStyle = style,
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
                .blumaLiquidGlass(
                    shape = dialogShape,
                    hazeState = hazeState,
                    glassStyle = style,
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
