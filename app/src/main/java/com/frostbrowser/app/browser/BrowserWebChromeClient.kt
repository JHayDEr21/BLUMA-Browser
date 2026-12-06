package com.frostbrowser.app.browser

import android.net.Uri
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView

/**
 * Full WebChromeClient for Bluma supporting progress, titles, fullscreen video,
 * native file chooser callbacks, runtime media permissions, and geolocation prompts.
 */
class BrowserWebChromeClient(
    private val tab: BrowserTab,
    private val isInternalHome: (String) -> Boolean,
    private val onSyncNavFlags: (BrowserTab) -> Unit,
    private val onShowCustomViewCallback: (View, CustomViewCallback) -> Unit,
    private val onHideCustomViewCallback: () -> Unit,
    private val onShowFileChooserCallback: (ValueCallback<Array<Uri>>, FileChooserParams?) -> Boolean,
    private val onWebPermissionRequest: (WebPermissionPrompt) -> Unit,
    private val onWebPermissionCanceled: (PermissionRequest) -> Unit,
    private val onGeolocationPermissionRequest: (GeolocationPrompt) -> Unit,
    private val onGeolocationPermissionCanceled: () -> Unit
) : WebChromeClient() {

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        tab.progress = newProgress / 100f
        tab.isLoading = newProgress < 100
        onSyncNavFlags(tab)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        if (!title.isNullOrBlank() && title != "about:blank" && !isInternalHome(tab.url)) {
            tab.title = title
        }
    }

    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (view == null || callback == null) {
            callback?.onCustomViewHidden()
            return
        }
        onShowCustomViewCallback(view, callback)
    }

    override fun onHideCustomView() {
        onHideCustomViewCallback()
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        if (filePathCallback == null) return false
        val handled = onShowFileChooserCallback(filePathCallback, fileChooserParams)
        if (!handled) {
            runCatching { filePathCallback.onReceiveValue(null) }
        }
        return handled
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        if (request == null) return
        val origin = request.origin?.host ?: request.origin?.toString() ?: tab.url
        onWebPermissionRequest(WebPermissionPrompt(origin = origin, request = request))
    }

    override fun onPermissionRequestCanceled(request: PermissionRequest?) {
        if (request != null) {
            onWebPermissionCanceled(request)
        }
    }

    override fun onGeolocationPermissionsShowPrompt(
        origin: String?,
        callback: GeolocationPermissions.Callback?
    ) {
        if (callback == null) return
        if (tab.isPrivate) {
            callback.invoke(origin, false, false)
            return
        }
        val cleanOrigin = origin?.let { runCatching { Uri.parse(it).host ?: it }.getOrDefault(it) } ?: tab.url
        onGeolocationPermissionRequest(GeolocationPrompt(origin = cleanOrigin, callback = callback))
    }

    override fun onGeolocationPermissionsHidePrompt() {
        onGeolocationPermissionCanceled()
    }
}
