package com.frostbrowser.app.ui.components

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import com.frostbrowser.app.browser.FaviconLoader
import com.frostbrowser.app.browser.SearchSuggestion
import com.frostbrowser.app.browser.SuggestionKind
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.LocalIsAmoledMode
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.abs
import kotlin.math.hypot

@Immutable
data class TabPeekInfo(
    val title: String,
    val url: String,
    val isPrivate: Boolean
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FrostedFloatingToolbar(
    visible: Boolean,
    hazeState: HazeState,
    blurRadius: Dp,
    glassOpacity: Float,
    swipeToSwitchTabsEnabled: Boolean,
    showReloadButton: Boolean,
    showTabsButton: Boolean,
    url: String,
    isPrivate: Boolean,
    isLoading: Boolean,
    progress: Float,
    tabCount: Int,
    prevTabPeek: TabPeekInfo? = null,
    nextTabPeek: TabPeekInfo? = null,
    blockedAdsCount: Int,
    adBlockerEnabled: Boolean,
    isEditingUrl: Boolean,
    suggestions: List<SearchSuggestion>,
    findInPageVisible: Boolean,
    findQuery: String,
    findActiveMatch: Int,
    findTotalMatches: Int,
    isTranslating: Boolean = false,
    isPageTranslated: Boolean = false,
    showingOriginalTranslation: Boolean = false,
    onToggleTranslationOriginal: () -> Unit = {},
    onEditingUrlChange: (Boolean) -> Unit,
    onUrlDraftChange: (String) -> Unit,
    onOpenSiteInfo: () -> Unit,
    onReloadOrStop: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onOpenPopupMenu: () -> Unit,
    onSwitchTabRelative: (Int) -> Unit,
    onFindQueryChange: (String) -> Unit,
    onFindNext: (Boolean) -> Unit,
    onCloseFindInPage: () -> Unit,
    showBlumaGestureHint: Boolean = false,
    onDismissBlumaGestureHint: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val blumaFonts = LocalBlumaFonts.current
    val isAmoled = LocalIsAmoledMode.current
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = when {
        isDarkSurface && isAmoled -> Color(0xFF0E0C0B).copy(alpha = glassOpacity.coerceAtLeast(0.90f))
        isDarkSurface -> Color(0xFF14110F).copy(alpha = glassOpacity.coerceAtLeast(0.86f))
        else -> surfaceHigh.copy(alpha = glassOpacity.coerceIn(0.78f, 0.92f))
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
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
    val filamentAlpha by animateFloatAsState(
        targetValue = if (isLoading) 1f else 0f,
        animationSpec = tween(durationMillis = if (isLoading) 120 else 360),
        label = "filamentAlpha"
    )
    val filamentPulse = if (filamentAlpha > 0.01f) {
        val transition = rememberInfiniteTransition(label = "filamentPulse")
        transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "filamentPulseValue"
        ).value
    } else {
        1f
    }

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
    val swipeThresholdPx = with(density) { 48.dp.toPx() }
    var horizontalDragOffsetPx by remember { mutableFloatStateOf(0f) }
    var peekDirection by remember { mutableIntStateOf(0) } // -1 prev (drag right), +1 next (drag left)
    var swipeArmed by remember { mutableStateOf(false) }
    val animatedCapsuleOffsetX by animateFloatAsState(
        targetValue = horizontalDragOffsetPx,
        animationSpec = KiriSpring.Tight,
        label = "blumaSwipeOffset"
    )

    val activePeekInfo = when (peekDirection) {
        -1 -> prevTabPeek
        1 -> nextTabPeek
        else -> null
    }

    val touchSlopPx = viewConfig.touchSlop
    val swipeGestureModifier = Modifier.pointerInput(
        swipeToSwitchTabsEnabled,
        swipeThresholdPx,
        touchSlopPx,
        tabCount
    ) {
        var totalDx = 0f
        var totalDy = 0f
        var axisLock = 0 // 0 = undecided, 1 = horizontal, 2 = vertical
        var verticalTriggered = false
        detectDragGestures(
            onDragStart = {
                totalDx = 0f
                totalDy = 0f
                axisLock = 0
                verticalTriggered = false
                horizontalDragOffsetPx = 0f
                peekDirection = 0
                swipeArmed = false
            },
            onDrag = { change, dragAmount ->
                totalDx += dragAmount.x
                totalDy += dragAmount.y
                if (axisLock == 0 && hypot(totalDx, totalDy) > touchSlopPx) {
                    axisLock = when {
                        swipeToSwitchTabsEnabled && abs(totalDx) > abs(totalDy) * 1.5f -> 1
                        abs(totalDy) > abs(totalDx) * 1.5f -> 2
                        else -> 0
                    }
                }
                if (axisLock == 1) {
                    change.consume()
                    horizontalDragOffsetPx = totalDx.coerceIn(-swipeThresholdPx * 1.1f, swipeThresholdPx * 1.1f)
                    if (tabCount > 1 && abs(totalDx) > touchSlopPx) {
                        val candidateDir = if (totalDx > 0f) -1 else 1
                        if (peekDirection != candidateDir) {
                            peekDirection = candidateDir
                        }
                        val nowArmed = abs(totalDx) >= swipeThresholdPx
                        if (nowArmed && !swipeArmed) {
                            swipeArmed = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (!nowArmed && swipeArmed) {
                            swipeArmed = false
                        }
                    }
                } else if (axisLock == 2) {
                    change.consume()
                    if (!verticalTriggered && totalDy < -swipeThresholdPx) {
                        verticalTriggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTabSwitcher()
                    } else if (!verticalTriggered && totalDy > swipeThresholdPx) {
                        verticalTriggered = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEditingUrlChange(true)
                    }
                }
            },
            onDragEnd = {
                val commitDir = if (swipeArmed) peekDirection else 0
                horizontalDragOffsetPx = 0f
                peekDirection = 0
                swipeArmed = false
                if (commitDir != 0) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSwitchTabRelative(commitDir)
                }
            },
            onDragCancel = {
                horizontalDragOffsetPx = 0f
                peekDirection = 0
                swipeArmed = false
            }
        )
    }

    val shouldShowContainer = isEditingUrl || findInPageVisible || visible

    AnimatedVisibility(
        visible = shouldShowContainer,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = KiriSpring.standard()
        ) + fadeIn(KiriSpring.Standard),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = KiriSpring.gentle()
        ) + fadeOut(KiriSpring.Gentle),
        modifier = modifier
    ) {
        CompositionLocalProvider(LocalContentColor provides onSurface) {
            val constrainedWidthModifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = !isHome && (isTranslating || isPageTranslated) && !isEditingUrl && !findInPageVisible,
                    enter = fadeIn(KiriSpring.Standard) + slideInVertically(
                        initialOffsetY = { it / 2 },
                        animationSpec = KiriSpring.standard()
                    ),
                    exit = fadeOut(KiriSpring.Tight) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    Row(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .clip(CircleShape)
                            .hazeEffect(state = hazeState, style = glassStyle)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .clickable(enabled = !isTranslating, onClick = onToggleTranslationOriginal)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 1.8.dp,
                                color = primaryColor
                            )
                            Text(
                                text = kiriStr("translate_translating", R.string.translate_translating),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = blumaFonts.control,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface
                            )
                        } else {
                            Icon(
                                imageVector = FrostedIcons.Translate,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (showingOriginalTranslation) {
                                    kiriStr("translate_chip_original", R.string.translate_chip_original)
                                } else {
                                    kiriStr("translate_chip_translated", R.string.translate_chip_translated)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = blumaFonts.control,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showBlumaGestureHint && !isEditingUrl && !findInPageVisible && !isTranslating && !isPageTranslated,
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

                if (isEditingUrl && suggestions.isNotEmpty()) {
                    SuggestionsDropdownCard(
                        hazeState = hazeState,
                        glassStyle = glassStyle,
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

                AnimatedVisibility(
                    visible = findInPageVisible,
                    enter = fadeIn(KiriSpring.Standard) + slideInVertically(
                        initialOffsetY = { it / 2 },
                        animationSpec = KiriSpring.standard()
                    ),
                    exit = fadeOut(KiriSpring.Tight) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    Column {
                        FindInPageBar(
                            hazeState = hazeState,
                            glassStyle = glassStyle,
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
                }

                AnimatedVisibility(
                    visible = activePeekInfo != null && !isEditingUrl,
                    enter = fadeIn(KiriSpring.Tight) + scaleIn(initialScale = 0.92f, animationSpec = KiriSpring.Tight) + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.92f) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    activePeekInfo?.let { peek ->
                        TabPeekMicroCard(
                            peek = peek,
                            direction = peekDirection,
                            armed = swipeArmed,
                            hazeState = hazeState,
                            glassStyle = glassStyle,
                            isDarkSurface = isDarkSurface
                        )
                    }
                }

                val containerShape = RoundedCornerShape(24.dp)

                Box(
                    modifier = Modifier
                        .then(constrainedWidthModifier)
                        .graphicsLayer { translationX = animatedCapsuleOffsetX }
                        .animateContentSize(animationSpec = KiriSpring.standard())
                        .blumaLiquidGlass(
                            shape = containerShape,
                            hazeState = hazeState,
                            glassStyle = glassStyle,
                            isDarkSurface = isDarkSurface,
                            isPrivate = isPrivate,
                            shadowElevation = 10.dp
                        )
                        .drawWithContent {
                            drawContent()
                            if (filamentAlpha > 0.01f) {
                                val radiusPx = 24.dp.toPx().coerceAtMost(size.height / 2f)
                                val topPath = Path().apply {
                                    moveTo(0f, radiusPx)
                                    arcTo(
                                        rect = Rect(0f, 0f, radiusPx * 2f, radiusPx * 2f),
                                        startAngleDegrees = 180f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo((size.width - radiusPx).coerceAtLeast(radiusPx), 0f)
                                    arcTo(
                                        rect = Rect((size.width - radiusPx * 2f).coerceAtLeast(0f), 0f, size.width, radiusPx * 2f),
                                        startAngleDegrees = 270f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                }
                                val revealRight = size.width * animatedProgress.coerceIn(0.06f, 1f)
                                val glowAlpha = filamentAlpha * filamentPulse
                                val filamentBrush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFD97757).copy(alpha = glowAlpha),
                                        Color(0xFFE8A87C).copy(alpha = glowAlpha),
                                        Color.White.copy(alpha = 0.92f * glowAlpha)
                                    ),
                                    startX = 0f,
                                    endX = revealRight.coerceAtLeast(1f)
                                )
                                clipRect(left = 0f, top = 0f, right = revealRight, bottom = radiusPx + 8.dp.toPx()) {
                                    drawPath(
                                        path = topPath,
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFD97757).copy(alpha = 0.36f * glowAlpha),
                                                Color(0xFFE8A87C).copy(alpha = 0.48f * glowAlpha),
                                                Color.White.copy(alpha = 0.56f * glowAlpha)
                                            ),
                                            startX = 0f,
                                            endX = revealRight.coerceAtLeast(1f)
                                        ),
                                        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawPath(
                                        path = topPath,
                                        brush = filamentBrush,
                                        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                        .then(swipeGestureModifier)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (isEditingUrl) {
                            UrlEditingRow(
                                textFieldValue = textFieldValue,
                                clipboardText = clipboardText,
                                urlFocusRequester = urlFocusRequester,
                                primaryColor = primaryColor,
                                onSurface = onSurface,
                                urlFont = blumaFonts.ui,
                                controlFont = blumaFonts.control,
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
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onEditingUrlChange(true)
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onOpenPopupMenu()
                                        }
                                    )
                                    .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPrivate) {
                                                MaterialTheme.colorScheme.tertiaryContainer
                                            } else if (isSecure || isHome) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.errorContainer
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
                                            isPrivate -> MaterialTheme.colorScheme.onTertiaryContainer
                                            isSecure || isHome -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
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
                                if (isPrivate) {
                                    Text(
                                        text = kiriStr("incognito_pill_badge", R.string.incognito_pill_badge),
                                        fontSize = 10.sp,
                                        fontFamily = blumaFonts.control,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f))
                                            .border(
                                                width = 0.6.dp,
                                                color = Color(0x33E8A87C),
                                                shape = CircleShape
                                            )
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                if (!isHome && adBlockerEnabled && blockedAdsCount > 0) {
                                    Text(
                                        text = "$blockedAdsCount",
                                        fontSize = 11.sp,
                                        fontFamily = blumaFonts.ui,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                if (showReloadButton && !isHome) {
                                    IconButton(
                                        onClick = onReloadOrStop,
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                                            contentDescription = if (isLoading) {
                                                kiriStr("menu_stop", R.string.menu_stop)
                                            } else {
                                                kiriStr("menu_reload", R.string.menu_reload)
                                            },
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                if (showTabsButton) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                width = 1.5.dp,
                                                color = onSurface,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable(onClick = onOpenTabSwitcher),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (tabCount > 99) "99+" else tabCount.toString(),
                                            fontSize = 11.sp,
                                            fontFamily = blumaFonts.ui,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = onSurface
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onOpenPopupMenu,
                                    colors = iconButtonColors,
                                    modifier = Modifier.size(34.dp)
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
                }
            }
        }
    }
}

@Composable
private fun TabPeekMicroCard(
    peek: TabPeekInfo,
    direction: Int,
    armed: Boolean,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    isDarkSurface: Boolean
) {
    val context = LocalContext.current
    val blumaFonts = LocalBlumaFonts.current
    val isHome = TabManager.isInternalHomeUrl(peek.url)
    val faviconBitmap by produceState<Bitmap?>(
        initialValue = if (isHome) null else FaviconLoader.getCachedFromMemory(peek.url),
        key1 = peek.url
    ) {
        value = if (isHome) null else FaviconLoader.loadFavicon(context, peek.url)
    }

    val borderColor = if (armed) {
        Color(0xFFD97757).copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }

    Row(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .widthIn(max = 310.dp)
            .blumaLiquidGlass(
                shape = CircleShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                isDarkSurface = isDarkSurface,
                isPrivate = peek.isPrivate,
                shadowElevation = 10.dp
            )
            .border(
                width = if (armed) 1.2.dp else 0.7.dp,
                color = borderColor,
                shape = CircleShape
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (direction < 0) {
                Icons.AutoMirrored.Filled.ArrowBack
            } else {
                Icons.AutoMirrored.Filled.ArrowForward
            },
            contentDescription = null,
            tint = if (armed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            val bmp = faviconBitmap
            when {
                bmp != null && !bmp.isRecycled -> {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                    )
                }
                peek.isPrivate -> {
                    Icon(
                        imageVector = FrostedIcons.Incognito,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                isHome -> {
                    Icon(
                        imageVector = FrostedIcons.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                else -> {
                    Text(
                        text = peek.title.firstOrNull()?.uppercaseChar()?.toString() ?: "B",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Text(
            text = peek.title.ifBlank { peek.url },
            style = MaterialTheme.typography.labelMedium,
            fontFamily = blumaFonts.editorial,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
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
private fun SuggestionsDropdownCard(
    hazeState: HazeState,
    glassStyle: HazeStyle,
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
            .blumaLiquidGlass(
                shape = cardShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                isDarkSurface = isDarkSurface,
                shadowElevation = 8.dp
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
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}
