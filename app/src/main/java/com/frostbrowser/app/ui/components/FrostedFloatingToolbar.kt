package com.frostbrowser.app.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.settings.FrostIntensity
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Barra flotante inferior Frosted Glass tipo píldora con alto contraste,
 * animación al hacer scroll y soporte compacto de búsqueda en página.
 */
@Composable
fun FrostedFloatingToolbar(
    visible: Boolean,
    hazeState: HazeState,
    frostIntensity: FrostIntensity,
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
    findInPageVisible: Boolean,
    findQuery: String,
    findActiveMatch: Int,
    findTotalMatches: Int,
    onEditingUrlChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onOpenTabSwitcher: () -> Unit,
    onOpenPopupMenu: () -> Unit,
    onFindQueryChange: (String) -> Unit,
    onFindNext: (Boolean) -> Unit,
    onCloseFindInPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val glassColor = surfaceHigh.copy(alpha = frostIntensity.surfaceAlpha)
    val glassStyle = remember(glassColor, frostIntensity) {
        HazeStyle(
            backgroundColor = glassColor,
            tint = HazeTint(glassColor),
            blurRadius = frostIntensity.blurRadius
        )
    }

    val onSurface = MaterialTheme.colorScheme.onSurface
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
        }
    }
    LaunchedEffect(findInPageVisible) {
        if (findInPageVisible) {
            findFocusRequester.requestFocus()
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pageProgress"
    )

    AnimatedVisibility(
        visible = visible || isEditingUrl || findInPageVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeIn(spring(stiffness = Spring.StiffnessMedium)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + fadeOut(spring(stiffness = Spring.StiffnessMediumLow)),
        modifier = modifier
    ) {
        CompositionLocalProvider(LocalContentColor provides onSurface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Barra compacta de "Buscar en la página"
                AnimatedVisibility(visible = findInPageVisible) {
                    Row(
                        modifier = Modifier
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
                            value = findQuery,
                            onValueChange = onFindQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onFindNext(true) }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(findFocusRequester)
                                .padding(vertical = 8.dp),
                            decorationBox = { inner ->
                                if (findQuery.isEmpty()) {
                                    Text(
                                        text = "Buscar en la página...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                inner()
                            }
                        )
                        if (findQuery.isNotEmpty()) {
                            Text(
                                text = "$findActiveMatch/$findTotalMatches",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = { onFindNext(false) },
                            colors = iconButtonColors,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(FrostedIcons.ChevronUp, contentDescription = "Anterior", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onFindNext(true) },
                            colors = iconButtonColors,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(FrostedIcons.ChevronDown, contentDescription = "Siguiente", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = onCloseFindInPage,
                            colors = iconButtonColors,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar búsqueda", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Píldora flotante principal
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .hazeEffect(state = hazeState, style = glassStyle)
                        .border(
                            width = 0.5.dp,
                            color = if (isPrivate) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.58f)
                            },
                            shape = RoundedCornerShape(28.dp)
                        )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedVisibility(
                            visible = isLoading,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            )
                        }

                        if (isEditingUrl) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Buscar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BasicTextField(
                                    value = textFieldValue,
                                    onValueChange = { textFieldValue = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Uri,
                                        imeAction = ImeAction.Go
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onGo = {
                                            onEditingUrlChange(false)
                                            onSubmitUrl(textFieldValue.text)
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(urlFocusRequester)
                                        .padding(vertical = 8.dp),
                                    decorationBox = { innerTextField ->
                                        if (textFieldValue.text.isEmpty()) {
                                            Text(
                                                text = "Buscar o escribir URL...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        innerTextField()
                                    }
                                )
                                if (textFieldValue.text.isNotEmpty()) {
                                    IconButton(
                                        onClick = { textFieldValue = TextFieldValue("") },
                                        colors = iconButtonColors,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Limpiar",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onEditingUrlChange(false)
                                        onSubmitUrl(textFieldValue.text)
                                    },
                                    colors = iconButtonColors,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Text(
                                        text = "Ir",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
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
                                        contentDescription = "Atrás",
                                        modifier = Modifier.size(20.dp)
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
                                        contentDescription = "Adelante",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                val isHome = url == TabManager.FROST_HOME_URL
                                val displayLabel = remember(url, isPrivate) {
                                    when {
                                        isHome && isPrivate -> "Pestaña privada"
                                        isHome -> "Inicio Frost"
                                        else -> runCatching {
                                            val parsed = Uri.parse(url)
                                            parsed.host?.removePrefix("www.") ?: url
                                        }.getOrDefault(url)
                                    }
                                }
                                val isSecure = url.startsWith("https://", ignoreCase = true)

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPrivate) {
                                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                                            } else {
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                                            }
                                        )
                                        .clickable { onEditingUrlChange(true) }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isPrivate -> FrostedIcons.Incognito
                                            isHome -> FrostedIcons.Home
                                            isSecure -> Icons.Filled.Lock
                                            else -> Icons.Filled.Search
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            isPrivate -> MaterialTheme.colorScheme.tertiary
                                            isSecure || isHome -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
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
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onReloadOrStop,
                                    enabled = !isHome,
                                    colors = iconButtonColors,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLoading) Icons.Filled.Close else Icons.Filled.Refresh,
                                        contentDescription = if (isLoading) "Detener" else "Recargar",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Botón selector de pestañas con alto contraste garantizado
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .border(
                                            width = 1.6.dp,
                                            color = onSurface.copy(alpha = 0.88f),
                                            shape = RoundedCornerShape(11.dp)
                                        )
                                        .clickable(onClick = onOpenTabSwitcher),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (tabCount > 99) "99+" else tabCount.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurface
                                    )
                                }

                                IconButton(
                                    onClick = onOpenPopupMenu,
                                    colors = iconButtonColors,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "Menú",
                                        modifier = Modifier.size(20.dp)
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
