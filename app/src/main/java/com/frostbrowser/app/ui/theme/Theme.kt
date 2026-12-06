package com.frostbrowser.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BlumaAccentStyle
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.ColorSourceMode
import java.io.File

val LocalCustomFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }

@Composable
fun resolveDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK, AppThemeMode.AMOLED -> true
}

fun buildThemeTypography(
    styleMode: BrowserStyleMode,
    fontBundle: BlumaFontBundle,
    customFontFamily: FontFamily
): Typography {
    if (customFontFamily != FontFamily.Default) {
        return buildTypographyWithFontFamily(customFontFamily)
    }
    if (styleMode != BrowserStyleMode.BLUMA_DESIGN) {
        return Typography()
    }
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontBundle.editorial),
        displayMedium = base.displayMedium.copy(fontFamily = fontBundle.editorial, fontSize = 32.sp, lineHeight = 38.sp),
        displaySmall = base.displaySmall.copy(fontFamily = fontBundle.editorial),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontBundle.editorial),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontBundle.editorial),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontBundle.editorial, fontSize = 20.sp, lineHeight = 26.sp),
        titleLarge = base.titleLarge.copy(fontFamily = fontBundle.editorial, fontSize = 20.sp),
        titleMedium = base.titleMedium.copy(fontFamily = fontBundle.control),
        titleSmall = base.titleSmall.copy(fontFamily = fontBundle.control),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontBundle.editorial),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontBundle.ui),
        bodySmall = base.bodySmall.copy(fontFamily = fontBundle.ui),
        labelLarge = base.labelLarge.copy(fontFamily = fontBundle.control),
        labelMedium = base.labelMedium.copy(fontFamily = fontBundle.control),
        labelSmall = base.labelSmall.copy(fontFamily = fontBundle.ui)
    )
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

private fun buildPaletteColorScheme(
    styleMode: BrowserStyleMode,
    palette: ThemePaletteTokens,
    darkTheme: Boolean,
    accentStyle: BlumaAccentStyle,
    customSeedColor: Color?
): ColorScheme {
    val primary = when {
        customSeedColor != null -> customSeedColor
        styleMode == BrowserStyleMode.BLUMA_DESIGN -> Color(if (darkTheme) accentStyle.darkPrimaryArgb else accentStyle.lightPrimaryArgb)
        else -> palette.accentPrimary
    }
    val secondary = when {
        customSeedColor != null -> Color(
            red = (customSeedColor.red * 0.85f + 0.12f).coerceIn(0f, 1f),
            green = (customSeedColor.green * 0.85f + 0.12f).coerceIn(0f, 1f),
            blue = (customSeedColor.blue * 0.85f + 0.12f).coerceIn(0f, 1f)
        )
        styleMode == BrowserStyleMode.BLUMA_DESIGN -> Color(if (darkTheme) accentStyle.darkSecondaryArgb else accentStyle.lightSecondaryArgb)
        else -> palette.accentSecondary
    }
    val onPrimary = if (primary.luminance() > 0.52f) Color(0xFF141210) else Color.White

    return if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.24f),
            onPrimaryContainer = palette.textPrimary,
            secondary = secondary,
            secondaryContainer = palette.surfaceElevated.copy(alpha = 1f),
            onSecondaryContainer = palette.textPrimary,
            background = palette.bgBase,
            surface = palette.bgBase,
            surfaceContainerLowest = palette.bgBase,
            surfaceContainerLow = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainer = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainerHigh = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            surfaceContainerHighest = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outlineVariant = palette.borderGlass
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.16f),
            onPrimaryContainer = palette.textPrimary,
            secondary = secondary,
            secondaryContainer = palette.surfaceElevated.copy(alpha = 1f),
            onSecondaryContainer = palette.textPrimary,
            background = palette.bgBase,
            surface = palette.bgBase,
            surfaceContainerLowest = palette.bgBase,
            surfaceContainerLow = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainer = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainerHigh = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            surfaceContainerHighest = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            outlineVariant = palette.borderGlass
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FrostBrowserTheme(
    styleMode: BrowserStyleMode = BrowserStyleMode.BLUMA_DESIGN,
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorSourceMode: ColorSourceMode = ColorSourceMode.CLASSIC,
    customColorArgb: Long = 0xFFD97757L,
    dynamicColors: Boolean = true,
    accentStyle: BlumaAccentStyle = BlumaAccentStyle.TERRACOTA,
    packTokens: ThemePackTokens = ThemePackManager.builtInTokens(styleMode),
    fontBundle: BlumaFontBundle = BlumaFontBundle(),
    customFontPath: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = resolveDarkTheme(themeMode)
    val palette = if (darkTheme) packTokens.dark else packTokens.light

    val effectiveSource = when (styleMode) {
        BrowserStyleMode.SAFERI_GLASS -> ColorSourceMode.CLASSIC // Strictly NO Material You
        BrowserStyleMode.BLUMA_DESIGN,
        BrowserStyleMode.MATERIAL_CLASSIC -> colorSourceMode
    }

    val useMaterialYou = effectiveSource == ColorSourceMode.WALLPAPER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val baseScheme = if (useMaterialYou) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val seedColor = if (effectiveSource == ColorSourceMode.CUSTOM) Color(customColorArgb) else null
        buildPaletteColorScheme(styleMode, palette, darkTheme, accentStyle, seedColor)
    }

    val colorScheme = if (themeMode == AppThemeMode.AMOLED && styleMode != BrowserStyleMode.BLUMA_DESIGN) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0C),
            surfaceContainer = Color(0xFF121216),
            surfaceContainerHigh = Color(0xFF1C1C22),
            surfaceContainerHighest = Color(0xFF24242C)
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
    val effectiveFonts = remember(fontBundle, customFontFamily) {
        if (customFontFamily != FontFamily.Default) {
            BlumaFontBundle(editorial = customFontFamily, ui = customFontFamily, control = customFontFamily)
        } else {
            fontBundle
        }
    }
    val typography = remember(styleMode, effectiveFonts, customFontFamily) {
        buildThemeTypography(styleMode, effectiveFonts, customFontFamily)
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = typography,
        motionScheme = MotionScheme.expressive()
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            LocalCustomFontFamily provides if (styleMode == BrowserStyleMode.BLUMA_DESIGN) effectiveFonts.editorial else customFontFamily,
            LocalBlumaFonts provides effectiveFonts,
            LocalThemePackTokens provides packTokens
        ) {
            content()
        }
    }
}
