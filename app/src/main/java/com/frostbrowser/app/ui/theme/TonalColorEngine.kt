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
            val primary = hsv(hue, (sat * 0.78f).coerceIn(0.28f, 0.85f), 0.90f)
            val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF14110F) else Color(0xFFFAF8F5)
            val primaryContainer = hsv(hue, (sat * 0.72f).coerceIn(0.24f, 0.78f), 0.30f)
            val onPrimaryContainer = hsv(hue, (sat * 0.30f).coerceIn(0.10f, 0.42f), 0.95f)

            val secondary = hsv(secondaryHue, (sat * 0.56f).coerceIn(0.20f, 0.72f), 0.84f)
            val onSecondary = if (secondary.luminance() > 0.45f) Color(0xFF14110F) else Color(0xFFFAF8F5)
            val secondaryContainer = hsv(secondaryHue, (sat * 0.45f).coerceIn(0.16f, 0.60f), 0.25f)
            val onSecondaryContainer = hsv(secondaryHue, 0.22f, 0.93f)

            val tertiary = hsv(tertiaryHue, (sat * 0.62f).coerceIn(0.22f, 0.76f), 0.86f)
            val onTertiary = if (tertiary.luminance() > 0.45f) Color(0xFF14110F) else Color(0xFFFAF8F5)
            val tertiaryContainer = hsv(tertiaryHue, (sat * 0.50f).coerceIn(0.18f, 0.64f), 0.27f)
            val onTertiaryContainer = hsv(tertiaryHue, 0.24f, 0.94f)

            val tintBase = hsv(hue, (sat * 0.28f).coerceIn(0.06f, 0.28f), 0.14f)
            val bgCanvas = if (isAmoled) Color.Black else blend(Color(0xFF12100E), tintBase, 0.20f)
            val cardSurface = if (isAmoled) Color(0xFF0A0807) else blend(Color(0xFF1D1916), tintBase, 0.28f)
            val cardElevated = if (isAmoled) Color(0xFF100D0B) else blend(Color(0xFF241F1B), tintBase, 0.32f)
            val outline = hsv(hue, (sat * 0.32f).coerceIn(0.10f, 0.36f), 0.48f)
            val outlineVariant = primary.copy(alpha = if (isAmoled) 0.20f else 0.22f)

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
                onSurfaceVariant = blend(Color(0xFFA69E95), primary, 0.14f),
                outline = outline,
                outlineVariant = outlineVariant
            )
        } else {
            val primary = hsv(hue, sat.coerceIn(0.35f, 0.90f), 0.62f)
            val onPrimary = if (primary.luminance() > 0.52f) Color(0xFF1C1B19) else Color.White
            val primaryContainer = hsv(hue, (sat * 0.42f).coerceIn(0.16f, 0.55f), 0.92f)
            val onPrimaryContainer = hsv(hue, (sat * 0.85f).coerceIn(0.35f, 0.90f), 0.24f)

            val secondary = hsv(secondaryHue, (sat * 0.52f).coerceIn(0.20f, 0.72f), 0.56f)
            val onSecondary = if (secondary.luminance() > 0.52f) Color(0xFF1C1B19) else Color.White
            val secondaryContainer = hsv(secondaryHue, (sat * 0.30f).coerceIn(0.14f, 0.45f), 0.90f)
            val onSecondaryContainer = hsv(secondaryHue, 0.65f, 0.24f)

            val tertiary = hsv(tertiaryHue, (sat * 0.55f).coerceIn(0.22f, 0.75f), 0.58f)
            val onTertiary = if (tertiary.luminance() > 0.52f) Color(0xFF1C1B19) else Color.White
            val tertiaryContainer = hsv(tertiaryHue, (sat * 0.32f).coerceIn(0.14f, 0.48f), 0.91f)
            val onTertiaryContainer = hsv(tertiaryHue, 0.65f, 0.25f)

            val lightTint = hsv(hue, (sat * 0.24f).coerceIn(0.06f, 0.26f), 0.96f)
            val bgCanvas = blend(Color(0xFFF5F3EE), lightTint, 0.22f)
            val cardLow = blend(Color(0xFFFAF9F5), lightTint, 0.26f)
            val cardHigh = blend(Color(0xFFEAE6DD), lightTint, 0.28f)
            val cardHighest = blend(Color(0xFFE2DDD3), lightTint, 0.32f)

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
                onSurfaceVariant = Color(0xFF6B665E),
                outline = hsv(hue, 0.25f, 0.52f),
                outlineVariant = primary.copy(alpha = 0.22f)
            )
        }
    }

    private fun hsv(h: Float, s: Float, v: Float): Color {
        return Color(AndroidColor.HSVToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))))
    }

    private fun blend(a: Color, b: Color, ratio: Float): Color {
        val t = ratio.coerceIn(0f, 1f)
        return Color(
            red = a.red * (1f - t) + b.red * t,
            green = a.green * (1f - t) + b.green * t,
            blue = a.blue * (1f - t) + b.blue * t,
            alpha = 1f
        )
    }
}
