package com.frostbrowser.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Immutable
data class PantoneSwatch(
    val code: String,
    val name: String,
    val argb: Long
) {
    val color: Color get() = Color(argb)
}

object PantoneCatalog {

    val swatches: List<PantoneSwatch> = listOf(
        PantoneSwatch("PANTONE 16-1448 TCX", "Terracotta", 0xFFD97757),
        PantoneSwatch("PANTONE 13-1023 TCX", "Peach Fuzz", 0xFFFFBE98),
        PantoneSwatch("PANTONE 15-1231 TCX", "Honey Amber", 0xFFE8A87C),
        PantoneSwatch("PANTONE 16-1546 TCX", "Living Coral", 0xFFFF6F61),
        PantoneSwatch("PANTONE 18-1750 TCX", "Viva Magenta", 0xFFBB2649),
        PantoneSwatch("PANTONE 19-1664 TCX", "True Red", 0xFFBF1932),
        PantoneSwatch("PANTONE 17-1463 TCX", "Tangerine Tango", 0xFFDD4124),
        PantoneSwatch("PANTONE 14-0756 TCX", "Primrose Yellow", 0xFFF6D155),
        PantoneSwatch("PANTONE 13-0647 TCX", "Illuminating", 0xFFF5DF4D),
        PantoneSwatch("PANTONE 15-0343 TCX", "Greenery", 0xFF88B04B),
        PantoneSwatch("PANTONE 17-5641 TCX", "Emerald", 0xFF009B77),
        PantoneSwatch("PANTONE 15-5519 TCX", "Turquoise", 0xFF45B5AA),
        PantoneSwatch("PANTONE 16-4529 TCX", "Blue Curacao", 0xFF32BECC),
        PantoneSwatch("PANTONE 14-4811 TCX", "Aqua Sky", 0xFF7BC4C4),
        PantoneSwatch("PANTONE 15-3919 TCX", "Serenity", 0xFF92A8D1),
        PantoneSwatch("PANTONE 19-4052 TCX", "Classic Blue", 0xFF0F4C81),
        PantoneSwatch("PANTONE 19-3952 TCX", "Cobalt", 0xFF0047AB),
        PantoneSwatch("PANTONE 17-3938 TCX", "Very Peri", 0xFF6667AB),
        PantoneSwatch("PANTONE 18-3838 TCX", "Ultra Violet", 0xFF5F4B8B),
        PantoneSwatch("PANTONE 18-3224 TCX", "Radiant Orchid", 0xFFB163A3),
        PantoneSwatch("PANTONE 13-1520 TCX", "Rose Quartz", 0xFFF7CAC9),
        PantoneSwatch("PANTONE 17-1937 TCX", "Hot Pink", 0xFFE55982),
        PantoneSwatch("PANTONE 19-1860 TCX", "Crimson", 0xFFAE0E36),
        PantoneSwatch("PANTONE 18-1438 TCX", "Marsala", 0xFF955251),
        PantoneSwatch("PANTONE 17-1230 TCX", "Mocha Mousse", 0xFFA47864),
        PantoneSwatch("PANTONE 18-1027 TCX", "Roasted Coffee", 0xFF6B4C3B),
        PantoneSwatch("PANTONE 14-1118 TCX", "Warm Sand", 0xFFC5AE91),
        PantoneSwatch("PANTONE 16-1105 TCX", "Warm Taupe", 0xFFAF9483),
        PantoneSwatch("PANTONE 17-5104 TCX", "Ultimate Gray", 0xFF939597),
        PantoneSwatch("PANTONE 19-4104 TCX", "Anthracite", 0xFF3E4246),
        PantoneSwatch("PANTONE 18-4528 TCX", "Aegean Blue", 0xFF347B98),
        PantoneSwatch("PANTONE 19-4914 TCX", "Deep Teal", 0xFF1F5F61),
        PantoneSwatch("PANTONE 16-5932 TCX", "Mint Leaf", 0xFF4FB08B),
        PantoneSwatch("PANTONE 19-5420 TCX", "Forest Moss", 0xFF2E5A44),
        PantoneSwatch("PANTONE 15-1626 TCX", "Desert Rose", 0xFFCF6977),
        PantoneSwatch("PANTONE 16-3823 TCX", "Lavender Mist", 0xFF9A8EC4)
    )

    fun nearestPantone(color: Color): PantoneSwatch {
        val r = (color.red * 255f).roundToInt()
        val g = (color.green * 255f).roundToInt()
        val b = (color.blue * 255f).roundToInt()
        return swatches.minBy { sw ->
            val sr = ((sw.argb shr 16) and 0xFF).toInt()
            val sg = ((sw.argb shr 8) and 0xFF).toInt()
            val sb = (sw.argb and 0xFF).toInt()
            val dr = r - sr
            val dg = g - sg
            val db = b - sb
            // Perceptually weighted RGB distance
            2 * dr * dr + 4 * dg * dg + 3 * db * db
        }
    }

    fun hsvToColor(hue: Float, sat: Float, value: Float): Color {
        val hsv = floatArrayOf(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
        return Color(AndroidColor.HSVToColor(hsv))
    }

    fun colorToHsv(argb: Long): Triple<Float, Float, Float> {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(argb.toInt(), hsv)
        return Triple(hsv[0], hsv[1], hsv[2])
    }
}

@Composable
fun PantoneHsvColorPicker(
    selectedColorArgb: Long,
    snapToPantone: Boolean,
    snapTitle: String,
    hueLabel: String,
    onSnapToPantoneChange: (Boolean) -> Unit,
    onColorSelected: (Long) -> Unit
) {
    val initialHsv = remember(selectedColorArgb) { PantoneCatalog.colorToHsv(selectedColorArgb) }
    var hue by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.first) }
    var sat by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.second.coerceAtLeast(0.15f)) }
    var brightness by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.third.coerceAtLeast(0.25f)) }

    val activeColor = Color(selectedColorArgb)
    val pantoneMatch = remember(selectedColorArgb) { PantoneCatalog.nearestPantone(activeColor) }

    val applyHsv = { h: Float, s: Float, v: Float ->
        hue = h
        sat = s
        brightness = v
        val raw = PantoneCatalog.hsvToColor(h, s, v)
        val outArgb = if (snapToPantone) {
            PantoneCatalog.nearestPantone(raw).argb
        } else {
            raw.toArgb().toLong() and 0xFFFFFFFFL
        }
        onColorSelected(outArgb)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 2D HSV Saturation x Value Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(snapToPantone, hue) {
                        detectTapGestures { offset ->
                            val s = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                            applyHsv(hue, s, v)
                        }
                    }
                    .pointerInput(snapToPantone, hue) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                            applyHsv(hue, s, v)
                        }
                    }
            ) {
                val huePure = PantoneCatalog.hsvToColor(hue, 1f, 1f)
                drawRect(Brush.horizontalGradient(listOf(Color.White, huePure)))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                val cx = sat.coerceIn(0f, 1f) * size.width
                val cy = (1f - brightness.coerceIn(0f, 1f)) * size.height
                drawCircle(
                    color = Color.White,
                    radius = 9.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }
        }

        // Hue Slider
        Text(
            text = "$hueLabel · ${hue.roundToInt()}°",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = hue,
            onValueChange = { applyHsv(it, sat, brightness) },
            valueRange = 0f..360f
        )

        // Snap to Pantone Toggle + Matched Swatch Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = snapTitle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = snapToPantone,
                onCheckedChange = { checked ->
                    onSnapToPantoneChange(checked)
                    if (checked) {
                        onColorSelected(PantoneCatalog.nearestPantone(activeColor).argb)
                    }
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(activeColor)
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (snapToPantone) pantoneMatch.name else String.format("#%06X", selectedColorArgb and 0xFFFFFF),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (snapToPantone) pantoneMatch.code else "Custom HSV",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
