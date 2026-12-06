package com.frostbrowser.app.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect

/**
 * AGSL specular Fresnel refraction shader for Android 13+ (API 33+)
 * giving Bluma's frosted glass surfaces warm optical edge highlights.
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
    return rim * half(0.24 * fresnel + 0.05 * diagonal);
}
"""

fun Modifier.blumaLiquidGlass(
    shape: Shape,
    hazeState: HazeState,
    glassStyle: HazeStyle,
    isDarkSurface: Boolean,
    isPrivate: Boolean = false,
    shadowElevation: Dp = 0.dp
): Modifier {
    val borderBrush = when {
        isPrivate -> SolidColor(Color(0xFFA855F7).copy(alpha = 0.72f))
        isDarkSurface -> Brush.verticalGradient(
            listOf(
                Color(0xFFE8A87C).copy(alpha = 0.22f),
                Color(0xFFE8A87C).copy(alpha = 0.06f),
                Color.Transparent
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.85f),
                Color(0xFF1C1B19).copy(alpha = 0.08f),
                Color(0xFF1C1B19).copy(alpha = 0.04f)
            )
        )
    }

    val agslOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Modifier.drawWithCache {
            val shader = RuntimeShader(LIQUID_REFRACTION_AGSL).apply {
                setFloatUniform("uSize", size.width, size.height)
                if (isDarkSurface) {
                    setFloatUniform("uTintTop", 0.91f, 0.66f, 0.49f, 0.28f)
                    setFloatUniform("uTintBottom", 0.91f, 0.66f, 0.49f, 0.06f)
                } else {
                    setFloatUniform("uTintTop", 1f, 1f, 1f, 0.62f)
                    setFloatUniform("uTintBottom", 0.85f, 0.83f, 0.79f, 0.14f)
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

    val shadowMod = if (shadowElevation > 0.dp) {
        Modifier.shadow(
            elevation = shadowElevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.50f),
            spotColor = Color.Black.copy(alpha = 0.50f)
        )
    } else {
        Modifier
    }

    return this
        .then(shadowMod)
        .clip(shape)
        .hazeEffect(state = hazeState, style = glassStyle)
        .then(agslOverlay)
        .border(
            width = 1.dp,
            brush = borderBrush,
            shape = shape
        )
}
