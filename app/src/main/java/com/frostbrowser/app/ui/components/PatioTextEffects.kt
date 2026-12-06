package com.frostbrowser.app.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient as AndroidLinearGradient
import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.RectF as AndroidRectF
import android.graphics.Shader as AndroidShader
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Shared Patio backdrop specification used to render real-time or pre-blurred
 * frosted glass strictly inside clock & text glyphs.
 */
data class PatioBackdropState(
    val wallpaperBitmap: Bitmap?,
    val isGradient: Boolean,
    val wallpaperBlurDp: Float,
    val wallpaperDim: Float,
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val rootWidthPx: Float,
    val rootHeightPx: Float
)

/**
 * Renders vector-sharp Patio text at native glyph resolution regardless of opacity,
 * or clips a blurred Patio backdrop inside glyph silhouettes with a subtle 1.dp specular stroke
 * when [innerBlurDp] > 0.
 */
@Composable
fun FrostedPatioGlyphText(
    text: String,
    fontSize: TextUnit,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    textColor: Color,
    alpha: Float,
    innerBlurDp: Float,
    backdrop: PatioBackdropState,
    modifier: Modifier = Modifier,
    baseStyle: TextStyle = LocalTextStyle.current
) {
    val clampedAlpha = alpha.coerceIn(0.05f, 1f)
    val effectiveBlur = innerBlurDp.coerceIn(0f, 20f)

    if (effectiveBlur <= 0.25f) {
        val sharpColor = textColor.copy(alpha = (textColor.alpha * clampedAlpha).coerceIn(0f, 1f))
        val sharpShadow = Shadow(
            color = Color.Black.copy(alpha = 0.26f * clampedAlpha),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
        Text(
            text = text,
            style = baseStyle.copy(
                color = sharpColor,
                shadow = sharpShadow
            ),
            fontSize = fontSize,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            modifier = modifier
        )
        return
    }

    val density = LocalDensity.current
    val strokePx = remember(density) { with(density) { 1.dp.toPx() } }
    var selfPosInRoot by remember { mutableStateOf(Offset.Zero) }
    val blurBucket = effectiveBlur.roundToInt()

    val legacyBlurredBitmap = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        remember(
            backdrop.wallpaperBitmap,
            backdrop.isGradient,
            backdrop.topColor,
            backdrop.midColor,
            backdrop.bottomColor,
            backdrop.wallpaperDim,
            backdrop.wallpaperBlurDp,
            backdrop.rootWidthPx.roundToInt(),
            backdrop.rootHeightPx.roundToInt(),
            blurBucket
        ) {
            createBlurredPatioBitmap(
                backdrop = backdrop,
                blurRadiusDp = backdrop.wallpaperBlurDp + blurBucket
            )
        }
    } else {
        null
    }

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            selfPosInRoot = coords.positionInRoot()
        }
    ) {
        // Clipped frosted backdrop strictly inside glyph silhouettes
        Box(
            modifier = Modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clipToBounds()
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
            ) {
                val rootWidthDp = with(density) { backdrop.rootWidthPx.coerceAtLeast(1f).toDp() }
                val rootHeightDp = with(density) { backdrop.rootHeightPx.coerceAtLeast(1f).toDp() }
                val shiftOffset = IntOffset(
                    x = -selfPosInRoot.x.roundToInt(),
                    y = -selfPosInRoot.y.roundToInt()
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val totalBlurDp = (backdrop.wallpaperBlurDp + effectiveBlur).dp
                    Box(
                        modifier = Modifier
                            .offset { shiftOffset }
                            .requiredSize(rootWidthDp, rootHeightDp)
                            .blur(totalBlurDp)
                    ) {
                        val bmp = backdrop.wallpaperBitmap
                        if (bmp != null && !bmp.isRecycled) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.requiredSize(rootWidthDp, rootHeightDp)
                            )
                            Box(
                                modifier = Modifier
                                    .requiredSize(rootWidthDp, rootHeightDp)
                                    .background(Color.Black.copy(alpha = backdrop.wallpaperDim))
                            )
                        } else if (backdrop.isGradient) {
                            Box(
                                modifier = Modifier
                                    .requiredSize(rootWidthDp, rootHeightDp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                backdrop.topColor,
                                                backdrop.midColor,
                                                backdrop.bottomColor
                                            )
                                        )
                                    )
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .requiredSize(rootWidthDp, rootHeightDp)
                                    .background(backdrop.midColor)
                            )
                        }
                    }
                } else if (legacyBlurredBitmap != null && !legacyBlurredBitmap.isRecycled) {
                    Image(
                        bitmap = legacyBlurredBitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier
                            .offset { shiftOffset }
                            .requiredSize(rootWidthDp, rootHeightDp)
                    )
                }

                // Subtle frosted luminance & tonal glaze over blurred backdrop
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    textColor.copy(alpha = 0.28f),
                                    Color(0xFFE8A87C).copy(alpha = 0.14f)
                                )
                            )
                        )
                )
            }

            // Glyph silhouette alpha mask via BlendMode.DstIn at native vector resolution
            Text(
                text = text,
                style = baseStyle.copy(
                    color = Color.White.copy(alpha = clampedAlpha)
                ),
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                modifier = Modifier.graphicsLayer {
                    blendMode = BlendMode.DstIn
                }
            )
        }

        // Subtle 1.dp specular border tracing the outer glyph contour
        Text(
            text = text,
            style = baseStyle.copy(
                color = Color.Unspecified,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f * clampedAlpha),
                        Color(0xFFE8A87C).copy(alpha = 0.42f * clampedAlpha),
                        textColor.copy(alpha = 0.26f * clampedAlpha)
                    )
                ),
                drawStyle = Stroke(
                    width = strokePx,
                    join = StrokeJoin.Round
                )
            ),
            fontSize = fontSize,
            fontFamily = fontFamily,
            fontWeight = fontWeight
        )
    }
}

@Composable
fun FrostedPatioClockDisplay(
    timeText: String,
    dateText: String,
    showDate: Boolean,
    isBoldStyle: Boolean,
    scale: Float,
    fontFamily: FontFamily,
    textColor: Color,
    alpha: Float,
    innerBlurDp: Float,
    backdrop: PatioBackdropState,
    dateStyle: TextStyle,
    modifier: Modifier = Modifier
) {
    val safeScale = scale.coerceIn(0.30f, 2.50f)
    val timeSizeSp = (if (isBoldStyle) 44f else 34f) * safeScale
    val dateSizeSp = (dateStyle.fontSize.takeIf { it != TextUnit.Unspecified }?.value ?: 12f) * safeScale

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FrostedPatioGlyphText(
            text = timeText,
            fontSize = timeSizeSp.sp,
            fontFamily = fontFamily,
            fontWeight = if (isBoldStyle) FontWeight.ExtraBold else FontWeight.SemiBold,
            textColor = textColor,
            alpha = alpha,
            innerBlurDp = innerBlurDp,
            backdrop = backdrop
        )
        if (showDate) {
            FrostedPatioGlyphText(
                text = dateText,
                fontSize = dateSizeSp.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                textColor = textColor.copy(alpha = 0.84f),
                alpha = alpha,
                innerBlurDp = innerBlurDp,
                backdrop = backdrop,
                baseStyle = dateStyle
            )
        }
    }
}

/**
 * Generates a downscaled pre-blurred bitmap of the Patio background (custom wallpaper or
 * tonal gradient) for Android 10/11 (API < 31) without external dependencies.
 */
private fun createBlurredPatioBitmap(
    backdrop: PatioBackdropState,
    blurRadiusDp: Float
): Bitmap? {
    val aspect = (backdrop.rootHeightPx / backdrop.rootWidthPx.coerceAtLeast(1f)).coerceIn(0.5f, 2.5f)
    val sampleW = 160
    val sampleH = (sampleW * aspect).roundToInt().coerceIn(80, 360)

    val canvasBmp = Bitmap.createBitmap(sampleW, sampleH, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(canvasBmp)
    val dstRect = AndroidRectF(0f, 0f, sampleW.toFloat(), sampleH.toFloat())

    val wp = backdrop.wallpaperBitmap
    if (wp != null && !wp.isRecycled && wp.width > 0 && wp.height > 0) {
        // Center-crop matching ContentScale.Crop
        val scale = max(sampleW.toFloat() / wp.width, sampleH.toFloat() / wp.height)
        val cropW = sampleW / scale
        val cropH = sampleH / scale
        val left = ((wp.width - cropW) / 2f).roundToInt().coerceIn(0, wp.width - 1)
        val top = ((wp.height - cropH) / 2f).roundToInt().coerceIn(0, wp.height - 1)
        val right = (left + cropW).roundToInt().coerceIn(left + 1, wp.width)
        val bottom = (top + cropH).roundToInt().coerceIn(top + 1, wp.height)
        val paint = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(wp, AndroidRect(left, top, right, bottom), dstRect, paint)
        if (backdrop.wallpaperDim > 0.01f) {
            canvas.drawColor(Color.Black.copy(alpha = backdrop.wallpaperDim).toArgb())
        }
    } else if (backdrop.isGradient) {
        val gradPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = AndroidLinearGradient(
                0f, 0f, 0f, sampleH.toFloat(),
                intArrayOf(
                    backdrop.topColor.toArgb(),
                    backdrop.midColor.toArgb(),
                    backdrop.bottomColor.toArgb()
                ),
                floatArrayOf(0f, 0.5f, 1f),
                AndroidShader.TileMode.CLAMP
            )
        }
        canvas.drawRect(dstRect, gradPaint)
    } else {
        canvas.drawColor(backdrop.midColor.toArgb())
    }

    val radiusPx = (blurRadiusDp * 1.15f).roundToInt().coerceIn(1, 24)
    return fastStackBlur(canvasBmp, radiusPx)
}

/**
 * In-place pure Kotlin StackBlur (Mario Klingemann algorithm) for compact bitmaps.
 */
private fun fastStackBlur(bitmap: Bitmap, radius: Int): Bitmap {
    if (radius < 1) return bitmap
    val w = bitmap.width
    val h = bitmap.height
    val pix = IntArray(w * h)
    bitmap.getPixels(pix, 0, w, 0, 0, w, h)

    val wm = w - 1
    val hm = h - 1
    val wh = w * h
    val div = radius + radius + 1

    val r = IntArray(wh)
    val g = IntArray(wh)
    val b = IntArray(wh)
    var rsum: Int
    var gsum: Int
    var bsum: Int
    var x: Int
    var y: Int
    var i: Int
    var p: Int
    var yp: Int
    var yi: Int
    var yw: Int
    val vmin = IntArray(max(w, h))

    var divsum = (div + 1) shr 1
    divsum *= divsum
    val dv = IntArray(256 * divsum)
    i = 0
    while (i < 256 * divsum) {
        dv[i] = i / divsum
        i++
    }

    yw = 0
    yi = 0
    val stack = Array(div) { IntArray(3) }
    var stackpointer: Int
    var stackstart: Int
    var sir: IntArray
    var rbs: Int
    val r1 = radius + 1
    var routsum: Int
    var goutsum: Int
    var boutsum: Int
    var rinsum: Int
    var ginsum: Int
    var binsum: Int

    y = 0
    while (y < h) {
        rinsum = 0; ginsum = 0; binsum = 0
        routsum = 0; goutsum = 0; boutsum = 0
        rsum = 0; gsum = 0; bsum = 0
        i = -radius
        while (i <= radius) {
            p = pix[yi + max(0, i.coerceAtMost(wm))]
            sir = stack[i + radius]
            sir[0] = (p and 0xff0000) shr 16
            sir[1] = (p and 0x00ff00) shr 8
            sir[2] = p and 0x0000ff
            rbs = r1 - abs(i)
            rsum += sir[0] * rbs
            gsum += sir[1] * rbs
            bsum += sir[2] * rbs
            if (i > 0) {
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
            } else {
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
            }
            i++
        }
        stackpointer = radius
        x = 0
        while (x < w) {
            r[yi] = dv[rsum]
            g[yi] = dv[gsum]
            b[yi] = dv[bsum]
            rsum -= routsum; gsum -= goutsum; bsum -= boutsum
            stackstart = stackpointer - radius + div
            sir = stack[stackstart % div]
            routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2]
            if (y == 0) {
                vmin[x] = (x + radius + 1).coerceAtMost(wm)
            }
            p = pix[yw + vmin[x]]
            sir[0] = (p and 0xff0000) shr 16
            sir[1] = (p and 0x00ff00) shr 8
            sir[2] = p and 0x0000ff
            rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
            rsum += rinsum; gsum += ginsum; bsum += binsum
            stackpointer = (stackpointer + 1) % div
            sir = stack[stackpointer % div]
            routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
            rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2]
            yi++
            x++
        }
        yw += w
        y++
    }

    x = 0
    while (x < w) {
        rinsum = 0; ginsum = 0; binsum = 0
        routsum = 0; goutsum = 0; boutsum = 0
        rsum = 0; gsum = 0; bsum = 0
        yp = -radius * w
        i = -radius
        while (i <= radius) {
            yi = max(0, yp) + x
            sir = stack[i + radius]
            sir[0] = r[yi]; sir[1] = g[yi]; sir[2] = b[yi]
            rbs = r1 - abs(i)
            rsum += r[yi] * rbs; gsum += g[yi] * rbs; bsum += b[yi] * rbs
            if (i > 0) {
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
            } else {
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
            }
            if (i < hm) yp += w
            i++
        }
        yi = x
        stackpointer = radius
        y = 0
        while (y < h) {
            pix[yi] = (0xff000000.toInt() and pix[yi]) or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
            rsum -= routsum; gsum -= goutsum; bsum -= boutsum
            stackstart = stackpointer - radius + div
            sir = stack[stackstart % div]
            routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2]
            if (x == 0) vmin[y] = (y + r1).coerceAtMost(hm) * w
            p = x + vmin[y]
            sir[0] = r[p]; sir[1] = g[p]; sir[2] = b[p]
            rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]
            rsum += rinsum; gsum += ginsum; bsum += binsum
            stackpointer = (stackpointer + 1) % div
            sir = stack[stackpointer]
            routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]
            rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2]
            yi += w
            y++
        }
        x++
    }

    bitmap.setPixels(pix, 0, w, 0, 0, w, h)
    return bitmap
}
