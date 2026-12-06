package com.frostbrowser.app.ui.components

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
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
import com.frostbrowser.app.settings.SaferiEffectMode
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.adaptiveLiquidGlass
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.abs
import kotlin.math.hypot

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrostedFloatingToolbar(
    styleMode: BrowserStyleMode,
    previewFeaturesEnabled: Boolean,
    navBarStyle: NavBarStyle,
    navBarPosition: NavBarPosition,
    saferiEffectMode: SaferiEffectMode,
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
    onOpenNewTab: () -> Unit,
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
    val blumaFonts = LocalBlumaFonts.current
    val effectiveStyle = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> if (previewFeaturesEnabled) navBarStyle else NavBarStyle.PILL
        BrowserStyleMode.MATERIAL_CLASSIC -> NavBarStyle.CLASSIC
        BrowserStyleMode.SAFERI_GLASS -> NavBarStyle.PILL
    }
    val isTop = when (styleMode) {
        BrowserStyleMode.BLUMA_DESIGN -> previewFeaturesEnabled && navBarPosition == NavBarPosition.TOP
        BrowserStyleMode.MATERIAL_CLASSIC -> true
        BrowserStyleMode.SAFERI_GLASS -> false
    }
    val isMaterialClassic = styleMode == BrowserStyleMode.MATERIAL_CLASSIC
    val isSaferiGlass = styleMode == BrowserStyleMode.SAFERI_GLASS
    val isBluma = styleMode == BrowserStyleMode.BLUMA_DESIGN
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val effectiveAlpha = when {
        isMaterialClassic -> 1f
        isBluma -> glassOpacity.coerceIn(0.74f, 0.92f)
        isSaferiGlass -> if (saferiEffectMode == SaferiEffectMode.LIQUID_GLASS) 0.78f else 0.88f
        else -> glassOpacity.coerceAtLeast(0.84f)
    }
    val glassColor = if (isMaterialClassic) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        surfaceHigh.copy(alpha = effectiveAlpha)
    }
    val effectiveBlur = when {
        isMaterialClassic -> 0.dp
        isSaferiGlass && saferiEffectMode == SaferiEffectMode.BLUR -> 18.dp
        isSaferiGlass -> 26.dp
        else -> blurRadius
    }
    val glassStyle = remember(glassColor, effectiveBlur) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = effectiveBlur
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

    val context = LocalContext.current
    val viewConfig = LocalViewConfiguration.current
    var clipboardText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isEditingUrl) {
        if (isEditingUrl) {
            clipboardText = runCatching {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = cm?.primaryClip
                if (clip != null && clip.itemCount > 0) {
                    clip.getItemAt(0).coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                } else {
                    null
                }
            }.getOrNull()
            urlFocusRequester.requestFocus()
            onUrlDraftChange(textFieldValue.text)
        } else {
            clipboardText = null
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

    val isSaferiCompact = isSaferiGlass && isCompactOnScroll && !isEditingUrl && !findInPageVisible
    val isClassicTopCompact = isBluma && isTop && effectiveStyle == NavBarStyle.CLASSIC &&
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
        label = "saferiSwipeOffset"
    )

    val canSwipeTabs = (swipeToSwitchTabsEnabled || isSaferiGlass) && !isMaterialClassic
    val canVerticalSheetGestures = !isTop && effectiveStyle == NavBarStyle.PILL && !isMaterialClassic
    val touchSlopPx = viewConfig.touchSlop
    val swipeGestureModifier = Modifier.pointerInput(
        canSwipeTabs,
        canVerticalSheetGestures,
        swipeThresholdPx,
        touchSlopPx,
        isSaferiGlass
    ) {
        if (!canSwipeTabs && !canVerticalSheetGestures) return@pointerInput
        var totalDx = 0f
        var totalDy = 0f
        var axisLock = 0 // 0 = undecided, 1 = horizontal, 2 = vertical
        var triggered = false
        detectDragGestures(
            onDragStart = {
                totalDx = 0f
                totalDy = 0f
                axisLock = 0
                triggered = false
                horizontalDragOffsetPx = 0f
            },
            onDrag = { change, dragAmount ->
                totalDx += dragAmount.x
                totalDy += dragAmount.y
                if (axisLock == 0 && hypot(totalDx, totalDy) > touchSlopPx) {
                    axisLock = when {
                        canSwipeTabs && abs(totalDx) > abs(totalDy) * 1.5f -> 1
                        canVerticalSheetGestures && abs(totalDy) > abs(totalDx) * 1.5f -> 2
                        else -> 0
                    }
                }
                if (axisLock == 1) {
                    change.consume()
                    if (isSaferiGlass) {
                        horizontalDragOffsetPx = totalDx.coerceIn(-swipeThresholdPx * 1.15f, swipeThresholdPx * 1.15f)
                    }
                    if (!triggered && totalDx > swipeThresholdPx) {
                        triggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSwitchTabRelative(-1)
                    } else if (!triggered && totalDx < -swipeThresholdPx) {
                        triggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSwitchTabRelative(1)
                    }
                } else if (axisLock == 2) {
                    change.consume()
                    if (!triggered && totalDy < -swipeThresholdPx) {
                        triggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTabSwitcher()
                    } else if (!triggered && totalDy > swipeThresholdPx) {
                        triggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEditingUrlChange(true)
                    }
                }
            },
            onDragEnd = { horizontalDragOffsetPx = 0f },
            onDragCancel = { horizontalDragOffsetPx = 0f }
        )
    }

    val shouldShowContainer = when {
        isEditingUrl || findInPageVisible -> true
        isMaterialClassic || isSaferiGlass -> true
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
                isMaterialClassic -> Modifier.fillMaxWidth()
                effectiveStyle == NavBarStyle.CLASSIC && isTop -> Modifier.fillMaxWidth()
                effectiveStyle == NavBarStyle.CLASSIC && !isTop -> Modifier.fillMaxWidth().imePadding()
                isTop -> Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                isSaferiCompact -> Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 14.dp)
                else -> Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            }

            val constrainedWidthModifier = if (isMaterialClassic) {
                Modifier.fillMaxWidth()
            } else {
                Modifier.widthIn(max = 540.dp).fillMaxWidth()
            }

            Column(
                modifier = outerModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = !isTop && isBluma && showBlumaGestureHint && !isEditingUrl && !findInPageVisible,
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
                                color = MaterialTheme.colorScheme.outlineVariant,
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
                            fontFamily = blumaFonts.control,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = kiriStr("bluma_gesture_hint_got_it", R.string.bluma_gesture_hint_got_it),
                            tint = primaryColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (!isTop && isEditingUrl && suggestions.isNotEmpty()) {
                    SuggestionsDropdownCard(
                        styleMode = styleMode,
                        saferiEffectMode = saferiEffectMode,
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        solidFallbackColor = glassColor,
                        isDarkSurface = isDarkSurface,
                        suggestions = suggestions,
                        urlFont = blumaFonts.ui,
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
                        styleMode = styleMode,
                        saferiEffectMode = saferiEffectMode,
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        solidFallbackColor = glassColor,
                        isDarkSurface = isDarkSurface,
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

                // Theme-specific toolbar chrome
                when {
                    // SAFERI iOS 26: Detached floating elements (NO unified pill)
                    isSaferiGlass && !isEditingUrl && !findInPageVisible -> {
                        if (isSaferiCompact) {
                            Row(
                                modifier = Modifier
                                    .graphicsLayer { translationX = animatedCapsuleOffsetX }
                                    .animateContentSize(animationSpec = KiriSpring.standard())
                                    .saferiGlassSurface(
                                        shape = CircleShape,
                                        hazeState = hazeState,
                                        glassStyle = glassStyle,
                                        effectMode = saferiEffectMode,
                                        isPrivate = isPrivate,
                                        isDarkSurface = isDarkSurface
                                    )
                                    .then(swipeGestureModifier)
                                    .clickable(onClick = onExpandFromCompact)
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(
                                modifier = constrainedWidthModifier,
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Detached left circular button (Back when web, New Tab on Home)
                                DetachedCircularGlassButton(
                                    icon = if (canGoBack) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Add,
                                    contentDescription = if (canGoBack) kiriStr("nav_back", R.string.nav_back) else kiriStr("menu_new_tab", R.string.menu_new_tab),
                                    hazeState = hazeState,
                                    glassStyle = glassStyle,
                                    effectMode = saferiEffectMode,
                                    isDarkSurface = isDarkSurface,
                                    tint = onSurface,
                                    onClick = { if (canGoBack) onBack() else onOpenNewTab() }
                                )

                                // Detached centered domain capsule with integrated bottom progress
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .graphicsLayer { translationX = animatedCapsuleOffsetX }
                                        .saferiGlassSurface(
                                            shape = CircleShape,
                                            hazeState = hazeState,
                                            glassStyle = glassStyle,
                                            effectMode = saferiEffectMode,
                                            isPrivate = isPrivate,
                                            isDarkSurface = isDarkSurface
                                        )
                                        .then(swipeGestureModifier)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clickable { onEditingUrlChange(true) }
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                                tint = if (isSecure || isHome) primaryColor else MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(14.dp)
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
                                        if (!isHome) {
                                            IconButton(
                                                onClick = onReloadOrStop,
                                                colors = iconButtonColors,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (isLoading) {
                                        LinearProgressIndicator(
                                            progress = { animatedProgress },
                                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp),
                                            color = primaryColor,
                                            trackColor = Color.Transparent
                                        )
                                    }
                                }

                                // Detached right circular buttons: Tabs + Menu
                                DetachedCircularGlassButton(
                                    badgeCount = tabCount,
                                    contentDescription = kiriStr("nav_tabs", R.string.nav_tabs),
                                    hazeState = hazeState,
                                    glassStyle = glassStyle,
                                    effectMode = saferiEffectMode,
                                    isDarkSurface = isDarkSurface,
                                    tint = onSurface,
                                    onClick = onOpenTabSwitcher
                                )
                                DetachedCircularGlassButton(
                                    icon = Icons.Filled.MoreVert,
                                    contentDescription = kiriStr("nav_menu", R.string.nav_menu),
                                    hazeState = hazeState,
                                    glassStyle = glassStyle,
                                    effectMode = saferiEffectMode,
                                    isDarkSurface = isDarkSurface,
                                    tint = onSurface,
                                    onClick = onOpenPopupMenu
                                )
                            }
                        }
                    }

                    // BLUMA & MATERIAL CLASSIC (and active editing state in Saferi)
                    else -> {
                        val containerShape = when {
                            isMaterialClassic -> RoundedCornerShape(0.dp)
                            effectiveStyle == NavBarStyle.CLASSIC && isTop -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                            effectiveStyle == NavBarStyle.CLASSIC && !isTop -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            isBluma -> RoundedCornerShape(24.dp)
                            else -> RoundedCornerShape(26.dp)
                        }
                        val surfaceModifier = when {
                            isMaterialClassic -> Modifier.background(glassColor)
                            isSaferiGlass -> Modifier.saferiGlassSurface(
                                shape = containerShape,
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                effectMode = saferiEffectMode,
                                isPrivate = isPrivate,
                                isDarkSurface = isDarkSurface
                            )
                            else -> Modifier.adaptiveLiquidGlass(
                                styleMode = styleMode,
                                saferiEffectMode = saferiEffectMode,
                                shape = containerShape,
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                solidFallbackColor = glassColor,
                                isDarkSurface = isDarkSurface,
                                isPrivate = isPrivate
                            )
                        }
                        val innerInsetModifier = when {
                            isMaterialClassic -> Modifier.statusBarsPadding()
                            effectiveStyle == NavBarStyle.CLASSIC && isTop -> Modifier.statusBarsPadding()
                            effectiveStyle == NavBarStyle.CLASSIC && !isTop -> Modifier.navigationBarsPadding()
                            else -> Modifier
                        }

                        Box(
                            modifier = Modifier
                                .then(constrainedWidthModifier)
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
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(innerInsetModifier)
                            ) {
                                when {
                                    isEditingUrl -> {
                                        UrlEditingRow(
                                            textFieldValue = textFieldValue,
                                            clipboardText = clipboardText,
                                            urlFocusRequester = urlFocusRequester,
                                            primaryColor = primaryColor,
                                            onSurface = onSurface,
                                            urlFont = if (isBluma) blumaFonts.ui else FontFamily.Default,
                                            controlFont = if (isBluma) blumaFonts.control else FontFamily.Default,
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
                                            onPasteAndGo = { pasted ->
                                                onEditingUrlChange(false)
                                                onSubmitUrl(pasted)
                                            },
                                            onSubmit = {
                                                onEditingUrlChange(false)
                                                onSubmitUrl(textFieldValue.text)
                                            }
                                        )
                                    }

                                    isClassicTopCompact -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(onClick = onExpandFromCompact)
                                                .padding(horizontal = 16.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isSecure) Icons.Filled.Lock else Icons.Filled.Search,
                                                contentDescription = null,
                                                tint = primaryColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = displayLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = blumaFonts.editorial,
                                                color = onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    isMaterialClassic -> {
                                        // Material Classic: Chrome Android top bar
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
                                                labelFont = FontFamily.Default,
                                                labelSize = 14.sp,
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
                                        // Bluma Design: Clean single floating pill with Newsreader idle omnibox
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .combinedClickable(
                                                    onClick = { onEditingUrlChange(true) },
                                                    onLongClick = onOpenPopupMenu
                                                )
                                                .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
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
                                                            primaryColor.copy(alpha = 0.14f)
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
                                                fontSize = 15.sp,
                                                fontFamily = blumaFonts.editorial,
                                                fontWeight = FontWeight.Medium,
                                                color = onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!isHome && adBlockerEnabled && blockedAdsCount > 0) {
                                                Text(
                                                    text = "$blockedAdsCount",
                                                    fontSize = 11.sp,
                                                    fontFamily = blumaFonts.ui,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = primaryColor,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(primaryColor.copy(alpha = 0.14f))
                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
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
                                    if (isMaterialClassic) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }

                            // Bluma 2dp integrated Terracota progress bar clipped cleanly along bottom edge of pill
                            if (!isTop && isLoading) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(2.dp),
                                    color = primaryColor,
                                    trackColor = primaryColor.copy(alpha = 0.14f)
                                )
                            }
                        }
                    }
                }

                if (isTop && !isMaterialClassic && effectiveStyle == NavBarStyle.PILL && !isHome) {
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
                        styleMode = styleMode,
                        saferiEffectMode = saferiEffectMode,
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        solidFallbackColor = glassColor,
                        isDarkSurface = isDarkSurface,
                        suggestions = suggestions,
                        urlFont = blumaFonts.ui,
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
                        styleMode = styleMode,
                        saferiEffectMode = saferiEffectMode,
                        hazeState = hazeState,
                        glassStyle = glassStyle,
                        solidFallbackColor = glassColor,
                        isDarkSurface = isDarkSurface,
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

private fun Modifier.saferiGlassSurface(
    shape: Shape,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    effectMode: SaferiEffectMode,
    isPrivate: Boolean,
    isDarkSurface: Boolean
): Modifier = adaptiveLiquidGlass(
    styleMode = BrowserStyleMode.SAFERI_GLASS,
    saferiEffectMode = effectMode,
    shape = shape,
    hazeState = hazeState,
    glassStyle = glassStyle,
    solidFallbackColor = glassStyle.backgroundColor,
    isDarkSurface = isDarkSurface,
    isPrivate = isPrivate
)

@Composable
private fun DetachedCircularGlassButton(
    icon: ImageVector? = null,
    badgeCount: Int? = null,
    contentDescription: String,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    effectMode: SaferiEffectMode,
    isDarkSurface: Boolean,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .saferiGlassSurface(
                shape = CircleShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                effectMode = effectMode,
                isPrivate = false,
                isDarkSurface = isDarkSurface
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (badgeCount != null) {
            Text(
                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun UrlEditingRow(
    textFieldValue: TextFieldValue,
    clipboardText: String?,
    urlFocusRequester: FocusRequester,
    primaryColor: Color,
    onSurface: Color,
    urlFont: FontFamily,
    controlFont: FontFamily,
    iconButtonColors: IconButtonColors,
    onValueChange: (TextFieldValue) -> Unit,
    onClear: () -> Unit,
    onPasteAndGo: (String) -> Unit,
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
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface, fontFamily = urlFont),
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
                        fontFamily = urlFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                innerTextField()
            }
        )
        if (!clipboardText.isNullOrBlank()) {
            IconButton(
                onClick = { onPasteAndGo(clipboardText) },
                colors = iconButtonColors,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = FrostedIcons.Paste,
                    contentDescription = kiriStr("nav_paste_go", R.string.nav_paste_go),
                    tint = primaryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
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
                fontFamily = controlFont,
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
    labelFont: FontFamily,
    labelSize: androidx.compose.ui.unit.TextUnit,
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
            fontSize = labelSize,
            fontFamily = labelFont,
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
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = 1.6.dp,
                color = onSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp)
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
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    solidFallbackColor: Color,
    isDarkSurface: Boolean,
    suggestions: List<SearchSuggestion>,
    urlFont: FontFamily,
    onSelectSuggestion: (SearchSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .adaptiveLiquidGlass(
                styleMode = styleMode,
                saferiEffectMode = saferiEffectMode,
                shape = cardShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                solidFallbackColor = solidFallbackColor,
                isDarkSurface = isDarkSurface
            )
            .border(
                width = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = cardShape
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
                            fontFamily = urlFont,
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
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    solidFallbackColor: Color,
    isDarkSurface: Boolean,
    query: String,
    activeMatch: Int,
    totalMatches: Int,
    focusRequester: FocusRequester,
    iconButtonColors: IconButtonColors,
    onQueryChange: (String) -> Unit,
    onFindNext: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .adaptiveLiquidGlass(
                styleMode = styleMode,
                saferiEffectMode = saferiEffectMode,
                shape = CircleShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                solidFallbackColor = solidFallbackColor,
                isDarkSurface = isDarkSurface
            )
            .border(
                width = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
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
