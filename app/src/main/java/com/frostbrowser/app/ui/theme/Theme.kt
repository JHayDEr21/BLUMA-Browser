package com.frostbrowser.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val FrostDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CD4FF),
    onPrimary = Color(0xFF003352),
    primaryContainer = Color(0xFF004B74),
    onPrimaryContainer = Color(0xFFCFE9FF),
    secondary = Color(0xFFB5CADC),
    surface = Color(0xFF0E141A),
    surfaceContainerHigh = Color(0xFF1F2730),
    onSurface = Color(0xFFE1E6EC),
    onSurfaceVariant = Color(0xFFB7C3CE),
    outlineVariant = Color(0xFF3E4A56)
)

private val FrostLightColorScheme = lightColorScheme(
    primary = Color(0xFF006496),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE9FF),
    onPrimaryContainer = Color(0xFF001E31),
    secondary = Color(0xFF4F6170),
    surface = Color(0xFFF7FAFD),
    surfaceContainerHigh = Color(0xFFE7EFF6),
    onSurface = Color(0xFF181C20),
    onSurfaceVariant = Color(0xFF414951),
    outlineVariant = Color(0xFFC0CAD4)
)

/**
 * Tema Material 3 Expressive con colores dinamicos Material You en Android 12+ y fisicas de resorte.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FrostBrowserTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FrostDarkColorScheme
        else -> FrostLightColorScheme
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
