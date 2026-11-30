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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun FrostedPopupMenu(
    visible: Boolean,
    hazeState: HazeState,
    blurRadius: Dp,
    glassOpacity: Float,
    navBarPosition: NavBarPosition,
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
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveAlpha = (glassOpacity + 0.04f).coerceIn(0.20f, 0.95f)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            val anchorModifier = if (isTop) {
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(end = 12.dp, top = 72.dp)
            } else {
                Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 12.dp, bottom = 82.dp)
            }

            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                Column(
                    modifier = anchorModifier
                        .widthIn(min = 296.dp, max = 336.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .hazeEffect(state = hazeState, style = glassStyle)
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.58f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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

                    // Row 2: Find, Reader, Listen, Print / PDF
                    if (isWebPage) {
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

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    // Tab & Page Actions
                    FrostedMenuActionRow(Icons.Filled.Add, kiriStr("menu_new_tab", R.string.menu_new_tab)) {
                        onDismiss(); onNewTab()
                    }
                    FrostedMenuActionRow(FrostedIcons.Incognito, kiriStr("menu_new_private_tab", R.string.menu_new_private_tab)) {
                        onDismiss(); onNewPrivateTab()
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

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    // Bottom row: Downloads, History, Bookmarks, uBO Lite, Settings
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
            }
        }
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
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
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
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
            .padding(horizontal = 12.dp, vertical = 5.dp),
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
