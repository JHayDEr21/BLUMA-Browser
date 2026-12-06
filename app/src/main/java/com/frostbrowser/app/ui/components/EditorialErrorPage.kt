package com.frostbrowser.app.ui.components

import android.net.Uri
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.ui.theme.LocalBlumaFonts

/**
 * Editorial Bluma error screen replacing Chromium's default error page on main-frame failures,
 * styled harmoniously across AMOLED, Dark, and Parchment themes.
 */
@Composable
fun EditorialErrorPage(
    url: String,
    errorCode: Int?,
    errorMessage: String,
    onRetry: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val blumaFonts = LocalBlumaFonts.current
    val haptic = LocalHapticFeedback.current
    val host = remember(url) {
        runCatching { Uri.parse(url).host?.removePrefix("www.") }.getOrNull()?.takeIf { it.isNotBlank() } ?: url
    }
    val readableCode = remember(errorCode) {
        readableErrorLabel(errorCode)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = 0.8.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FrostedIcons.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }

            if (readableCode != null) {
                Text(
                    text = readableCode,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = blumaFonts.ui,
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Text(
                text = kiriStr("offline_error_title", R.string.offline_error_title),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = blumaFonts.editorial,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = host,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = blumaFonts.ui,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = blumaFonts.ui,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRetry()
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = kiriStr("offline_error_retry", R.string.offline_error_retry),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShare()
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = kiriStr("offline_error_share", R.string.offline_error_share),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun readableErrorLabel(errorCode: Int?): String? = when (errorCode) {
    null -> null
    WebViewClient.ERROR_HOST_LOOKUP -> "ERR_NAME_NOT_RESOLVED ($errorCode)"
    WebViewClient.ERROR_CONNECT -> "ERR_CONNECTION_FAILED ($errorCode)"
    WebViewClient.ERROR_TIMEOUT -> "ERR_TIMED_OUT ($errorCode)"
    WebViewClient.ERROR_FAILED_SSL_HANDSHAKE -> "ERR_SSL_HANDSHAKE ($errorCode)"
    WebViewClient.ERROR_IO -> "ERR_NETWORK_IO ($errorCode)"
    WebViewClient.ERROR_REDIRECT_LOOP -> "ERR_TOO_MANY_REDIRECTS ($errorCode)"
    WebViewClient.ERROR_TOO_MANY_REQUESTS -> "ERR_TOO_MANY_REQUESTS ($errorCode)"
    WebViewClient.ERROR_UNSUPPORTED_SCHEME -> "ERR_UNKNOWN_URL_SCHEME ($errorCode)"
    else -> "ERR_CODE ($errorCode)"
}
