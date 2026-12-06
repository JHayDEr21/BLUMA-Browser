package com.frostbrowser.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.browser.LongPressContextTarget
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.ui.theme.KiriSpring
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/**
 * Frosted glass modal sheet displayed on WebView long-press hitTestResult
 * (links, images, and linked images).
 */
@Composable
fun WebViewHitTestSheet(
    target: LongPressContextTarget?,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    onOpenNewTab: (url: String, isPrivate: Boolean, select: Boolean) -> Unit,
    onSaveImage: (imageUrl: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val blumaFonts = LocalBlumaFonts.current
    val copiedLinkMsg = kiriStr("menu_copied_link", R.string.menu_copied_link)
    val shareTitle = kiriStr("menu_share", R.string.menu_share)

    AnimatedVisibility(
        visible = target != null,
        enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.90f, animationSpec = KiriSpring.Standard),
        exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.92f)
    ) {
        target?.let { hit ->
            val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                alpha = (settings.glassOpacity + 0.12f).coerceIn(0.45f, 0.96f)
            )
            val cardStyle = remember(cardColor, settings.blurRadiusDp) {
                HazeStyle(
                    backgroundColor = cardColor,
                    tint = HazeTint(cardColor),
                    blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
                )
            }
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val sheetShape = RoundedCornerShape(28.dp)

            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.30f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .blumaLiquidGlass(
                                shape = sheetShape,
                                hazeState = hazeState,
                                glassStyle = cardStyle,
                                isDarkSurface = isDark,
                                shadowElevation = 12.dp
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val previewText = hit.linkUrl ?: hit.imageUrl ?: ""
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = blumaFonts.ui,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)
                        )

                        hit.linkUrl?.let { link ->
                            HitTestActionRow(Icons.Filled.Add, kiriStr("ctx_open_new_tab", R.string.ctx_open_new_tab)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                                onOpenNewTab(link, false, true)
                            }
                            HitTestActionRow(FrostedIcons.Grid, kiriStr("ctx_open_bg_tab", R.string.ctx_open_bg_tab)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                                onOpenNewTab(link, false, false)
                            }
                            HitTestActionRow(FrostedIcons.Incognito, kiriStr("ctx_open_private_tab", R.string.ctx_open_private_tab)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                                onOpenNewTab(link, true, true)
                            }
                        }

                        val copyOrShareUrl = hit.linkUrl ?: hit.imageUrl
                        if (copyOrShareUrl != null) {
                            HitTestActionRow(FrostedIcons.Copy, kiriStr("ctx_copy_link", R.string.ctx_copy_link)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("URL", copyOrShareUrl))
                                Toast.makeText(context, copiedLinkMsg, Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        }

                        hit.imageUrl?.let { img ->
                            HitTestActionRow(FrostedIcons.Wallpaper, kiriStr("ctx_download_image", R.string.ctx_download_image)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveImage(img)
                                onDismiss()
                            }
                        }

                        if (copyOrShareUrl != null) {
                            HitTestActionRow(FrostedIcons.Share, kiriStr("ctx_share", R.string.ctx_share)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                runCatching {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, copyOrShareUrl)
                                    }
                                    context.startActivity(Intent.createChooser(intent, shareTitle))
                                }
                                onDismiss()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HitTestActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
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
