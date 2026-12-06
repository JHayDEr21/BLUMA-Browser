package com.frostbrowser.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle

/**
 * Isolated browser window hosted in the :incognito process with a separate
 * WebView data directory suffix ("incognito") and aggressive teardown on exit.
 */
class IncognitoActivity : BaseBrowserActivity(isIncognitoProcess = true) {

    override fun prepareProcessWebStorage() {
        BlumaApplication.ensureIncognitoWebViewSuffix()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prepareProcessWebStorage()
        super.onCreate(savedInstanceState)
    }

    companion object {
        const val EXTRA_INCOGNITO_URL = "extra_incognito_url"

        fun launch(context: Context, initialUrl: String? = null) {
            val intent = Intent(context, IncognitoActivity::class.java).apply {
                if (!initialUrl.isNullOrBlank()) {
                    putExtra(EXTRA_INCOGNITO_URL, initialUrl)
                    data = Uri.parse(initialUrl)
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
