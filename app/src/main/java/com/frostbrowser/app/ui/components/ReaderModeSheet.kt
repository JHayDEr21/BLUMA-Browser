package com.frostbrowser.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.BrowserDataStore
import com.frostbrowser.app.browser.ReaderArticle
import com.frostbrowser.app.browser.ReaderBackground
import com.frostbrowser.app.browser.ReaderFontStyle
import com.frostbrowser.app.browser.ReaderLineSpacing
import com.frostbrowser.app.browser.ReaderTextSize
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Subtle, editorial Reader Mode with a minimalist floating frosted bar offering
 * 4 tactile controls (Typography, Size, Background, Line Spacing) persisted in BrowserDataStore.
 */
@Composable
fun ReaderModeSheet(
    visible: Boolean,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    dataStore: BrowserDataStore,
    article: ReaderArticle,
    onClose: () -> Unit
) {
    val blumaFonts = LocalBlumaFonts.current
    val haptic = LocalHapticFeedback.current
    val readerHaze = rememberHazeState()
    var controlsExpanded by remember { mutableStateOf(true) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + slideInVertically(KiriSpring.standard()) { it / 8 },
        exit = fadeOut(KiriSpring.Tight) + slideOutVertically(KiriSpring.tight()) { it / 8 }
    ) {
        val bgSpec = dataStore.readerBackground
        val bgColor by animateColorAsState(Color(bgSpec.bgHex), KiriSpring.gentle(), label = "readerBg")
        val textColor by animateColorAsState(Color(bgSpec.inkHex), KiriSpring.gentle(), label = "readerInk")
        val mutedColor by animateColorAsState(Color(bgSpec.mutedHex), KiriSpring.gentle(), label = "readerMuted")
        val isDarkCanvas = bgColor.luminance() < 0.5f

        val bodyFont = when (dataStore.readerFontStyle) {
            ReaderFontStyle.EDITORIAL -> blumaFonts.editorial
            ReaderFontStyle.CLEAN -> FontFamily.SansSerif
        }
        val fontSize = dataStore.readerTextSize.sizeSp
        val lineMultiplier = dataStore.readerLineSpacing.multiplier

        val listState = rememberLazyListState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .hazeSource(state = readerHaze)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClose()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = kiriStr("reader_close", R.string.reader_close),
                                tint = textColor
                            )
                        }
                        Column {
                            Text(
                                text = kiriStr("reader_mode_title", R.string.reader_mode_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = blumaFonts.control,
                                fontWeight = FontWeight.SemiBold,
                                color = mutedColor
                            )
                            if (article.siteName.isNotBlank()) {
                                Text(
                                    text = article.siteName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = blumaFonts.ui,
                                    color = mutedColor.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(textColor.copy(alpha = 0.08f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                controlsExpanded = !controlsExpanded
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Aa",
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = textColor
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            val fadePx = 22.dp.toPx()
                            if (listState.canScrollBackward && size.height > fadePx) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black),
                                        startY = 0f,
                                        endY = fadePx
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                        },
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        top = 14.dp,
                        bottom = if (controlsExpanded) 184.dp else 48.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = article.title.ifBlank { kiriStr("reader_untitled", R.string.reader_untitled) },
                            fontSize = (fontSize + 8f).sp,
                            lineHeight = (fontSize + 14f).sp,
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    if (article.blocks.isEmpty()) {
                        item {
                            Text(
                                text = kiriStr("reader_empty", R.string.reader_empty),
                                fontSize = fontSize.sp,
                                lineHeight = (fontSize * lineMultiplier).sp,
                                fontFamily = bodyFont,
                                color = mutedColor
                            )
                        }
                    } else {
                        items(article.blocks) { block ->
                            when (block.kind) {
                                "h" -> Text(
                                    text = block.text,
                                    fontSize = (fontSize + 3f).sp,
                                    lineHeight = ((fontSize + 3f) * 1.32f).sp,
                                    fontFamily = bodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textColor,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                                "q" -> Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(32.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = block.text,
                                        fontSize = fontSize.sp,
                                        lineHeight = (fontSize * lineMultiplier).sp,
                                        fontFamily = bodyFont,
                                        fontStyle = FontStyle.Italic,
                                        color = mutedColor
                                    )
                                }
                                else -> Text(
                                    text = block.text,
                                    fontSize = fontSize.sp,
                                    lineHeight = (fontSize * lineMultiplier).sp,
                                    fontFamily = bodyFont,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }

            // Minimalist floating frosted bar with 4 tactile controls
            AnimatedVisibility(
                visible = controlsExpanded,
                enter = fadeIn(KiriSpring.Standard) + slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = KiriSpring.standard()
                ),
                exit = fadeOut(KiriSpring.Tight) + slideOutVertically(
                    targetOffsetY = { it / 2 },
                    animationSpec = KiriSpring.tight()
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                val barBg = if (isDarkCanvas) {
                    Color(0xFF161210).copy(alpha = 0.88f)
                } else {
                    Color(0xFFFAF9F5).copy(alpha = 0.90f)
                }
                val barStyle = remember(barBg, settings.blurRadiusDp) {
                    HazeStyle(
                        backgroundColor = barBg,
                        tint = HazeTint(barBg),
                        blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
                    )
                }
                val activeChipBg = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkCanvas) 0.28f else 0.16f)
                val activeChipBorder = MaterialTheme.colorScheme.primary
                val controlInk = if (isDarkCanvas) Color(0xFFF4F1EA) else Color(0xFF1C1B19)
                val barShape = RoundedCornerShape(24.dp)

                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .blumaLiquidGlass(
                            shape = barShape,
                            hazeState = readerHaze,
                            glassStyle = barStyle,
                            isDarkSurface = isDarkCanvas,
                            shadowElevation = 10.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: Typography (Editorial vs Sans) + Line Spacing (1.55 vs 1.85)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReaderControlChip(
                                label = kiriStr("reader_font_editorial", R.string.reader_font_editorial),
                                selected = dataStore.readerFontStyle == ReaderFontStyle.EDITORIAL,
                                activeBg = activeChipBg,
                                activeBorder = activeChipBorder,
                                textColor = controlInk,
                                fontFamily = blumaFonts.editorial,
                                modifier = Modifier.weight(1f)
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dataStore.updateReaderFontStyle(ReaderFontStyle.EDITORIAL)
                            }
                            ReaderControlChip(
                                label = kiriStr("reader_font_clean", R.string.reader_font_clean),
                                selected = dataStore.readerFontStyle == ReaderFontStyle.CLEAN,
                                activeBg = activeChipBg,
                                activeBorder = activeChipBorder,
                                textColor = controlInk,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.weight(1f)
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dataStore.updateReaderFontStyle(ReaderFontStyle.CLEAN)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReaderControlChip(
                                label = "1.55",
                                selected = dataStore.readerLineSpacing == ReaderLineSpacing.NORMAL,
                                activeBg = activeChipBg,
                                activeBorder = activeChipBorder,
                                textColor = controlInk,
                                fontFamily = blumaFonts.ui
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dataStore.updateReaderLineSpacing(ReaderLineSpacing.NORMAL)
                            }
                            ReaderControlChip(
                                label = "1.85",
                                selected = dataStore.readerLineSpacing == ReaderLineSpacing.WIDE,
                                activeBg = activeChipBg,
                                activeBorder = activeChipBorder,
                                textColor = controlInk,
                                fontFamily = blumaFonts.ui
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dataStore.updateReaderLineSpacing(ReaderLineSpacing.WIDE)
                            }
                        }
                    }

                    HorizontalDivider(color = controlInk.copy(alpha = 0.08f))

                    // Row 2: 4 Text Sizes (15, 17, 19, 22) + 4 Backgrounds (Parchment, Sepia, Charcoal, AMOLED)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            ReaderTextSize.entries.forEach { sizeOption ->
                                ReaderControlChip(
                                    label = "${sizeOption.label}sp",
                                    selected = dataStore.readerTextSize == sizeOption,
                                    activeBg = activeChipBg,
                                    activeBorder = activeChipBorder,
                                    textColor = controlInk,
                                    fontFamily = blumaFonts.ui
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    dataStore.updateReaderTextSize(sizeOption)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReaderBackground.entries.forEach { bgOption ->
                                val selected = dataStore.readerBackground == bgOption
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(bgOption.bgHex))
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else controlInk.copy(alpha = 0.28f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            dataStore.updateReaderBackground(bgOption)
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderControlChip(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeBorder: Color,
    textColor: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) activeBg else textColor.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (selected) activeBorder else textColor.copy(alpha = 0.14f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontFamily = fontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}
