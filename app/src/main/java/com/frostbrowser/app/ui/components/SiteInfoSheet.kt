package com.frostbrowser.app.ui.components

import android.content.Intent
import android.net.Uri
import android.net.http.SslCertificate
import android.provider.Settings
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriFmt
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.settings.BrowserSettingsStore
import com.frostbrowser.app.ui.theme.KiriSpring
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun SiteInfoSheet(
    visible: Boolean,
    hazeState: HazeState,
    settings: BrowserSettingsStore,
    url: String,
    certificate: SslCertificate?,
    blockedAdsCount: Int,
    onToggleSiteShield: () -> Unit,
    onToggleJavaScript: () -> Unit,
    onTogglePopups: () -> Unit,
    onClearSiteData: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = surfaceHigh.copy(alpha = (settings.glassOpacity + 0.12f).coerceIn(0.45f, 0.96f))
    val style = remember(glassColor, settings.blurRadiusDp) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = settings.blurRadiusDp.coerceAtLeast(16f).dp
        )
    }

    val host = remember(url) {
        runCatching { Uri.parse(url).host?.removePrefix("www.") }.getOrNull() ?: url
    }
    val isHttps = url.startsWith("https://", ignoreCase = true)
    val isInternal = url.startsWith("frost://") || url.startsWith("about:")
    val isWhitelisted = settings.isSiteWhitelisted(host)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(KiriSpring.Standard) + scaleIn(initialScale = 0.92f, animationSpec = KiriSpring.Standard),
        exit = fadeOut(KiriSpring.Tight) + scaleOut(targetScale = 0.94f)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .hazeEffect(state = hazeState, style = style)
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isHttps -> MaterialTheme.colorScheme.primaryContainer
                                        isInternal -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.errorContainer
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isInternal) FrostedIcons.Info else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = when {
                                    isHttps -> MaterialTheme.colorScheme.onPrimaryContainer
                                    isInternal -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = host,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isInternal -> kiriStr("site_info_internal", R.string.site_info_internal)
                                    isHttps -> kiriStr("site_info_secure", R.string.site_info_secure)
                                    else -> kiriStr("site_info_not_secure", R.string.site_info_not_secure)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isHttps) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = kiriStr("close", R.string.close), modifier = Modifier.size(18.dp))
                        }
                    }

                    val certOwner = certificate?.issuedTo?.cName?.takeIf { it.isNotBlank() }
                        ?: certificate?.issuedBy?.oName?.takeIf { it.isNotBlank() }
                    if (!certOwner.isNullOrBlank()) {
                        Text(
                            text = kiriFmt("site_info_cert_issued", R.string.site_info_cert_issued, certOwner),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!isInternal) {
                        Text(
                            text = kiriFmt("site_info_blocked_here", R.string.site_info_blocked_here, blockedAdsCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        SiteToggleRow(
                            title = kiriStr("site_info_shield_site", R.string.site_info_shield_site),
                            subtitle = if (settings.adBlockerEnabled && !isWhitelisted) {
                                kiriStr("site_info_shield_active", R.string.site_info_shield_active)
                            } else {
                                kiriStr("site_info_shield_paused", R.string.site_info_shield_paused)
                            },
                            checked = settings.adBlockerEnabled && !isWhitelisted,
                            onToggle = onToggleSiteShield
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Text(
                        text = kiriStr("site_info_perms", R.string.site_info_perms),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SiteToggleRow(
                        title = kiriStr("site_info_javascript", R.string.site_info_javascript),
                        subtitle = null,
                        checked = settings.javaScriptEnabled,
                        onToggle = onToggleJavaScript
                    )

                    SiteToggleRow(
                        title = kiriStr("site_info_popups", R.string.site_info_popups),
                        subtitle = null,
                        checked = settings.blockPopups,
                        onToggle = onTogglePopups
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = kiriStr("site_info_app_perms", R.string.site_info_app_perms),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isInternal) {
                            val clearedMsg = kiriStr("site_info_cookies_cleared", R.string.site_info_cookies_cleared)
                            FilledTonalButton(
                                onClick = {
                                    onClearSiteData()
                                    Toast.makeText(context, clearedMsg, Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = kiriStr("site_info_clear_cookies", R.string.site_info_clear_cookies),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun SiteToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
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
            modifier = Modifier.scale(0.82f)
        )
    }
}
