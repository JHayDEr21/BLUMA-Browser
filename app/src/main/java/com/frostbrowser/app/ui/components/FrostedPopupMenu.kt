package com.frostbrowser.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

@Composable
fun FrostedPopupMenu(
    visible: Boolean,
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
    onOpenSiteInfo: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onTranslatePage: () -> Unit,
    onAddToBlumaHome: () -> Unit,
    onAddToLauncher: () -> Unit,
    onViewSource: () -> Unit,
    onToggleBlockImages: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenUboPanel: () -> Unit,
    onQuickToggleUboHighLow: () -> Unit = {},
    developerMode: Boolean = false,
    onOpenLogs: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveAlpha = (glassOpacity + 0.08f).coerceIn(0.76f, 0.96f)
    val glassColor = surfaceHigh.copy(alpha = effectiveAlpha)
    val glassStyle = remember(glassColor, blurRadius) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = blurRadius
        )
    }

    val isTop = navBarPosition == NavBarPosition.TOP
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
                .padding(top = 16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            val topGap = if (isTop) 60.dp else 8.dp
            val bottomGap = if (isTop) 12.dp else 76.dp
            val maxAvailableHeight = (maxHeight - topGap - bottomGap).coerceAtLeast(240.dp)
            val anchorModifier = if (isTop) {
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = topGap, bottom = bottomGap)
            } else {
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, top = topGap, bottom = bottomGap)
            }

            val cardShape = RoundedCornerShape(26.dp)
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                Column(
                    modifier = anchorModifier
                        .widthIn(min = 276.dp, max = 332.dp)
                        .heightIn(max = (maxAvailableHeight * 0.82f).coerceAtLeast(240.dp))
                        .blumaLiquidGlass(
                            shape = cardShape,
                            hazeState = hazeState,
                            glassStyle = glassStyle,
                            isDarkSurface = isDarkSurface
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MenuTopQuickGrid(
                        isWebPage = isWebPage,
                        isLoading = isLoading,
                        canGoForward = canGoForward,
                        isBookmarked = isBookmarked,
                        isSpeaking = isSpeaking,
                        onDismiss = onDismiss,
                        onForward = onForward,
                        onReloadOrStop = onReloadOrStop,
                        onToggleBookmark = onToggleBookmark,
                        onShareUrl = onShareUrl,
                        onFindInPage = onFindInPage,
                        onReaderMode = onReaderMode,
                        onListenPage = onListenPage,
                        onPrintPdf = onPrintPdf
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )

                    val centerScroll = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .menuFadingEdges(centerScroll)
                            .verticalScroll(centerScroll),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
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

                        MenuSwitchesGroupCard(
                            desktopMode = desktopMode,
                            isFullscreen = isFullscreen,
                            blockImagesMode = blockImagesMode,
                            onDismiss = onDismiss,
                            onToggleDesktopMode = onToggleDesktopMode,
                            onToggleFullscreen = onToggleFullscreen,
                            onToggleBlockImages = onToggleBlockImages
                        )

                        MenuContextActionsList(
                            isWebPage = isWebPage,
                            developerMode = developerMode,
                            onDismiss = onDismiss,
                            onTranslatePage = onTranslatePage,
                            onAddToBlumaHome = onAddToBlumaHome,
                            onAddToLauncher = onAddToLauncher,
                            onViewSource = onViewSource,
                            onOpenLogs = onOpenLogs
                        )
                    }

                    MenuFixedFooter(
                        adBlockerEnabled = adBlockerEnabled,
                        blockedAdsCount = blockedAdsCount,
                        onDismiss = onDismiss,
                        onOpenDownloads = onOpenDownloads,
                        onOpenHistory = onOpenHistory,
                        onOpenBookmarks = onOpenBookmarks,
                        onOpenUboPanel = onOpenUboPanel,
                        onQuickToggleUboHighLow = onQuickToggleUboHighLow,
                        onOpenSettings = onOpenSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTopQuickGrid(
    isWebPage: Boolean,
    isLoading: Boolean,
    canGoForward: Boolean,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    onDismiss: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShareUrl: () -> Unit,
    onFindInPage: () -> Unit,
    onReaderMode: () -> Unit,
    onListenPage: () -> Unit,
    onPrintPdf: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

        if (isWebPage) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MenuQuickTile(
                    icon = FrostedIcons.FindInPage,
                    label = kiriStr("menu_find_short", R.string.menu_find_short),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onFindInPage() }
                )
                MenuQuickTile(
                    icon = FrostedIcons.Book,
                    label = kiriStr("menu_reader_short", R.string.menu_reader_short),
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
                    label = kiriStr("menu_print_short", R.string.menu_print_short),
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onPrintPdf() }
                )
            }
        }
    }
}

@Composable
private fun MenuSwitchesGroupCard(
    desktopMode: Boolean,
    isFullscreen: Boolean,
    blockImagesMode: Boolean,
    onDismiss: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleBlockImages: () -> Unit
) {
    MenuGroupCard {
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
    }
}

@Composable
private fun MenuContextActionsList(
    isWebPage: Boolean,
    developerMode: Boolean,
    onDismiss: () -> Unit,
    onTranslatePage: () -> Unit,
    onAddToBlumaHome: () -> Unit,
    onAddToLauncher: () -> Unit,
    onViewSource: () -> Unit,
    onOpenLogs: () -> Unit
) {
    if (isWebPage) {
        FrostedMenuActionRow(FrostedIcons.Translate, kiriStr("menu_translate_page", R.string.menu_translate_page)) {
            onDismiss(); onTranslatePage()
        }
        FrostedMenuActionRow(FrostedIcons.Home, kiriStr("menu_add_kiri_home", R.string.menu_add_kiri_home)) {
            onDismiss(); onAddToBlumaHome()
        }
        FrostedMenuActionRow(Icons.Filled.Add, kiriStr("menu_add_launcher", R.string.menu_add_launcher)) {
            onDismiss(); onAddToLauncher()
        }
        FrostedMenuActionRow(FrostedIcons.Code, kiriStr("menu_view_source", R.string.menu_view_source)) {
            onDismiss(); onViewSource()
        }
    }
    if (developerMode) {
        FrostedMenuActionRow(FrostedIcons.Code, kiriStr("menu_logs", R.string.menu_logs)) {
            onDismiss()
            onOpenLogs()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuFixedFooter(
    adBlockerEnabled: Boolean,
    blockedAdsCount: Int,
    onDismiss: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenUboPanel: () -> Unit,
    onQuickToggleUboHighLow: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 4.dp),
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
                label = if (adBlockerEnabled && blockedAdsCount > 0) "uBO ($blockedAdsCount)" else kiriStr("menu_ubo_shield", R.string.menu_ubo_shield),
                highlighted = adBlockerEnabled,
                modifier = Modifier.weight(1f),
                onClick = {
                    onDismiss()
                    onOpenUboPanel()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onQuickToggleUboHighLow()
                }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f))
                .clickable {
                    onDismiss()
                    onOpenSettings()
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = FrostedIcons.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(17.dp)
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuQuickTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    onLongClick: (() -> Unit)? = null,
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
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 3.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            lineHeight = 11.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun Modifier.menuFadingEdges(scrollState: ScrollState): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val fadePx = 20.dp.toPx()
        if (scrollState.canScrollBackward && size.height > fadePx) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = fadePx
                ),
                blendMode = BlendMode.DstIn
            )
        }
        if (scrollState.canScrollForward && size.height > fadePx) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startY = size.height - fadePx,
                    endY = size.height
                ),
                blendMode = BlendMode.DstIn
            )
        }
    }

@Composable
private fun MenuGroupCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.40f))
            .border(
                width = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.scale(0.76f)
        )
    }
}
