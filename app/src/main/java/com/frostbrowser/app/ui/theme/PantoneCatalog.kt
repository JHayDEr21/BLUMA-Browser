package com.frostbrowser.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
data class CalibratedSwatch(
    val name: String,
    val argb: Long
) {
    val color: Color get() = Color(argb)
    val hexLabel: String get() = String.format("#%06X", argb and 0xFFFFFF)
}

object CalibratedColorCatalog {

    val swatches: List<CalibratedSwatch> = listOf(
        CalibratedSwatch("Terracotta", 0xFFD97757),
        CalibratedSwatch("Warm Peach", 0xFFFFBE98),
        CalibratedSwatch("Honey Amber", 0xFFE8A87C),
        CalibratedSwatch("Living Coral", 0xFFFF6F61),
        CalibratedSwatch("Crimson Rose", 0xFFBB2649),
        CalibratedSwatch("Ruby Red", 0xFFBF1932),
        CalibratedSwatch("Tangerine", 0xFFDD4124),
        CalibratedSwatch("Saffron Gold", 0xFFF6D155),
        CalibratedSwatch("Sunlit Ochre", 0xFFF5DF4D),
        CalibratedSwatch("Sage Olive", 0xFF88B04B),
        CalibratedSwatch("Emerald", 0xFF009B77),
        CalibratedSwatch("Turquoise", 0xFF45B5AA),
        CalibratedSwatch("Lagoon Cyan", 0xFF32BECC),
        CalibratedSwatch("Aqua Mist", 0xFF7BC4C4),
        CalibratedSwatch("Sky Serenity", 0xFF92A8D1),
        CalibratedSwatch("Classic Blue", 0xFF0F4C81),
        CalibratedSwatch("Cobalt", 0xFF0047AB),
        CalibratedSwatch("Periwinkle", 0xFF6667AB),
        CalibratedSwatch("Violet Dusk", 0xFF5F4B8B),
        CalibratedSwatch("Orchid Plum", 0xFFB163A3),
        CalibratedSwatch("Blush Quartz", 0xFFF7CAC9),
        CalibratedSwatch("Flamingo Pink", 0xFFE55982),
        CalibratedSwatch("Garnet", 0xFFAE0E36),
        CalibratedSwatch("Marsala Wine", 0xFF955251),
        CalibratedSwatch("Mocha Clay", 0xFFA47864),
        CalibratedSwatch("Espresso", 0xFF6B4C3B),
        CalibratedSwatch("Warm Sand", 0xFFC5AE91),
        CalibratedSwatch("Taupe Stone", 0xFFAF9483),
        CalibratedSwatch("Slate Mist", 0xFF939597),
        CalibratedSwatch("Graphite", 0xFF3E4246),
        CalibratedSwatch("Aegean Blue", 0xFF347B98),
        CalibratedSwatch("Deep Teal", 0xFF1F5F61),
        CalibratedSwatch("Mint Leaf", 0xFF4FB08B),
        CalibratedSwatch("Forest Moss", 0xFF2E5A44),
        CalibratedSwatch("Desert Rose", 0xFFCF6977),
        CalibratedSwatch("Lavender Mist", 0xFF9A8EC4)
    )

    fun nearestSwatch(color: Color): CalibratedSwatch {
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
fun CustomHsvColorPicker(
    selectedColorArgb: Long,
    snapToCurated: Boolean,
    snapTitle: String,
    hueLabel: String,
    onSnapToCuratedChange: (Boolean) -> Unit,
    onColorSelected: (Long) -> Unit
) {
    val initialHsv = remember(selectedColorArgb) { CalibratedColorCatalog.colorToHsv(selectedColorArgb) }
    var hue by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.first) }
    var sat by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.second.coerceAtLeast(0.15f)) }
    var brightness by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv.third.coerceAtLeast(0.25f)) }

    val activeColor = Color(selectedColorArgb)
    val matchedSwatch = remember(selectedColorArgb) { CalibratedColorCatalog.nearestSwatch(activeColor) }

    val applyHsv = { h: Float, s: Float, v: Float ->
        hue = h
        sat = s
        brightness = v
        val raw = CalibratedColorCatalog.hsvToColor(h, s, v)
        val outArgb = if (snapToCurated) {
            CalibratedColorCatalog.nearestSwatch(raw).argb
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
                    .pointerInput(snapToCurated, hue) {
                        detectTapGestures { offset ->
                            val s = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val v = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                            applyHsv(hue, s, v)
                        }
                    }
                    .pointerInput(snapToCurated, hue) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                            applyHsv(hue, s, v)
                        }
                    }
            ) {
                val huePure = CalibratedColorCatalog.hsvToColor(hue, 1f, 1f)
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

        // Curated High-Harmony Swatches Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalibratedColorCatalog.swatches.forEach { swatch ->
                val isSelected = (selectedColorArgb and 0xFFFFFFL) == (swatch.argb and 0xFFFFFFL)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(swatch.color)
                        .border(
                            width = if (isSelected) 2.4.dp else 0.8.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.32f),
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(swatch.argb) }
                )
            }
        }

        // Snap to curated tone toggle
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
                checked = snapToCurated,
                onCheckedChange = { checked ->
                    onSnapToCuratedChange(checked)
                    if (checked) {
                        onColorSelected(CalibratedColorCatalog.nearestSwatch(activeColor).argb)
                    }
                }
            )
        }

        // Active color summary badge (name or HEX only)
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
                    text = if (snapToCurated) matchedSwatch.name else String.format("#%06X", selectedColorArgb and 0xFFFFFF),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (snapToCurated) matchedSwatch.hexLabel else "HSV",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
