package com.frostbrowser.app.browser

import android.webkit.WebView
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.UUID

/**
 * Representa una pestana activa en memoria junto a su instancia de Android System WebView.
 */
@Stable
class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val webView: WebView,
    initialUrl: String
) {
    var title by mutableStateOf("Nueva pestana")
    var url by mutableStateOf(initialUrl)
    var progress by mutableFloatStateOf(0f)
    var isLoading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var blockedAdsCount by mutableIntStateOf(0)
    var desktopMode by mutableStateOf(false)
}
