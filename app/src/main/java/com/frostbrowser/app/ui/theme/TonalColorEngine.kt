package com.frostbrowser.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

/**
 * Computes a complete Material 3 tonal palette from any custom seed color
 * without external dependencies (HSL/HSV tonal derivation + AMOLED/Dark/Light surfaces).
 */
object TonalColorEngine {

    fun buildCustomColorScheme(
        seedColor: Color,
        darkTheme: Boolean,
        isAmoled: Boolean
    ): ColorScheme {
        val hsl = FloatArray(3)
        AndroidColor.colorToHSV(seedColor.toArgb(), hsl)
        val hue = hsl[0]
        val sat = hsl[1].coerceIn(0.22f, 0.92f)

        val secondaryHue = (hue + 18f) % 360f
        val tertiaryHue = (hue + 48f) % 360f

        return if (darkTheme) {
            val tintBase = hsv(hue, (sat * 0.28f).coerceIn(0.06f, 0.28f), 0.14f)
            val bgCanvas = if (isAmoled) Color.Black else Color(0xFF12100E)
            val cardSurface = if (isAmoled) Color(0xFF0A0807) else blendOpaqueColors(Color(0xFF1D1916), tintBase, 0.28f)
            val cardElevated = if (isAmoled) Color(0xFF100D0B) else blendOpaqueColors(Color(0xFF241F1B), tintBase, 0.32f)
            val primary = ensureContrastOnSurface(
                hsv(hue, (sat * 0.78f).coerceIn(0.28f, 0.85f), 0.90f),
                Color(0xFF241F1B),
                darkTheme = true
            )
            val onPrimary = highContrastContentColor(primary)
            val primaryContainer = hsv(hue, (sat * 0.72f).coerceIn(0.24f, 0.78f), 0.30f)
            val onPrimaryContainer = highContrastContentColor(primaryContainer)

            val secondary = ensureContrastOnSurface(
                hsv(secondaryHue, (sat * 0.56f).coerceIn(0.20f, 0.72f), 0.84f),
                Color(0xFF241F1B),
                darkTheme = true
            )
            val onSecondary = highContrastContentColor(secondary)
            val secondaryContainer = hsv(secondaryHue, (sat * 0.45f).coerceIn(0.16f, 0.60f), 0.25f)
            val onSecondaryContainer = highContrastContentColor(secondaryContainer)

            val tertiary = ensureContrastOnSurface(
                hsv(tertiaryHue, (sat * 0.62f).coerceIn(0.22f, 0.76f), 0.86f),
                Color(0xFF241F1B),
                darkTheme = true
            )
            val onTertiary = highContrastContentColor(tertiary)
            val tertiaryContainer = hsv(tertiaryHue, (sat * 0.50f).coerceIn(0.18f, 0.64f), 0.27f)
            val onTertiaryContainer = highContrastContentColor(tertiaryContainer)
            val outline = Color(0xFF8A7B70)
            val outlineVariant = Color(0xFF75675D)
            val onSurfaceVariant = ensureContrastOnSurface(
                blendOpaqueColors(Color(0xFFA69E95), primary, 0.14f),
                cardElevated,
                darkTheme = true
            )

            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = bgCanvas,
                surface = bgCanvas,
                surfaceDim = bgCanvas,
                surfaceTint = primary,
                surfaceContainerLowest = bgCanvas,
                surfaceContainerLow = cardSurface,
                surfaceContainer = cardSurface,
                surfaceContainerHigh = cardSurface,
                surfaceContainerHighest = cardElevated,
                onSurface = Color(0xFFF4F1EA),
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                outlineVariant = outlineVariant
            )
        } else {
            val lightTint = hsv(hue, (sat * 0.24f).coerceIn(0.06f, 0.26f), 0.96f)
            val bgCanvas = blendOpaqueColors(Color(0xFFF5F3EE), lightTint, 0.22f)
            val cardLow = blendOpaqueColors(Color(0xFFFAF9F5), lightTint, 0.26f)
            val cardHigh = blendOpaqueColors(Color(0xFFEAE6DD), lightTint, 0.28f)
            val cardHighest = blendOpaqueColors(Color(0xFFE2DDD3), lightTint, 0.32f)
            val primary = ensureContrastOnSurface(
                hsv(hue, sat.coerceIn(0.35f, 0.90f), 0.62f),
                cardHighest,
                darkTheme = false
            )
            val onPrimary = highContrastContentColor(primary)
            val primaryContainer = hsv(hue, (sat * 0.42f).coerceIn(0.16f, 0.55f), 0.92f)
            val onPrimaryContainer = highContrastContentColor(primaryContainer)

            val secondary = ensureContrastOnSurface(
                hsv(secondaryHue, (sat * 0.52f).coerceIn(0.20f, 0.72f), 0.56f),
                cardHighest,
                darkTheme = false
            )
            val onSecondary = highContrastContentColor(secondary)
            val secondaryContainer = hsv(secondaryHue, (sat * 0.30f).coerceIn(0.14f, 0.45f), 0.90f)
            val onSecondaryContainer = highContrastContentColor(secondaryContainer)

            val tertiary = ensureContrastOnSurface(
                hsv(tertiaryHue, (sat * 0.55f).coerceIn(0.22f, 0.75f), 0.58f),
                cardHighest,
                darkTheme = false
            )
            val onTertiary = highContrastContentColor(tertiary)
            val tertiaryContainer = hsv(tertiaryHue, (sat * 0.32f).coerceIn(0.14f, 0.48f), 0.91f)
            val onTertiaryContainer = highContrastContentColor(tertiaryContainer)
            val onSurfaceVariant = ensureContrastOnSurface(
                Color(0xFF6B665E),
                cardHighest,
                darkTheme = false
            )

            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = bgCanvas,
                surface = bgCanvas,
                surfaceDim = cardHigh,
                surfaceTint = primary,
                surfaceContainerLowest = bgCanvas,
                surfaceContainerLow = cardLow,
                surfaceContainer = cardLow,
                surfaceContainerHigh = cardHigh,
                surfaceContainerHighest = cardHighest,
                onSurface = Color(0xFF1C1B19),
                onSurfaceVariant = onSurfaceVariant,
                outline = Color(0xFF71675D),
                outlineVariant = Color(0xFF817366)
            )
        }
    }

    fun highContrastContentColor(background: Color): Color {
        return if (
            contrastRatio(Color.White, background) >= contrastRatio(Color.Black, background)
        ) {
            Color.White
        } else {
            Color.Black
        }
    }

    fun ensureContrastOnSurface(
        foreground: Color,
        background: Color,
        darkTheme: Boolean,
        minimumRatio: Float = 4.5f
    ): Color {
        if (contrastRatio(foreground, background) >= minimumRatio) return foreground

        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(foreground.toArgb(), hsv)
        if (darkTheme) {
            if (contrastRatio(hsv(hsv[0], hsv[1], 1f), background) >= minimumRatio) {
                var lowerValue = hsv[2]
                var upperValue = 1f
                repeat(24) {
                    val value = (lowerValue + upperValue) / 2f
                    if (contrastRatio(hsv(hsv[0], hsv[1], value), background) >= minimumRatio) {
                        upperValue = value
                    } else {
                        lowerValue = value
                    }
                }
                return hsv(hsv[0], hsv[1], upperValue)
            }

            if (contrastRatio(hsv(hsv[0], 0f, 1f), background) < minimumRatio) return Color.White
            var lowerSaturation = 0f
            var upperSaturation = hsv[1]
            repeat(24) {
                val saturation = (lowerSaturation + upperSaturation) / 2f
                if (contrastRatio(hsv(hsv[0], saturation, 1f), background) >= minimumRatio) {
                    lowerSaturation = saturation
                } else {
                    upperSaturation = saturation
                }
            }
            return hsv(hsv[0], lowerSaturation, 1f)
        }

        if (contrastRatio(hsv(hsv[0], hsv[1], 0f), background) < minimumRatio) return Color.Black
        var lowerValue = 0f
        var upperValue = hsv[2]
        repeat(24) {
            val value = (lowerValue + upperValue) / 2f
            if (contrastRatio(hsv(hsv[0], hsv[1], value), background) >= minimumRatio) {
                lowerValue = value
            } else {
                upperValue = value
            }
        }
        return hsv(hsv[0], hsv[1], lowerValue)
    }

    private fun contrastRatio(foreground: Color, background: Color): Float {
        val foregroundLuminance = foreground.luminance()
        val backgroundLuminance = background.luminance()
        val lighter = maxOf(foregroundLuminance, backgroundLuminance)
        val darker = minOf(foregroundLuminance, backgroundLuminance)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    private fun hsv(h: Float, s: Float, v: Float): Color {
        return Color(AndroidColor.HSVToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))))
    }

    fun blendOpaqueColors(a: Color, b: Color, ratio: Float): Color {
        val t = ratio.coerceIn(0f, 1f)
        return Color(
            red = a.red * (1f - t) + b.red * t,
            green = a.green * (1f - t) + b.green * t,
            blue = a.blue * (1f - t) + b.blue * t,
            alpha = 1f
        )
    }
}
