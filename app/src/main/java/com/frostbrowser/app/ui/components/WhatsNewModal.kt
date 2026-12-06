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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.BuildConfig
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/**
 * Editorial frosted glass modal presenting "What's new in this version" release notes
 * whenever a user upgrades or opens Release Notes from Settings -> About Bluma.
 */
@Composable
fun WhatsNewModal(
    visible: Boolean,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    notesText: String,
    onDismiss: () -> Unit
) {
    val blumaFonts = LocalBlumaFonts.current
    val haptic = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.92f, animationSpec = KiriSpring.Standard),
        exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.94f)
    ) {
        val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
        val glassColor = surfaceHigh.copy(alpha = (settings.glassOpacity + 0.14f).coerceIn(0.68f, 0.96f))
        val glassStyle = remember(glassColor, settings.blurRadiusDp) {
            HazeStyle(
                backgroundColor = glassColor,
                tint = HazeTint(glassColor),
                blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
            )
        }
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val modalShape = RoundedCornerShape(28.dp)

        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.34f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .blumaLiquidGlass(
                            shape = modalShape,
                            hazeState = hazeState,
                            glassStyle = glassStyle,
                            isDarkSurface = isDark,
                            shadowElevation = 14.dp
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = kiriFmt("whats_new_version_badge", R.string.whats_new_version_badge, BuildConfig.VERSION_NAME),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = blumaFonts.ui,
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = kiriStr("whats_new_title", R.string.whats_new_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = blumaFonts.editorial,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = kiriStr("close", R.string.close),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = notesText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = blumaFonts.ui,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(kiriStr("whats_new_dismiss", R.string.whats_new_dismiss))
                    }
                }
            }
        }
    }
}
