package com.frostbrowser.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.R
import com.frostbrowser.app.i18n.kiriStr
import com.frostbrowser.app.ui.theme.LocalBlumaFonts
import com.frostbrowser.app.ui.theme.blumaLiquidGlass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle

/**
 * Compact frosted floating Find-in-page bar docked above the navigation pill,
 * connected to WebView.findAllAsync and findNext with Inter tabular match counters.
 */
@Composable
fun FindInPageBar(
    hazeState: HazeState,
    glassStyle: HazeStyle,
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
    val blumaFonts = LocalBlumaFonts.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .blumaLiquidGlass(
                shape = CircleShape,
                hazeState = hazeState,
                glassStyle = glassStyle,
                isDarkSurface = isDarkSurface,
                shadowElevation = 8.dp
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
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = onSurface,
                fontFamily = blumaFonts.ui
            ),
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
                        fontFamily = blumaFonts.ui,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                inner()
            }
        )
        if (query.isNotEmpty()) {
            Text(
                text = "$activeMatch/$totalMatches",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = blumaFonts.ui,
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (totalMatches > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onFindNext(false)
            },
            enabled = totalMatches > 0,
            colors = iconButtonColors,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                FrostedIcons.ChevronUp,
                contentDescription = kiriStr("nav_prev_match", R.string.nav_prev_match),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onFindNext(true)
            },
            enabled = totalMatches > 0,
            colors = iconButtonColors,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                FrostedIcons.ChevronDown,
                contentDescription = kiriStr("nav_next_match", R.string.nav_next_match),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClose()
            },
            colors = iconButtonColors,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = kiriStr("nav_close_find", R.string.nav_close_find),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
