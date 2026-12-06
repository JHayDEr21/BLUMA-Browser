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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.frostbrowser.app.settings.AppThemeMode
import com.frostbrowser.app.settings.BlumaAccentStyle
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
    fontBundle: BlumaFontBundle,
    customFontFamily: FontFamily
): Typography {
    if (customFontFamily != FontFamily.Default) {
        return buildTypographyWithFontFamily(customFontFamily)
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

private fun buildClassicBlumaColorScheme(
    palette: ThemePaletteTokens,
    darkTheme: Boolean,
    isAmoled: Boolean,
    accentStyle: BlumaAccentStyle
): ColorScheme {
    val surfaceElevated = Color(
        red = palette.surfaceElevated.red,
        green = palette.surfaceElevated.green,
        blue = palette.surfaceElevated.blue,
        alpha = 1f
    )
    val primaryContrastSurface = if (darkTheme) Color(0xFF241F1B) else surfaceElevated
    val rawPrimary = Color(if (darkTheme) accentStyle.darkPrimaryArgb else accentStyle.lightPrimaryArgb)
    val rawSecondary = Color(if (darkTheme) accentStyle.darkSecondaryArgb else accentStyle.lightSecondaryArgb)
    val primary = TonalColorEngine.ensureContrastOnSurface(rawPrimary, primaryContrastSurface, darkTheme)
    val secondary = TonalColorEngine.ensureContrastOnSurface(rawSecondary, primaryContrastSurface, darkTheme)
    val onSurfaceVariant = TonalColorEngine.ensureContrastOnSurface(
        palette.textSecondary,
        primaryContrastSurface,
        darkTheme
    )
    val onPrimary = TonalColorEngine.highContrastContentColor(primary)

    return if (darkTheme) {
        val bg = if (isAmoled) Color.Black else Color(0xFF12100E)
        val card = if (isAmoled) Color(0xFF0A0807) else Color(0xFF1D1916)
        val elevated = if (isAmoled) Color(0xFF100D0B) else Color(0xFF241F1B)
        val primaryContainer = TonalColorEngine.blendOpaqueColors(card, primary, 0.24f)
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = TonalColorEngine.highContrastContentColor(primaryContainer),
            secondary = secondary,
            secondaryContainer = elevated,
            onSecondaryContainer = TonalColorEngine.highContrastContentColor(elevated),
            background = bg,
            surface = bg,
            surfaceDim = bg,
            surfaceContainerLowest = bg,
            surfaceContainerLow = card,
            surfaceContainer = card,
            surfaceContainerHigh = card,
            surfaceContainerHighest = elevated,
            onSurface = palette.textPrimary,
            onSurfaceVariant = onSurfaceVariant,
            outlineVariant = Color(0xFF75675D)
        )
    } else {
        val primaryContainer = TonalColorEngine.blendOpaqueColors(palette.bgBase, primary, 0.14f)
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = TonalColorEngine.highContrastContentColor(primaryContainer),
            secondary = secondary,
            secondaryContainer = surfaceElevated,
            onSecondaryContainer = TonalColorEngine.highContrastContentColor(surfaceElevated),
            background = palette.bgBase,
            surface = palette.bgBase,
            surfaceContainerLowest = palette.bgBase,
            surfaceContainerLow = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainer = Color(palette.surfaceGlass.red, palette.surfaceGlass.green, palette.surfaceGlass.blue, 1f),
            surfaceContainerHigh = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            surfaceContainerHighest = Color(palette.surfaceElevated.red, palette.surfaceElevated.green, palette.surfaceElevated.blue, 1f),
            onSurface = palette.textPrimary,
            onSurfaceVariant = onSurfaceVariant,
            outlineVariant = Color(0xFF817366)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FrostBrowserTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorSourceMode: ColorSourceMode = ColorSourceMode.CLASSIC,
    customColorArgb: Long = 0xFFD97757L,
    accentStyle: BlumaAccentStyle = BlumaAccentStyle.TERRACOTA,
    packTokens: ThemePackTokens = ThemePackManager.builtInTokens(),
    fontBundle: BlumaFontBundle = BlumaFontBundle(),
    customFontPath: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = resolveDarkTheme(themeMode)
    val isAmoled = themeMode == AppThemeMode.AMOLED && darkTheme
    val palette = if (darkTheme) packTokens.dark else packTokens.light

    val useMaterialYou = colorSourceMode == ColorSourceMode.WALLPAPER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        useMaterialYou -> {
            val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                base.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceDim = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0A0807),
                    surfaceContainer = Color(0xFF0A0807),
                    surfaceContainerHigh = Color(0xFF0A0807),
                    surfaceContainerHighest = Color(0xFF100D0B),
                    outlineVariant = Color(0xFF75675D)
                )
            } else {
                base
            }
        }
        colorSourceMode == ColorSourceMode.CUSTOM -> {
            TonalColorEngine.buildCustomColorScheme(
                seedColor = Color(customColorArgb),
                darkTheme = darkTheme,
                isAmoled = isAmoled
            )
        }
        else -> {
            buildClassicBlumaColorScheme(
                palette = palette,
                darkTheme = darkTheme,
                isAmoled = isAmoled,
                accentStyle = accentStyle
            )
        }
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
    val typography = remember(effectiveFonts, customFontFamily) {
        buildThemeTypography(effectiveFonts, customFontFamily)
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = typography,
        motionScheme = MotionScheme.expressive()
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            LocalCustomFontFamily provides effectiveFonts.editorial,
            LocalBlumaFonts provides effectiveFonts,
            LocalThemePackTokens provides packTokens,
            LocalIsAmoledMode provides isAmoled
        ) {
            content()
        }
    }
}

val LocalIsAmoledMode = androidx.compose.runtime.compositionLocalOf { false }
