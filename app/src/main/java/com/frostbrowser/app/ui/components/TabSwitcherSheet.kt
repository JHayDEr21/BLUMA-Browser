package com.frostbrowser.app.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.BrowserTab
import com.frostbrowser.app.browser.ClosedTabSnapshot
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.SaferiEffectMode
import com.frostbrowser.app.settings.TabSwitcherLayout
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.delay

/**
 * Frosted Glass tab switcher with status-bar integration, swipe-to-close,
 * and a 4-second Undo pill.
 */
@Composable
fun TabSwitcherSheet(
    visible: Boolean,
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    tabs: List<BrowserTab>,
    activeTabId: String?,
    lastClosedTab: ClosedTabSnapshot?,
    layout: TabSwitcherLayout,
    onToggleLayout: () -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUndoCloseTab: () -> Unit,
    onDismissUndo: () -> Unit,
    onCloseAllTabs: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val isClassicMode = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val effectiveLayout = if (isClassicMode) TabSwitcherLayout.GRID else layout
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = if (isClassicMode) {
        MaterialTheme.colorScheme.surface
    } else {
        surfaceHigh.copy(
            alpha = if (styleMode == BrowserStyleMode.SAFERI_GLASS && saferiEffectMode == SaferiEffectMode.LIQUID_GLASS) 0.78f else 0.84f
        )
    }
    val backdropStyle = remember(glassColor, isClassicMode) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = if (isClassicMode) 0.dp else 24.dp
        )
    }

    LaunchedEffect(lastClosedTab) {
        if (lastClosedTab != null) {
            delay(4000L)
            onDismissUndo()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
            slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
            slideOutVertically(targetOffsetY = { it / 5 }) +
            scaleOut(targetScale = 0.95f)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            val backdropModifier = if (isClassicMode) {
                Modifier.background(MaterialTheme.colorScheme.surface)
            } else {
                Modifier.hazeEffect(state = hazeState, style = backdropStyle)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backdropModifier)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = kiriFmt("tab_switcher_title", R.string.tab_switcher_title, tabs.size),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = kiriStr("tab_swipe_hint", R.string.tab_swipe_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (!isClassicMode) {
                                IconButton(onClick = onToggleLayout) {
                                    Icon(
                                        imageVector = if (effectiveLayout == TabSwitcherLayout.GRID) {
                                            FrostedIcons.ListView
                                        } else {
                                            FrostedIcons.Grid
                                        },
                                        contentDescription = kiriStr("tab_toggle_view", R.string.tab_toggle_view),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                IconButton(onClick = onNewPrivateTab) {
                                    Icon(
                                        imageVector = FrostedIcons.Incognito,
                                        contentDescription = kiriStr("tab_private", R.string.tab_private),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            TextButton(onClick = onCloseAllTabs) {
                                Text(
                                    text = kiriStr("tab_close_all", R.string.tab_close_all),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = kiriStr("tab_close_view", R.string.tab_close_view),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (effectiveLayout == TabSwitcherLayout.GRID) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 156.dp),
                            contentPadding = PaddingValues(bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(tabs, key = { it.id }) { tab ->
                                SwipeToCloseTabWrapper(
                                    onDismiss = { onCloseTab(tab.id) }
                                ) {
                                    TabGridCard(
                                        tab = tab,
                                        isActive = tab.id == activeTabId,
                                        onSelect = { onSelectTab(tab.id) },
                                        onClose = { onCloseTab(tab.id) }
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 148.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(tabs, key = { it.id }) { tab ->
                                SwipeToCloseTabWrapper(
                                    onDismiss = { onCloseTab(tab.id) }
                                ) {
                                    TabListCard(
                                        tab = tab,
                                        isActive = tab.id == activeTabId,
                                        onSelect = { onSelectTab(tab.id) },
                                        onClose = { onCloseTab(tab.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = lastClosedTab != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 80.dp, start = 20.dp, end = 20.dp)
                ) {
                    val closed = lastClosedTab
                    val snackbarBg = if (isClassicMode) {
                        Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    } else {
                        Modifier.hazeEffect(state = hazeState, style = backdropStyle)
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .then(snackbarBg)
                            .border(
                                width = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                shape = CircleShape
                            )
                            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = kiriFmt("tab_closed_prefix", R.string.tab_closed_prefix, closed?.title ?: kiriStr("nav_tabs", R.string.nav_tabs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onUndoCloseTab) {
                            Text(
                                text = kiriStr("tab_undo_close", R.string.tab_undo_close),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (isClassicMode) {
                    ExtendedFloatingActionButton(
                        onClick = onNewTab,
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(kiriStr("tab_new", R.string.tab_new), fontWeight = FontWeight.SemiBold) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp, bottom = 20.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 18.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = onNewPrivateTab,
                            shape = CircleShape,
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(
                                imageVector = FrostedIcons.Incognito,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = kiriStr("tab_private", R.string.tab_private),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onNewTab,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = kiriStr("tab_new", R.string.tab_new),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToCloseTabWrapper(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            onDismiss()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val bgColor by animateColorAsState(
                targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                } else {
                    Color.Transparent
                },
                label = "swipeBg"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(bgColor)
            )
        },
        content = { content() }
    )
}

@Composable
private fun TabGridCard(
    tab: BrowserTab,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val borderColor = when {
        isActive && tab.isPrivate -> MaterialTheme.colorScheme.tertiary
        isActive -> MaterialTheme.colorScheme.primary
        tab.isPrivate -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
            .border(
                width = if (isActive) 1.8.dp else 0.6.dp,
                color = borderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tab.isPrivate) {
                Icon(
                    imageVector = FrostedIcons.Incognito,
                    contentDescription = kiriStr("tab_private", R.string.tab_private),
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = tab.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = kiriStr("tab_close", R.string.tab_close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            val preview = tab.previewBitmap
            if (preview != null && !preview.isRecycled && tab.url != TabManager.FROST_HOME_URL) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    if (tab.isPrivate) {
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    },
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tab.isPrivate) FrostedIcons.Incognito else FrostedIcons.Home,
                        contentDescription = null,
                        tint = if (tab.isPrivate) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        val host = remember(tab.url) {
            if (tab.url == TabManager.FROST_HOME_URL) {
                "bluma://home"
            } else {
                runCatching { Uri.parse(tab.url).host ?: tab.url }.getOrDefault(tab.url)
            }
        }
        Text(
            text = host,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun TabListCard(
    tab: BrowserTab,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val borderColor = when {
        isActive && tab.isPrivate -> MaterialTheme.colorScheme.tertiary
        isActive -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }
    val homeTitle = kiriStr("home_title", R.string.home_title)
    val host = remember(tab.url, homeTitle) {
        if (tab.url == TabManager.FROST_HOME_URL) {
            homeTitle
        } else {
            runCatching { Uri.parse(tab.url).host ?: tab.url }.getOrDefault(tab.url)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isActive) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f)
                }
            )
            .border(
                width = if (isActive) 1.5.dp else 0.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (tab.isPrivate) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (tab.isPrivate) FrostedIcons.Incognito else FrostedIcons.Home,
                contentDescription = null,
                tint = if (tab.isPrivate) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tab.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = host,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = kiriStr("tab_close", R.string.tab_close),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
