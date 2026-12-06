package com.frostbrowser.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.ReaderTheme
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.LocalCustomFontFamily
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Modo Lectura "Niebla": vista inmersiva libre de anuncios con fuente personalizada .ttf y 3 temas.
 */
@Composable
fun ReaderModeSheet(
    visible: Boolean,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    articleTitle: String,
    paragraphs: List<String>,
    onClose: () -> Unit
) {
    val customFont = LocalCustomFontFamily.current
    val blumaFonts = LocalBlumaFonts.current
    val editorialFont = if (settings.browserStyleMode == BrowserStyleMode.BLUMA_DESIGN) {
        blumaFonts.editorial
    } else {
        customFont
    }
    val isClassic = settings.browserStyleMode == BrowserStyleMode.MATERIAL_CLASSIC

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + slideInVertically(KiriSpring.standard()) { it / 6 },
        exit = fadeOut(KiriSpring.Tight) + slideOutVertically { it / 6 }
    ) {
        val (bgColor, textColor, mutedColor) = when (settings.readerTheme) {
            ReaderTheme.GLASS -> Triple(
                if (isClassic) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                MaterialTheme.colorScheme.onSurface,
                MaterialTheme.colorScheme.onSurfaceVariant
            )
            ReaderTheme.AMOLED -> Triple(
                Color.Black,
                Color(0xFFF5F5F5),
                Color(0xFFA3A3A3)
            )
            ReaderTheme.SEPIA -> Triple(
                Color(0xFFF5F3EE),
                Color(0xFF2B2520),
                Color(0xFF78716C)
            )
        }

        val glassStyle = remember(settings.blurRadiusDp, bgColor) {
            HazeStyle(
                backgroundColor = bgColor,
                tint = HazeTint(bgColor),
                blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
            )
        }

        val baseModifier = if (settings.readerTheme == ReaderTheme.GLASS && !isClassic) {
            Modifier
                .fillMaxSize()
                .hazeEffect(state = hazeState, style = glassStyle)
        } else {
            Modifier
                .fillMaxSize()
                .background(bgColor)
        }

        Box(modifier = baseModifier, contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = kiriStr("reader_close", R.string.reader_close),
                                tint = textColor
                            )
                        }
                        Text(
                            text = kiriStr("reader_mode_title", R.string.reader_mode_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TextButton(
                            onClick = { settings.updateReaderFontSizeSp(settings.readerFontSizeSp - 2f) }
                        ) {
                            Text("A-", color = textColor, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = { settings.updateReaderFontSizeSp(settings.readerFontSizeSp + 2f) }
                        ) {
                            Text("A+", color = textColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = settings.readerTheme == theme,
                            onClick = { settings.updateReaderTheme(theme) },
                            label = { Text(kiriStr(theme.labelKey, theme.labelRes)) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = articleTitle.ifBlank { kiriStr("reader_untitled", R.string.reader_untitled) },
                            fontSize = (settings.readerFontSizeSp + 6f).sp,
                            lineHeight = (settings.readerFontSizeSp + 12f).sp,
                            fontFamily = editorialFont,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.28f)
                                .height(2.dp)
                                .clip(CircleShape)
                                .border(1.dp, mutedColor.copy(alpha = 0.4f), CircleShape)
                        )
                    }

                    if (paragraphs.isEmpty()) {
                        item {
                            Text(
                                text = kiriStr("reader_empty", R.string.reader_empty),
                                fontSize = settings.readerFontSizeSp.sp,
                                fontFamily = editorialFont,
                                color = mutedColor
                            )
                        }
                    } else {
                        items(paragraphs) { paragraph ->
                            Text(
                                text = paragraph,
                                fontSize = settings.readerFontSizeSp.sp,
                                lineHeight = (settings.readerFontSizeSp * 1.55f).sp,
                                fontFamily = editorialFont,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}
