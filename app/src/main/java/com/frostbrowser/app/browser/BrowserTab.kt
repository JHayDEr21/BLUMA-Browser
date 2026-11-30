package com.frostbrowser.app.browser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.webkit.WebView
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.UUID

/**
 * WebView ligero que expone deltas de desplazamiento vertical para animar la barra inferior.
 */
class ObservableWebView(context: Context) : WebView(context) {
    var onScrollDelta: ((dy: Int, scrollY: Int) -> Unit)? = null

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        onScrollDelta?.invoke(t - oldt, t)
    }
}

/**
 * Representa una pestana activa en memoria junto a su WebView y miniatura ligera opcional.
 */
@Stable
class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val webView: ObservableWebView,
    initialUrl: String,
    val isPrivate: Boolean = false
) {
    var title by mutableStateOf(
        if (isPrivate) "Pestaña privada" else "Inicio Frost"
    )
    var url by mutableStateOf(initialUrl)
    var progress by mutableFloatStateOf(0f)
    var isLoading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var blockedAdsCount by mutableIntStateOf(0)
    var desktopMode by mutableStateOf(false)
    var startedOnFrostHome by mutableStateOf(initialUrl == TabManager.FROST_HOME_URL)
    var previewBitmap by mutableStateOf<Bitmap?>(null)
        private set

    // Estado de busqueda dentro de la pagina
    var findActiveMatch by mutableIntStateOf(0)
    var findTotalMatches by mutableIntStateOf(0)

    fun captureLightweightPreview() {
        if (url == TabManager.FROST_HOME_URL || webView.width <= 0 || webView.height <= 0) {
            return
        }
        runCatching {
            val targetW = (webView.width * 0.25f).toInt().coerceIn(120, 360)
            val targetH = (webView.height * 0.25f).toInt().coerceIn(160, 640)
            val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
            val canvas = Canvas(bitmap)
            val scaleX = targetW.toFloat() / webView.width.toFloat()
            val scaleY = targetH.toFloat() / webView.height.toFloat()
            canvas.scale(scaleX, scaleY)
            canvas.translate(-webView.scrollX.toFloat(), -webView.scrollY.toFloat())
            webView.draw(canvas)
            previewBitmap?.recycle()
            previewBitmap = bitmap
        }
    }

    fun recyclePreview() {
        previewBitmap?.recycle()
        previewBitmap = null
    }
}
