package com.frostbrowser.app.browser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.ActionMode
import android.view.Menu
import android.view.MenuInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.webkit.WebView
import android.widget.PopupMenu
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.util.UUID
import kotlin.math.abs

/**
 * WebView subclass tracking scroll deltas, pull-to-refresh at scrollY == 0,
 * and custom Frosted text selection ActionMode.
 */
class ObservableWebView(context: Context) : WebView(context) {
    var onScrollDelta: ((dy: Int, scrollY: Int) -> Unit)? = null
    var pullToRefreshEnabled: Boolean = true
    var onPullProgress: ((fraction: Float) -> Unit)? = null
    var onPullRelease: ((triggered: Boolean) -> Unit)? = null
    var onSelectionActionModeChange: ((active: Boolean) -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val refreshThresholdPx = 190f * resources.displayMetrics.density / 2.5f
    private var pullStartX = 0f
    private var pullStartY = 0f
    private var isCandidate = false
    private var isPullingDown = false
    private var lastPullPx = 0f
    private var activeSilentActionMode: ActionMode? = null
    private val dummyMenu: Menu by lazy { PopupMenu(context, this).menu }

    override fun startActionMode(callback: ActionMode.Callback?): ActionMode? {
        return startKiriSilentActionMode()
    }

    override fun startActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? {
        return startKiriSilentActionMode()
    }

    private fun startKiriSilentActionMode(): ActionMode {
        val mode = object : ActionMode() {
            override fun setTitle(title: CharSequence?) {}
            override fun setTitle(resId: Int) {}
            override fun setSubtitle(subtitle: CharSequence?) {}
            override fun setSubtitle(resId: Int) {}
            override fun setCustomView(view: View?) {}
            override fun invalidate() {}
            override fun finish() {
                if (activeSilentActionMode === this) {
                    activeSilentActionMode = null
                    onSelectionActionModeChange?.invoke(false)
                }
            }
            override fun getMenu(): Menu = dummyMenu
            override fun getTitle(): CharSequence? = null
            override fun getSubtitle(): CharSequence? = null
            override fun getCustomView(): View? = null
            override fun getMenuInflater(): MenuInflater = MenuInflater(context)
        }
        activeSilentActionMode = mode
        onSelectionActionModeChange?.invoke(true)
        return mode
    }

    fun clearSelectionAndActionMode() {
        activeSilentActionMode?.finish()
        activeSilentActionMode = null
        evaluateJavascript("try{window.getSelection().removeAllRanges();}catch(e){}", null)
        onSelectionActionModeChange?.invoke(false)
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        onScrollDelta?.invoke(t - oldt, t)
        if (activeSilentActionMode != null) {
            onSelectionActionModeChange?.invoke(true)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP && activeSilentActionMode != null) {
            post { onSelectionActionModeChange?.invoke(true) }
        }
        if (!pullToRefreshEnabled) {
            return super.onTouchEvent(event)
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pullStartX = event.x
                pullStartY = event.y
                isCandidate = scrollY == 0 && !canScrollVertically(-1)
                isPullingDown = false
                lastPullPx = 0f
            }

            MotionEvent.ACTION_MOVE -> {
                if (isCandidate) {
                    val dx = abs(event.x - pullStartX)
                    val dy = event.y - pullStartY
                    if (!isPullingDown) {
                        if (dy < -touchSlop || dx * 1.5f > abs(dy) || scrollY > 0 || canScrollVertically(-1)) {
                            isCandidate = false
                        } else if (dy > touchSlop && dy > dx * 1.5f && scrollY == 0 && !canScrollVertically(-1)) {
                            isPullingDown = true
                            parent?.requestDisallowInterceptTouchEvent(true)
                        }
                    }
                    if (isPullingDown) {
                        if (dy <= 0f) {
                            isPullingDown = false
                            isCandidate = false
                            lastPullPx = 0f
                            onPullRelease?.invoke(false)
                            return super.onTouchEvent(event)
                        }
                        val damped = ((dy - touchSlop) * 0.52f).coerceAtLeast(0f)
                        lastPullPx = damped
                        onPullProgress?.invoke((damped / refreshThresholdPx).coerceIn(0f, 1.35f))
                        return true
                    }
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isPullingDown) {
                    val triggered = event.actionMasked == MotionEvent.ACTION_UP &&
                        lastPullPx >= refreshThresholdPx
                    isPullingDown = false
                    isCandidate = false
                    lastPullPx = 0f
                    onPullRelease?.invoke(triggered)
                    return true
                }
                isCandidate = false
            }
        }

        return super.onTouchEvent(event)
    }
}

/**
 * In-memory browser tab holding its WebView, adaptive top color, and lightweight preview.
 */
@Stable
class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    initialWebView: ObservableWebView?,
    initialUrl: String,
    val isPrivate: Boolean = false
) {
    var webView by mutableStateOf<ObservableWebView?>(initialWebView)
    var webViewGeneration by mutableIntStateOf(0)
        private set
    var title by mutableStateOf(
        if (isPrivate) "Private tab" else "Bluma Home"
    )
    var url by mutableStateOf(initialUrl)
    var progress by mutableFloatStateOf(0f)
    var isLoading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var blockedAdsCount by mutableIntStateOf(0)
    var desktopMode by mutableStateOf(false)
    var startedOnFrostHome by mutableStateOf(initialUrl == TabManager.FROST_HOME_URL)
    var currentScrollY by mutableIntStateOf(0)
    var chameleonTopColor by mutableStateOf<Color?>(null)
    var pageErrorMessage by mutableStateOf<String?>(null)
    var pageErrorCode by mutableStateOf<Int?>(null)
    var failedUrl by mutableStateOf<String?>(null)
    var previewBitmap by mutableStateOf<Bitmap?>(null)
        private set

    var findActiveMatch by mutableIntStateOf(0)
    var findTotalMatches by mutableIntStateOf(0)
    var lastAccessedAtMs: Long = System.currentTimeMillis()
    var isSuspended by mutableStateOf(false)
    var suspendedUrl: String? = null
    var suspendedScrollY by mutableIntStateOf(0)
    var savedStateBundle: Bundle? = null
    var pendingRestoreScrollY: Int = 0
    var isTranslating by mutableStateOf(false)
    var isPageTranslated by mutableStateOf(false)
    var showingOriginalTranslation by mutableStateOf(false)
    var translatedTargetLang by mutableStateOf("")

    fun attachNewWebView(newWebView: ObservableWebView) {
        webView = newWebView
        webViewGeneration++
    }

    fun clearDetachedWebView() {
        webView = null
    }

    fun captureLightweightPreview() {
        val currentWebView = webView ?: return
        if (url == TabManager.FROST_HOME_URL ||
            pageErrorMessage != null ||
            isSuspended ||
            isLoading ||
            currentWebView.width <= 0 ||
            currentWebView.height <= 0
        ) {
            return
        }
        runCatching {
            val targetW = (currentWebView.width * 0.25f).toInt().coerceIn(120, 360)
            val targetH = (currentWebView.height * 0.25f).toInt().coerceIn(160, 640)
            val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
            val canvas = Canvas(bitmap)
            val scaleX = targetW.toFloat() / currentWebView.width.toFloat()
            val scaleY = targetH.toFloat() / currentWebView.height.toFloat()
            canvas.scale(scaleX, scaleY)
            canvas.translate(-currentWebView.scrollX.toFloat(), -currentWebView.scrollY.toFloat())
            currentWebView.draw(canvas)
            previewBitmap?.recycle()
            previewBitmap = bitmap
        }
    }

    fun sampleTopEdgePixelColor(): Color? {
        val currentWebView = webView ?: return null
        if (url == TabManager.FROST_HOME_URL || currentWebView.width <= 0 || currentWebView.height <= 0) {
            return null
        }
        return runCatching {
            val sampleW = 16
            val rowBitmap = Bitmap.createBitmap(sampleW, 1, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(rowBitmap)
            canvas.scale(sampleW.toFloat() / currentWebView.width.toFloat(), 1f)
            canvas.translate(-currentWebView.scrollX.toFloat(), -2f)
            currentWebView.draw(canvas)

            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0
            for (x in 0 until sampleW) {
                val px = rowBitmap.getPixel(x, 0)
                val alpha = (px ushr 24) and 0xFF
                if (alpha > 24) {
                    rSum += (px ushr 16) and 0xFF
                    gSum += (px ushr 8) and 0xFF
                    bSum += px and 0xFF
                    count++
                }
            }
            rowBitmap.recycle()
            if (count == 0) {
                null
            } else {
                Color(
                    red = (rSum / count).toInt(),
                    green = (gSum / count).toInt(),
                    blue = (bSum / count).toInt()
                )
            }
        }.getOrNull()
    }

    fun recyclePreview() {
        previewBitmap?.recycle()
        previewBitmap = null
    }
}
