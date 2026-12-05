package com.frostbrowser.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrostedPopupMenu(
    visible: Boolean,
    styleMode: BrowserStyleMode,
    hazeState: HazeState,
    blurRadius: Dp,
    glassOpacity: Float,
    navBarPosition: NavBarPosition,
    tabCount: Int,
    isWebPage: Boolean,
    isLoading: Boolean,
    canGoForward: Boolean,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    adBlockerEnabled: Boolean,
    blockedAdsCount: Int,
    blockImagesMode: Boolean,
    desktopMode: Boolean,
    isFullscreen: Boolean,
    onDismiss: () -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShareUrl: () -> Unit,
    onFindInPage: () -> Unit,
    onReaderMode: () -> Unit,
    onListenPage: () -> Unit,
    onPrintPdf: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onTranslatePage: () -> Unit,
    onAddToKiriHome: () -> Unit,
    onAddToLauncher: () -> Unit,
    onViewSource: () -> Unit,
    onToggleBlockImages: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onToggleAdBlocker: () -> Unit,
    developerMode: Boolean = false,
    onOpenLogs: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    if (styleMode == BrowserStyleMode.SAFARI_GLASS) {
        if (!visible) return
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            sheetMaxWidth = 540.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
            scrimColor = Color.Black.copy(alpha = 0.28f),
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuContentBody(
                    isClassicVertical = false,
                    isSafariSheet = true,
                    tabCount = tabCount,
                    isWebPage = isWebPage,
                    isLoading = isLoading,
                    canGoForward = canGoForward,
                    isBookmarked = isBookmarked,
                    isSpeaking = isSpeaking,
                    adBlockerEnabled = adBlockerEnabled,
                    blockedAdsCount = blockedAdsCount,
                    blockImagesMode = blockImagesMode,
                    desktopMode = desktopMode,
                    isFullscreen = isFullscreen,
                    developerMode = developerMode,
                    onDismiss = onDismiss,
                    onOpenTabSwitcher = onOpenTabSwitcher,
                    onForward = onForward,
                    onReloadOrStop = onReloadOrStop,
                    onToggleBookmark = onToggleBookmark,
                    onShareUrl = onShareUrl,
                    onFindInPage = onFindInPage,
                    onReaderMode = onReaderMode,
                    onListenPage = onListenPage,
                    onPrintPdf = onPrintPdf,
                    onNewTab = onNewTab,
                    onNewPrivateTab = onNewPrivateTab,
                    onToggleDesktopMode = onToggleDesktopMode,
                    onToggleFullscreen = onToggleFullscreen,
                    onTranslatePage = onTranslatePage,
                    onAddToKiriHome = onAddToKiriHome,
                    onAddToLauncher = onAddToLauncher,
                    onViewSource = onViewSource,
                    onToggleBlockImages = onToggleBlockImages,
                    onOpenDownloads = onOpenDownloads,
                    onOpenHistory = onOpenHistory,
                    onOpenBookmarks = onOpenBookmarks,
                    onToggleAdBlocker = onToggleAdBlocker,
                    onOpenLogs = onOpenLogs,
                    onOpenSettings = onOpenSettings
                )
            }
        }
        return
    }

    val isClassicMode = styleMode == BrowserStyleMode.CHROMIUM_CLASSIC
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveAlpha = if (isClassicMode) 0.98f else (glassOpacity + 0.08f).coerceIn(0.72f, 0.96f)
    val glassColor = surfaceHigh.copy(alpha = effectiveAlpha)
    val glassStyle = remember(glassColor, blurRadius) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = blurRadius
        )
    }

    val isTop = isClassicMode || navBarPosition == NavBarPosition.TOP
    val origin = if (isTop) TransformOrigin(0.92f, 0f) else TransformOrigin(0.92f, 1f)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) +
            scaleIn(initialScale = 0.88f, transformOrigin = origin, animationSpec = KiriSpring.Standard),
        exit = fadeOut(KiriSpring.Tight) +
            scaleOut(targetScale = 0.92f, transformOrigin = origin)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            val topGap = if (isTop) (if (isClassicMode) 56.dp else 68.dp) else 12.dp
            val bottomGap = if (isTop) 12.dp else 78.dp
            val maxMenuHeight = (maxHeight - topGap - bottomGap).coerceAtLeast(220.dp)
            val anchorModifier = if (isTop) {
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = topGap, bottom = bottomGap)
            } else {
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, top = topGap, bottom = bottomGap)
            }

            val cardShape = RoundedCornerShape(if (isClassicMode) 18.dp else 28.dp)
            val surfaceBgModifier = if (isClassicMode) {
                Modifier.background(glassColor)
            } else {
                Modifier.hazeEffect(state = hazeState, style = glassStyle)
            }

            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                Column(
                    modifier = anchorModifier
                        .widthIn(min = if (isClassicMode) 256.dp else 296.dp, max = 336.dp)
                        .heightIn(max = maxMenuHeight)
                        .clip(cardShape)
                        .then(surfaceBgModifier)
                        .border(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            shape = cardShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MenuContentBody(
                        isClassicVertical = isClassicMode,
                        isSafariSheet = false,
                        tabCount = tabCount,
                        isWebPage = isWebPage,
                        isLoading = isLoading,
                        canGoForward = canGoForward,
                        isBookmarked = isBookmarked,
                        isSpeaking = isSpeaking,
                        adBlockerEnabled = adBlockerEnabled,
                        blockedAdsCount = blockedAdsCount,
                        blockImagesMode = blockImagesMode,
                        desktopMode = desktopMode,
                        isFullscreen = isFullscreen,
                        developerMode = developerMode,
                        onDismiss = onDismiss,
                        onOpenTabSwitcher = onOpenTabSwitcher,
                        onForward = onForward,
                        onReloadOrStop = onReloadOrStop,
                        onToggleBookmark = onToggleBookmark,
                        onShareUrl = onShareUrl,
                        onFindInPage = onFindInPage,
                        onReaderMode = onReaderMode,
                        onListenPage = onListenPage,
                        onPrintPdf = onPrintPdf,
                        onNewTab = onNewTab,
                        onNewPrivateTab = onNewPrivateTab,
                        onToggleDesktopMode = onToggleDesktopMode,
                        onToggleFullscreen = onToggleFullscreen,
                        onTranslatePage = onTranslatePage,
                        onAddToKiriHome = onAddToKiriHome,
                        onAddToLauncher = onAddToLauncher,
                        onViewSource = onViewSource,
                        onToggleBlockImages = onToggleBlockImages,
                        onOpenDownloads = onOpenDownloads,
                        onOpenHistory = onOpenHistory,
                        onOpenBookmarks = onOpenBookmarks,
                        onToggleAdBlocker = onToggleAdBlocker,
                        onOpenLogs = onOpenLogs,
                        onOpenSettings = onOpenSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuContentBody(
    isClassicVertical: Boolean,
    isSafariSheet: Boolean,
    tabCount: Int,
    isWebPage: Boolean,
    isLoading: Boolean,
    canGoForward: Boolean,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    adBlockerEnabled: Boolean,
    blockedAdsCount: Int,
    blockImagesMode: Boolean,
    desktopMode: Boolean,
    isFullscreen: Boolean,
    developerMode: Boolean,
    onDismiss: () -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShareUrl: () -> Unit,
    onFindInPage: () -> Unit,
    onReaderMode: () -> Unit,
    onListenPage: () -> Unit,
    onPrintPdf: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onTranslatePage: () -> Unit,
    onAddToKiriHome: () -> Unit,
    onAddToLauncher: () -> Unit,
    onViewSource: () -> Unit,
    onToggleBlockImages: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onToggleAdBlocker: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenSettings: () -> Unit
) {
    // Row 1: Forward, Reload/Stop, Bookmark, Share
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MenuQuickTile(
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            label = kiriStr("menu_forward", R.string.menu_forward),
            enabled = canGoForward,
            modifier = Modifier.weight(1f),
            onClick = { onDismiss(); onForward() }
        )
        MenuQuickTile(
            icon = if (isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
            label = if (isLoading) kiriStr("menu_stop", R.string.menu_stop) else kiriStr("menu_reload", R.string.menu_reload),
            enabled = isWebPage,
            modifier = Modifier.weight(1f),
            onClick = { onDismiss(); onReloadOrStop() }
        )
        MenuQuickTile(
            icon = if (isBookmarked) FrostedIcons.Bookmark else FrostedIcons.BookmarkOutline,
            label = if (isBookmarked) kiriStr("menu_bookmarked", R.string.menu_bookmarked) else kiriStr("menu_bookmark", R.string.menu_bookmark),
            enabled = isWebPage,
            highlighted = isBookmarked,
            modifier = Modifier.weight(1f),
            onClick = { onToggleBookmark(); onDismiss() }
        )
        MenuQuickTile(
            icon = FrostedIcons.Share,
            label = kiriStr("menu_share", R.string.menu_share),
            modifier = Modifier.weight(1f),
            onClick = { onDismiss(); onShareUrl() }
        )
    }

    if (isWebPage && !isClassicVertical) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MenuQuickTile(
                icon = FrostedIcons.FindInPage,
                label = kiriStr("menu_find_in_page", R.string.menu_find_in_page),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onFindInPage() }
            )
            MenuQuickTile(
                icon = FrostedIcons.Book,
                label = kiriStr("menu_reader_mode", R.string.menu_reader_mode),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onReaderMode() }
            )
            MenuQuickTile(
                icon = FrostedIcons.VolumeUp,
                label = if (isSpeaking) kiriStr("menu_listen_stop", R.string.menu_listen_stop) else kiriStr("menu_listen_page", R.string.menu_listen_page),
                highlighted = isSpeaking,
                modifier = Modifier.weight(1f),
                onClick = { onListenPage(); onDismiss() }
            )
            MenuQuickTile(
                icon = FrostedIcons.Print,
                label = kiriStr("menu_print_pdf", R.string.menu_print_pdf),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onPrintPdf() }
            )
        }
    }

    if (isSafariSheet) {
        SafariGlassGroupCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MenuQuickTile(
                    icon = FrostedIcons.Grid,
                    label = kiriFmt("tab_switcher_title", R.string.tab_switcher_title, tabCount),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onOpenTabSwitcher() }
                )
                MenuQuickTile(
                    icon = Icons.Filled.Add,
                    label = kiriStr("menu_new_tab", R.string.menu_new_tab),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onNewTab() }
                )
                MenuQuickTile(
                    icon = FrostedIcons.Incognito,
                    label = kiriStr("menu_new_private_tab", R.string.menu_new_private_tab),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onNewPrivateTab() }
                )
            }
        }
        SafariGlassGroupCard {
            FrostedMenuSwitchRow(
                icon = FrostedIcons.Desktop,
                title = kiriStr("menu_desktop_site", R.string.menu_desktop_site),
                subtitle = null,
                checked = desktopMode,
                onToggle = { onToggleDesktopMode(); onDismiss() }
            )
            FrostedMenuSwitchRow(
                icon = FrostedIcons.Fullscreen,
                title = kiriStr("menu_fullscreen", R.string.menu_fullscreen),
                subtitle = null,
                checked = isFullscreen,
                onToggle = { onToggleFullscreen(); onDismiss() }
            )
            FrostedMenuSwitchRow(
                icon = FrostedIcons.ImageOff,
                title = kiriStr("menu_no_images", R.string.menu_no_images),
                subtitle = kiriStr("menu_no_images_sub", R.string.menu_no_images_sub),
                checked = blockImagesMode,
                onToggle = onToggleBlockImages
            )
            if (isWebPage) {
                FrostedMenuActionRow(FrostedIcons.Translate, kiriStr("menu_translate_page", R.string.menu_translate_page)) {
                    onDismiss(); onTranslatePage()
                }
                FrostedMenuActionRow(FrostedIcons.Home, kiriStr("menu_add_kiri_home", R.string.menu_add_kiri_home)) {
                    onDismiss(); onAddToKiriHome()
                }
                FrostedMenuActionRow(Icons.Filled.Add, kiriStr("menu_add_launcher", R.string.menu_add_launcher)) {
                    onDismiss(); onAddToLauncher()
                }
                FrostedMenuActionRow(FrostedIcons.Code, kiriStr("menu_view_source", R.string.menu_view_source)) {
                    onDismiss(); onViewSource()
                }
            }
        }
    } else {
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        FrostedMenuActionRow(
            icon = FrostedIcons.Grid,
            title = kiriFmt("tab_switcher_title", R.string.tab_switcher_title, tabCount)
        ) {
            onDismiss(); onOpenTabSwitcher()
        }
        FrostedMenuActionRow(Icons.Filled.Add, kiriStr("menu_new_tab", R.string.menu_new_tab)) {
            onDismiss(); onNewTab()
        }
        FrostedMenuActionRow(FrostedIcons.Incognito, kiriStr("menu_new_private_tab", R.string.menu_new_private_tab)) {
            onDismiss(); onNewPrivateTab()
        }

        if (isClassicVertical) {
            FrostedMenuActionRow(FrostedIcons.History, kiriStr("menu_history", R.string.menu_history)) {
                onDismiss(); onOpenHistory()
            }
            FrostedMenuActionRow(FrostedIcons.Download, kiriStr("menu_downloads", R.string.menu_downloads)) {
                onDismiss(); onOpenDownloads()
            }
            FrostedMenuActionRow(FrostedIcons.Bookmark, kiriStr("menu_bookmarks", R.string.menu_bookmarks)) {
                onDismiss(); onOpenBookmarks()
            }
            if (isWebPage) {
                FrostedMenuActionRow(FrostedIcons.FindInPage, kiriStr("menu_find_in_page", R.string.menu_find_in_page)) {
                    onDismiss(); onFindInPage()
                }
                FrostedMenuActionRow(FrostedIcons.Book, kiriStr("menu_reader_mode", R.string.menu_reader_mode)) {
                    onDismiss(); onReaderMode()
                }
            }
        }

        FrostedMenuSwitchRow(
            icon = FrostedIcons.Desktop,
            title = kiriStr("menu_desktop_site", R.string.menu_desktop_site),
            subtitle = null,
            checked = desktopMode,
            onToggle = { onToggleDesktopMode(); onDismiss() }
        )
        FrostedMenuSwitchRow(
            icon = FrostedIcons.Fullscreen,
            title = kiriStr("menu_fullscreen", R.string.menu_fullscreen),
            subtitle = null,
            checked = isFullscreen,
            onToggle = { onToggleFullscreen(); onDismiss() }
        )
        FrostedMenuSwitchRow(
            icon = FrostedIcons.ImageOff,
            title = kiriStr("menu_no_images", R.string.menu_no_images),
            subtitle = kiriStr("menu_no_images_sub", R.string.menu_no_images_sub),
            checked = blockImagesMode,
            onToggle = onToggleBlockImages
        )

        if (isWebPage) {
            FrostedMenuActionRow(FrostedIcons.Translate, kiriStr("menu_translate_page", R.string.menu_translate_page)) {
                onDismiss(); onTranslatePage()
            }
            FrostedMenuActionRow(FrostedIcons.Home, kiriStr("menu_add_kiri_home", R.string.menu_add_kiri_home)) {
                onDismiss(); onAddToKiriHome()
            }
            FrostedMenuActionRow(Icons.Filled.Add, kiriStr("menu_add_launcher", R.string.menu_add_launcher)) {
                onDismiss(); onAddToLauncher()
            }
            FrostedMenuActionRow(FrostedIcons.Code, kiriStr("menu_view_source", R.string.menu_view_source)) {
                onDismiss(); onViewSource()
            }
        }
    }

    if (!isClassicVertical) {
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MenuQuickTile(
                icon = FrostedIcons.Download,
                label = kiriStr("menu_downloads", R.string.menu_downloads),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onOpenDownloads() }
            )
            MenuQuickTile(
                icon = FrostedIcons.History,
                label = kiriStr("menu_history", R.string.menu_history),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onOpenHistory() }
            )
            MenuQuickTile(
                icon = FrostedIcons.Bookmark,
                label = kiriStr("menu_bookmarks", R.string.menu_bookmarks),
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onOpenBookmarks() }
            )
            MenuQuickTile(
                icon = FrostedIcons.Shield,
                label = if (adBlockerEnabled && blockedAdsCount > 0) "$blockedAdsCount" else kiriStr("menu_ubo_shield", R.string.menu_ubo_shield),
                highlighted = adBlockerEnabled,
                modifier = Modifier.weight(1f),
                onClick = onToggleAdBlocker
            )
        }
    } else {
        FrostedMenuSwitchRow(
            icon = FrostedIcons.Shield,
            title = kiriStr("menu_ubo_shield", R.string.menu_ubo_shield),
            subtitle = if (adBlockerEnabled && blockedAdsCount > 0) "$blockedAdsCount" else null,
            checked = adBlockerEnabled,
            onToggle = onToggleAdBlocker
        )
    }

    if (developerMode) {
        FrostedMenuActionRow(FrostedIcons.Code, kiriStr("menu_logs", R.string.menu_logs)) {
            onDismiss()
            onOpenLogs()
        }
    }

    Spacer(modifier = Modifier.height(2.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f))
            .clickable {
                onDismiss()
                onOpenSettings()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = FrostedIcons.Settings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = kiriStr("menu_settings", R.string.menu_settings),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun MenuQuickTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = when {
        highlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            color = fgColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SafariGlassGroupCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.52f))
            .border(
                width = 0.7.dp,
                color = Color.White.copy(alpha = 0.24f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content
    )
}

@Composable
private fun FrostedMenuActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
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
private fun FrostedMenuSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.scale(0.80f)
        )
    }
}
