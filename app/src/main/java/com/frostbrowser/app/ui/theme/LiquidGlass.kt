package com.frostbrowser.app.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.frostbrowser.app.settings.BrowserStyleMode
import com.frostbrowser.app.settings.SaferiEffectMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect

/**
 * AGSL specular Fresnel refraction shader for Android 13+ (API 33+)
 * simulating real Liquid Glass optical edge highlights with zero extra dependencies.
 */
private const val LIQUID_REFRACTION_AGSL = """
uniform float2 uSize;
uniform float4 uTintTop;
uniform float4 uTintBottom;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / max(uSize, float2(1.0, 1.0));
    float edgeX = min(uv.x, 1.0 - uv.x);
    float edgeY = min(uv.y, 1.0 - uv.y);
    float edgeDist = min(edgeX * 2.4, edgeY * 2.4);
    float fresnel = pow(clamp(1.0 - edgeDist * 2.2, 0.0, 1.0), 2.3);
    float diagonal = clamp(1.0 - (uv.x * 0.55 + uv.y * 0.75), 0.0, 1.0);
    half4 rim = mix(half4(uTintBottom), half4(uTintTop), half(diagonal));
    return rim * half(0.28 * fresnel + 0.07 * diagonal);
}
"""

fun Modifier.adaptiveLiquidGlass(
    styleMode: BrowserStyleMode,
    saferiEffectMode: SaferiEffectMode,
    shape: Shape,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    solidFallbackColor: Color,
    isDarkSurface: Boolean,
    isPrivate: Boolean = false
): Modifier {
    if (styleMode == BrowserStyleMode.MATERIAL_CLASSIC) {
        return this
            .clip(shape)
            .background(solidFallbackColor)
    }

    val useSpecularRefraction = styleMode == BrowserStyleMode.BLUMA_DESIGN ||
        (styleMode == BrowserStyleMode.SAFERI_GLASS && saferiEffectMode == SaferiEffectMode.LIQUID_GLASS)

    val borderBrush = when {
        isPrivate -> SolidColor(Color(0xFFA855F7).copy(alpha = 0.72f))
        useSpecularRefraction -> Brush.linearGradient(
            listOf(
                if (isDarkSurface) Color.White.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.88f),
                if (isDarkSurface) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.10f),
                if (isDarkSurface) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.60f)
            )
        )
        else -> SolidColor(
            if (isDarkSurface) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)
        )
    }

    val agslOverlay = if (useSpecularRefraction && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Modifier.drawWithCache {
            val shader = RuntimeShader(LIQUID_REFRACTION_AGSL).apply {
                setFloatUniform("uSize", size.width, size.height)
                if (isDarkSurface) {
                    setFloatUniform("uTintTop", 1f, 0.98f, 0.95f, 0.55f)
                    setFloatUniform("uTintBottom", 0.91f, 0.66f, 0.49f, 0.18f)
                } else {
                    setFloatUniform("uTintTop", 1f, 1f, 1f, 0.72f)
                    setFloatUniform("uTintBottom", 0.85f, 0.85f, 0.88f, 0.18f)
                }
            }
            val brush = ShaderBrush(shader)
            onDrawWithContent {
                drawContent()
                drawRect(brush = brush)
            }
        }
    } else {
        Modifier
    }

    return this
        .clip(shape)
        .hazeEffect(state = hazeState, style = glassStyle)
        .then(agslOverlay)
        .border(
            width = if (useSpecularRefraction) 1.dp else 0.7.dp,
            brush = borderBrush,
            shape = shape
        )
}
