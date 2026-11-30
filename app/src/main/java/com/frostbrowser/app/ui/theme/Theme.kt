package com.frostbrowser.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.frostbrowser.app.settings.AppThemeMode
import java.io.File

private val FrostDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CD4FF),
    onPrimary = Color(0xFF003352),
    primaryContainer = Color(0xFF004B74),
    onPrimaryContainer = Color(0xFFCFE9FF),
    secondary = Color(0xFFB5CADC),
    surface = Color(0xFF0E141A),
    surfaceContainerHigh = Color(0xFF1F2730),
    onSurface = Color(0xFFF0F4F8),
    onSurfaceVariant = Color(0xFFC4CFD9),
    outlineVariant = Color(0xFF4B5866)
)

private val FrostLightColorScheme = lightColorScheme(
    primary = Color(0xFF006496),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE9FF),
    onPrimaryContainer = Color(0xFF001E31),
    secondary = Color(0xFF4F6170),
    surface = Color(0xFFF7FAFD),
    surfaceContainerHigh = Color(0xFFE7EFF6),
    onSurface = Color(0xFF14191F),
    onSurfaceVariant = Color(0xFF414951),
    outlineVariant = Color(0xFFC0CAD4)
)

val LocalCustomFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }

@Composable
fun resolveDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK, AppThemeMode.AMOLED -> true
}

fun buildTypographyWithFontFamily(fontFamily: FontFamily): Typography {
    val base = Typography()
    if (fontFamily == FontFamily.Default) return base
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FrostBrowserTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColors: Boolean = true,
    customFontPath: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = resolveDarkTheme(themeMode)
    val baseScheme = when {
        dynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FrostDarkColorScheme
        else -> FrostLightColorScheme
    }

    val colorScheme = if (themeMode == AppThemeMode.AMOLED) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF060608),
            surfaceContainer = Color(0xFF0D0E12),
            surfaceContainerHigh = Color(0xFF15171D),
            surfaceContainerHighest = Color(0xFF1D2028)
        )
    } else {
        baseScheme
    }

    val customFontFamily = remember(customFontPath) {
        val file = customFontPath?.let(::File)
        if (file != null && file.exists() && file.length() > 0L) {
            runCatching { FontFamily(Font(file)) }.getOrDefault(FontFamily.Default)
        } else {
            FontFamily.Default
        }
    }
    val typography = remember(customFontFamily) {
        buildTypographyWithFontFamily(customFontFamily)
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = typography,
        motionScheme = MotionScheme.expressive()
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            LocalCustomFontFamily provides customFontFamily
        ) {
            content()
        }
    }
}
