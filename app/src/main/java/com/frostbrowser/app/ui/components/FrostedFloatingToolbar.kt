package com.frostbrowser.app.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.SearchSuggestion
import com.frostbrowser.app.browser.SuggestionKind
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.NavBarPosition
import com.frostbrowser.app.settings.NavBarStyle
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrostedFloatingToolbar(
    styleMode: BrowserStyleMode,
    previewFeaturesEnabled: Boolean,
    navBarStyle: NavBarStyle,
    navBarPosition: NavBarPosition,
    visible: Boolean,
    isCompactOnScroll: Boolean,
    hazeState: HazeState,
    blurRadius: Dp,
    glassOpacity: Float,
    swipeToSwitchTabsEnabled: Boolean,
    url: String,
    isPrivate: Boolean,
    isLoading: Boolean,
    progress: Float,
    canGoBack: Boolean,
    canGoForward: Boolean,
    tabCount: Int,
    blockedAdsCount: Int,
    adBlockerEnabled: Boolean,
    isEditingUrl: Boolean,
    suggestions: List<SearchSuggestion>,
    findInPageVisible: Boolean,
    findQuery: String,
    findActiveMatch: Int,
    findTotalMatches: Int,
    onEditingUrlChange: (Boolean) -> Unit,
    onUrlDraftChange: (String) -> Unit,
    onExpandFromCompact: () -> Unit,
    onOpenSiteInfo: () -> Unit,
    onGoHome: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onOpenPopupMenu: () -> Unit,
    onSwitchTabRelative: (Int) -> Unit,
    onFindQueryChange: (String) -> Unit,
    onFindNext: (Boolean) -> Unit,
    onCloseFindInPage: () -> Unit,
    onExpandedBarHeightDp: (Dp) -> Unit = {},
    showBlumaGestureHint: Boolean = false,
    onDismissBlumaGestureHint: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val effectiveStyle = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> if (previewFeaturesEnabled) navBarStyle else NavBarStyle.PILL
        BrowserStyleMode.CHROMIUM_CLASSIC -> NavBarStyle.CLASSIC
        BrowserStyleMode.SAFARI_GLASS -> NavBarStyle.PILL
    }
    val isTop = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> previewFeaturesEnabled && navBarPosition == NavBarPosition.TOP
        BrowserStyleMode.CHROMIUM_CLASSIC -> true
        BrowserStyleMode.SAFARI_GLASS -> false
    }
    val useCleanBlumaPill = styleMode == BrowserStyleMode.BLUMA_DESIGN && !previewFeaturesEnabled
    val isChromiumClassic = styleMode == BrowserStyleMode.CHROMIUM_CLASSIC
    val isSafariGlass = styleMode == BrowserStyleMode.SAFARI_GLASS

    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveAlpha = when {
        isChromiumClassic -> 1f
        effectiveStyle == NavBarStyle.CLASSIC -> glassOpacity.coerceIn(0.72f, 0.84f)
        else -> glassOpacity.coerceAtLeast(0.84f)
    }
    val glassColor = if (isChromiumClassic) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        surfaceHigh.copy(alpha = effectiveAlpha)
    }
    val glassStyle = remember(glassColor, blurRadius) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = blurRadius
        )
    }

    val onSurface = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val iconButtonColors = IconButtonDefaults.iconButtonColors(
        contentColor = onSurface,
        disabledContentColor = onSurface.copy(alpha = 0.36f)
    )

    val initialInput = remember(url, isEditingUrl) {
        if (url == TabManager.FROST_HOME_URL) "" else url
    }
    var textFieldValue by remember(initialInput, isEditingUrl) {
        mutableStateOf(
            TextFieldValue(
                text = initialInput,
                selection = TextRange(0, initialInput.length)
            )
        )
    }
    val urlFocusRequester = remember { FocusRequester() }
    val findFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingUrl) {
        if (isEditingUrl) {
            urlFocusRequester.requestFocus()
            onUrlDraftChange(textFieldValue.text)
        } else {
            onUrlDraftChange("")
        }
    }
    LaunchedEffect(findInPageVisible) {
        if (findInPageVisible) findFocusRequester.requestFocus()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = KiriSpring.Gentle,
        label = "pageProgress"
    )

    val isSafariCompact = isSafariGlass && isCompactOnScroll && !isEditingUrl && !findInPageVisible
    val isClassicTopCompact = !isChromiumClassic && isTop && effectiveStyle == NavBarStyle.CLASSIC &&
        isCompactOnScroll && !isEditingUrl && !findInPageVisible

    val isHome = url == TabManager.FROST_HOME_URL
    val homeLabel = kiriStr("home_title", R.string.home_title)
    val privateLabel = kiriStr("home_private_title", R.string.home_private_title)
    val displayLabel = remember(url, isPrivate, homeLabel, privateLabel) {
        when {
            isHome && isPrivate -> privateLabel
            isHome -> homeLabel
            else -> runCatching {
                val parsed = Uri.parse(url)
                parsed.host?.removePrefix("www.") ?: url
            }.getOrDefault(url)
        }
    }
    val isSecure = url.startsWith("https://", ignoreCase = true)

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val swipeThresholdPx = with(density) { 36.dp.toPx() }
    var horizontalDragOffsetPx by remember { mutableFloatStateOf(0f) }
    val animatedCapsuleOffsetX by animateFloatAsState(
        targetValue = horizontalDragOffsetPx,
        animationSpec = KiriSpring.Tight,
        label = "safariSwipeOffset"
    )

    val canSwipeTabs = (swipeToSwitchTabsEnabled || isSafariGlass) && !isChromiumClassic
    val swipeGestureModifier = Modifier.pointerInput(canSwipeTabs, swipeThresholdPx, isSafariGlass) {
        if (!canSwipeTabs) return@pointerInput
        var dragSum = 0f
        var switched = false
        detectHorizontalDragGestures(
            onDragStart = {
                dragSum = 0f
                switched = false
                horizontalDragOffsetPx = 0f
            },
            onHorizontalDrag = { _, dragAmount ->
                dragSum += dragAmount
                if (isSafariGlass) {
                    horizontalDragOffsetPx = dragSum.coerceIn(-swipeThresholdPx * 1.15f, swipeThresholdPx * 1.15f)
                }
                if (!switched && dragSum > swipeThresholdPx) {
                    switched = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwitchTabRelative(-1)
                } else if (!switched && dragSum < -swipeThresholdPx) {
                    switched = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwitchTabRelative(1)
                }
            },
            onDragEnd = { horizontalDragOffsetPx = 0f },
            onDragCancel = { horizontalDragOffsetPx = 0f }
        )
    }.then(
        if (!isTop && effectiveStyle == NavBarStyle.PILL) {
            Modifier.pointerInput(swipeThresholdPx) {
                var verticalDrag = 0f
                var opened = false
                detectVerticalDragGestures(
                    onDragStart = {
                        verticalDrag = 0f
                        opened = false
                    },
                    onVerticalDrag = { _, dragAmount ->
                        verticalDrag += dragAmount
                        if (!opened && verticalDrag < -swipeThresholdPx) {
                            opened = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenTabSwitcher()
                        }
                    }
                )
            }
        } else {
            Modifier
        }
    )

    val shouldShowContainer = when {
        isEditingUrl || findInPageVisible -> true
        isChromiumClassic || isSafariGlass -> true
        isTop && effectiveStyle == NavBarStyle.CLASSIC -> true
        else -> visible
    }

    AnimatedVisibility(
        visible = shouldShowContainer,
        enter = slideInVertically(
            initialOffsetY = { if (isTop) -it else it },
            animationSpec = KiriSpring.standard()
        ) + fadeIn(KiriSpring.Standard),
        exit = slideOutVertically(
            targetOffsetY = { if (isTop) -it else it },
            animationSpec = KiriSpring.gentle()
        ) + fadeOut(KiriSpring.Gentle),
        modifier = modifier
    ) {
        CompositionLocalProvider(LocalContentColor provides onSurface) {
            val outerModifier = when {
                isChromiumClassic -> Modifier.fillMaxWidth()
                effectiveStyle == NavBarStyle.CLASSIC && isTop -> Modifier.fillMaxWidth()
                effectiveStyle == NavBarStyle.CLASSIC && !isTop -> Modifier
                    .fillMaxWidth()
                    .imePadding()
                isTop -> Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                isSafariCompact -> Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 14.dp)
                else -> Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            }

            val containerShape = when {
                isChromiumClassic -> RoundedCornerShape(0.dp)
                effectiveStyle == NavBarStyle.CLASSIC && isTop ->
                    RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                effectiveStyle == NavBarStyle.CLASSIC && !isTop ->
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                else -> RoundedCornerShape(28.dp)
            }

            val surfaceModifier = if (isChromiumClassic) {
                Modifier
                    .background(glassColor)
            } else {
                Modifier
                    .hazeEffect(state = hazeState, style = glassStyle)
                    .border(
                        width = if (isSafariGlass || useCleanBlumaPill) 1.dp else 0.75.dp,
                        color = when {
                            isPrivate -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.78f)
                            isSafariGlass -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.76f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                        },
                        shape = containerShape
                    )
            }
            val constrainedWidthModifier = if (isChromiumClassic) {
                Modifier.fillMaxWidth()
            } else {
                Modifier.widthIn(max = 540.dp).fillMaxWidth()
            }

            Column(
                modifier = outerModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = !isTop && useCleanBlumaPill && showBlumaGestureHint && !isEditingUrl && !findInPageVisible,
                    enter = fadeIn(KiriSpring.Standard) + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut(KiriSpring.Tight) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .padding(bottom = 8.dp)
                            .clip(CircleShape)
                            .hazeEffect(state = hazeState, style = glassStyle)
                            .border(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                shape = CircleShape
                            )
                            .clickable(onClick = onDismissBlumaGestureHint)
                            .padding(start = 14.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = kiriStr("bluma_gesture_hint", R.string.bluma_gesture_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = kiriStr("bluma_gesture_hint_got_it", R.string.bluma_gesture_hint_got_it),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (!isTop && isEditingUrl && suggestions.isNotEmpty()) {
                    SuggestionsDropdownCard(
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        suggestions = suggestions,
                        onSelectSuggestion = { suggestion ->
                            onEditingUrlChange(false)
                            onSubmitUrl(suggestion.url ?: suggestion.text)
                        },
                        modifier = constrainedWidthModifier
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (!isTop && findInPageVisible) {
                    FindInPageBar(
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        query = findQuery,
                        activeMatch = findActiveMatch,
                        totalMatches = findTotalMatches,
                        focusRequester = findFocusRequester,
                        iconButtonColors = iconButtonColors,
                        onQueryChange = onFindQueryChange,
                        onFindNext = onFindNext,
                        onClose = onCloseFindInPage,
                        modifier = constrainedWidthModifier
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Box(
                    modifier = Modifier
                        .then(if (isSafariCompact) Modifier else constrainedWidthModifier)
                        .graphicsLayer { translationX = animatedCapsuleOffsetX }
                        .onSizeChanged { size ->
                            if (isTop && !isClassicTopCompact && !isEditingUrl && !findInPageVisible) {
                                with(density) { onExpandedBarHeightDp(size.height.toDp()) }
                            }
                        }
                        .animateContentSize(animationSpec = KiriSpring.standard())
                        .clip(containerShape)
                        .then(surfaceModifier)
                        .then(swipeGestureModifier)
                ) {
                    val innerInsetModifier = when {
                        isChromiumClassic -> Modifier.statusBarsPadding()
                        effectiveStyle == NavBarStyle.CLASSIC && isTop -> Modifier.statusBarsPadding()
                        effectiveStyle == NavBarStyle.CLASSIC && !isTop -> Modifier.navigationBarsPadding()
                        else -> Modifier
                    }

                    Column(
                        modifier = Modifier
                            .then(if (isSafariCompact) Modifier else Modifier.fillMaxWidth())
                            .then(innerInsetModifier)
                    ) {
                        if (!isTop) {
                            AnimatedVisibility(visible = isLoading, enter = fadeIn(), exit = fadeOut()) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                                    color = primaryColor,
                                    trackColor = primaryColor.copy(alpha = 0.14f)
                                )
                            }
                        }

                        when {
                            isEditingUrl -> {
                                UrlEditingRow(
                                    textFieldValue = textFieldValue,
                                    urlFocusRequester = urlFocusRequester,
                                    primaryColor = primaryColor,
                                    onSurface = onSurface,
                                    iconButtonColors = iconButtonColors,
                                    onValueChange = {
                                        textFieldValue = it
                                        onUrlDraftChange(it.text)
                                    },
                                    onClear = {
                                        if (textFieldValue.text.isNotEmpty()) {
                                            textFieldValue = TextFieldValue("")
                                            onUrlDraftChange("")
                                        } else {
                                            onEditingUrlChange(false)
                                        }
                                    },
                                    onSubmit = {
                                        onEditingUrlChange(false)
                                        onSubmitUrl(textFieldValue.text)
                                    }
                                )
                            }

                            isSafariCompact || isClassicTopCompact -> {
                                Row(
                                    modifier = Modifier
                                        .then(if (isClassicTopCompact) Modifier.fillMaxWidth() else Modifier)
                                        .clickable(onClick = onExpandFromCompact)
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isPrivate -> FrostedIcons.Incognito
                                            isHome -> FrostedIcons.Home
                                            isSecure -> Icons.Filled.Lock
                                            else -> Icons.Filled.Search
                                        },
                                        contentDescription = null,
                                        tint = if (isPrivate) MaterialTheme.colorScheme.tertiary else primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = displayLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            useCleanBlumaPill -> {
                                // Bluma Design (Default): Minimalist clean floating Frosted Glass pill
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = { onEditingUrlChange(true) },
                                            onLongClick = onOpenPopupMenu
                                        )
                                        .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isPrivate) {
                                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.42f)
                                                }
                                            )
                                            .clickable(enabled = !isHome, onClick = onOpenSiteInfo),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                isPrivate -> FrostedIcons.Incognito
                                                isHome -> FrostedIcons.Home
                                                isSecure -> Icons.Filled.Lock
                                                else -> FrostedIcons.Info
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                isPrivate -> MaterialTheme.colorScheme.tertiary
                                                isSecure || isHome -> primaryColor
                                                else -> MaterialTheme.colorScheme.error
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = displayLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = onOpenPopupMenu,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = kiriStr("nav_menu", R.string.nav_menu),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            isChromiumClassic -> {
                                // Chromium Classic: Fixed top bar, compact omnibox pill, tab counter, classic menu
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = onGoHome,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = FrostedIcons.Home,
                                            contentDescription = kiriStr("home_title", R.string.home_title),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    UrlPillField(
                                        isHome = isHome,
                                        isPrivate = isPrivate,
                                        isSecure = isSecure,
                                        displayLabel = displayLabel,
                                        blockedAdsCount = 0,
                                        adBlockerEnabled = false,
                                        pillBackground = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        primaryColor = primaryColor,
                                        onSurface = onSurface,
                                        onOpenSiteInfo = onOpenSiteInfo,
                                        onStartEditing = { onEditingUrlChange(true) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TabCounterBadge(
                                        tabCount = tabCount,
                                        onSurface = onSurface,
                                        onClick = onOpenTabSwitcher
                                    )
                                    IconButton(
                                        onClick = onOpenPopupMenu,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = kiriStr("nav_menu", R.string.nav_menu),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            else -> {
                                // Safari Glass or Preview-enabled full Bluma toolbar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = onBack,
                                        enabled = canGoBack,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = kiriStr("nav_back", R.string.nav_back),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onForward,
                                        enabled = canGoForward,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = kiriStr("nav_forward", R.string.nav_forward),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    UrlPillField(
                                        isHome = isHome,
                                        isPrivate = isPrivate,
                                        isSecure = isSecure,
                                        displayLabel = displayLabel,
                                        blockedAdsCount = if (isSafariGlass) 0 else blockedAdsCount,
                                        adBlockerEnabled = if (isSafariGlass) false else adBlockerEnabled,
                                        pillBackground = if (isPrivate) {
                                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f)
                                        } else {
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
                                        },
                                        primaryColor = primaryColor,
                                        onSurface = onSurface,
                                        onOpenSiteInfo = onOpenSiteInfo,
                                        onStartEditing = { onEditingUrlChange(true) },
                                        trailingContent = {
                                            if (!isHome) {
                                                IconButton(
                                                    onClick = onReloadOrStop,
                                                    colors = iconButtonColors,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                                                        contentDescription = if (isLoading) {
                                                            kiriStr("nav_stop", R.string.nav_stop)
                                                        } else {
                                                            kiriStr("nav_reload", R.string.nav_reload)
                                                        },
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TabCounterBadge(
                                        tabCount = tabCount,
                                        onSurface = onSurface,
                                        onClick = onOpenTabSwitcher
                                    )
                                    IconButton(
                                        onClick = onOpenPopupMenu,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = kiriStr("nav_menu", R.string.nav_menu),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isTop) {
                            AnimatedVisibility(visible = isLoading, enter = fadeIn(), exit = fadeOut()) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                                    color = primaryColor,
                                    trackColor = primaryColor.copy(alpha = 0.14f)
                                )
                            }
                            if (isChromiumClassic) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }

                if (isTop && !isChromiumClassic && effectiveStyle == NavBarStyle.PILL && !isHome) {
                    val surfaceColor = MaterialTheme.colorScheme.surface
                    val microBlurRadius = blurRadius.coerceAtLeast(8.dp)
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .hazeEffect(state = hazeState) {
                                backgroundColor = Color.Transparent
                                this.blurRadius = microBlurRadius
                                progressive = HazeProgressive.verticalGradient(
                                    startIntensity = 1f,
                                    endIntensity = 0f
                                )
                            }
                            .background(
                                Brush.verticalGradient(
                                    listOf(surfaceColor.copy(alpha = 0.25f), Color.Transparent)
                                )
                            )
                    )
                }

                if (isTop && isEditingUrl && suggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    SuggestionsDropdownCard(
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        suggestions = suggestions,
                        onSelectSuggestion = { suggestion ->
                            onEditingUrlChange(false)
                            onSubmitUrl(suggestion.url ?: suggestion.text)
                        },
                        modifier = constrainedWidthModifier
                    )
                }

                if (isTop && findInPageVisible) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FindInPageBar(
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        query = findQuery,
                        activeMatch = findActiveMatch,
                        totalMatches = findTotalMatches,
                        focusRequester = findFocusRequester,
                        iconButtonColors = iconButtonColors,
                        onQueryChange = onFindQueryChange,
                        onFindNext = onFindNext,
                        onClose = onCloseFindInPage,
                        modifier = constrainedWidthModifier
                    )
                }
            }
        }
    }
}

@Composable
private fun UrlEditingRow(
    textFieldValue: TextFieldValue,
    urlFocusRequester: FocusRequester,
    primaryColor: Color,
    onSurface: Color,
    iconButtonColors: androidx.compose.material3.IconButtonColors,
    onValueChange: (TextFieldValue) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = kiriStr("nav_search", R.string.nav_search),
            tint = primaryColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            value = textFieldValue,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface),
            cursorBrush = SolidColor(primaryColor),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { onSubmit() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(urlFocusRequester)
                .padding(vertical = 8.dp),
            decorationBox = { innerTextField ->
                if (textFieldValue.text.isEmpty()) {
                    Text(
                        text = kiriStr("nav_url_hint", R.string.nav_url_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                innerTextField()
            }
        )
        IconButton(
            onClick = onClear,
            colors = iconButtonColors,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = kiriStr("nav_clear", R.string.nav_clear),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onSubmit,
            colors = iconButtonColors,
            modifier = Modifier.size(42.dp)
        ) {
            Text(
                text = kiriStr("nav_go", R.string.nav_go),
                style = MaterialTheme.typography.labelLarge,
                color = primaryColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun UrlPillField(
    isHome: Boolean,
    isPrivate: Boolean,
    isSecure: Boolean,
    displayLabel: String,
    blockedAdsCount: Int,
    adBlockerEnabled: Boolean,
    pillBackground: Color,
    primaryColor: Color,
    onSurface: Color,
    onOpenSiteInfo: () -> Unit,
    onStartEditing: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(pillBackground)
            .clickable(onClick = onStartEditing)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .clickable(enabled = !isHome, onClick = onOpenSiteInfo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isPrivate -> FrostedIcons.Incognito
                    isHome -> FrostedIcons.Home
                    isSecure -> Icons.Filled.Lock
                    else -> FrostedIcons.Info
                },
                contentDescription = null,
                tint = when {
                    isPrivate -> MaterialTheme.colorScheme.tertiary
                    isSecure || isHome -> primaryColor
                    else -> MaterialTheme.colorScheme.error
                },
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = displayLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!isHome && adBlockerEnabled && blockedAdsCount > 0) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$blockedAdsCount",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryColor
            )
        }
        trailingContent()
    }
}

@Composable
private fun TabCounterBadge(
    tabCount: Int,
    onSurface: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .border(
                width = 1.6.dp,
                color = onSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (tabCount > 99) "99+" else tabCount.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = onSurface
        )
    }
}

@Composable
private fun SuggestionsDropdownCard(
    hazeState: HazeState,
    glassStyle: HazeStyle,
    suggestions: List<SearchSuggestion>,
    onSelectSuggestion: (SearchSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .hazeEffect(state = hazeState, style = glassStyle)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.58f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(vertical = 4.dp)
    ) {
        suggestions.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSuggestion(item) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when (item.kind) {
                        SuggestionKind.BOOKMARK -> FrostedIcons.Bookmark
                        SuggestionKind.HISTORY -> FrostedIcons.History
                        SuggestionKind.QUERY -> Icons.Filled.Search
                    },
                    contentDescription = null,
                    tint = if (item.kind == SuggestionKind.QUERY) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!item.url.isNullOrBlank()) {
                        Text(
                            text = item.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (idx < suggestions.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    hazeState: HazeState,
    glassStyle: HazeStyle,
    query: String,
    activeMatch: Int,
    totalMatches: Int,
    focusRequester: FocusRequester,
    iconButtonColors: androidx.compose.material3.IconButtonColors,
    onQueryChange: (String) -> Unit,
    onFindNext: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .hazeEffect(state = hazeState, style = glassStyle)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = CircleShape
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = FrostedIcons.FindInPage,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onFindNext(true) }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(vertical = 8.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = kiriStr("nav_find_hint", R.string.nav_find_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                inner()
            }
        )
        if (query.isNotEmpty()) {
            Text(
                text = "$activeMatch/$totalMatches",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        IconButton(onClick = { onFindNext(false) }, colors = iconButtonColors, modifier = Modifier.size(36.dp)) {
            Icon(FrostedIcons.ChevronUp, contentDescription = kiriStr("nav_prev_match", R.string.nav_prev_match), modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = { onFindNext(true) }, colors = iconButtonColors, modifier = Modifier.size(36.dp)) {
            Icon(FrostedIcons.ChevronDown, contentDescription = kiriStr("nav_next_match", R.string.nav_next_match), modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onClose, colors = iconButtonColors, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.Close, contentDescription = kiriStr("nav_close_find", R.string.nav_close_find), modifier = Modifier.size(18.dp))
        }
    }
}
