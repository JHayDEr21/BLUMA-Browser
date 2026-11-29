package com.frostbrowser.app

import android.Manifest
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.frostbrowser.app.browser.PendingDownload
import com.frostbrowser.app.browser.TabManager
import com.frostbrowser.app.ui.BrowserScreen
import com.frostbrowser.app.ui.theme.FrostBrowserTheme

class MainActivity : ComponentActivity() {

    private lateinit var tabManager: TabManager
    private var deferredDownload: PendingDownload? = null

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = deferredDownload
        deferredDownload = null
        if (granted && pending != null) {
            enqueueDownload(pending)
        } else if (!granted) {
            Toast.makeText(this, "Permiso de almacenamiento denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        tabManager = TabManager(
            context = this,
            onDownloadRequested = ::handleDownload
        )

        val initialUrl = intent?.dataString ?: TabManager.DEFAULT_HOME_URL
        tabManager.openNewTab(initialUrl, select = true)

        setContent {
            FrostBrowserTheme {
                BrowserScreen(
                    tabManager = tabManager,
                    onExitApp = { moveTaskToBack(true) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val url = intent.dataString
        if (!url.isNullOrBlank()) {
            tabManager.openNewTab(url, select = true)
        }
    }

    override fun onDestroy() {
        if (::tabManager.isInitialized) {
            tabManager.destroyAll()
        }
        super.onDestroy()
    }

    private fun handleDownload(download: PendingDownload) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val permission = Manifest.permission.WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                deferredDownload = download
                storagePermissionLauncher.launch(permission)
                return
            }
        }
        enqueueDownload(download)
    }

    private fun enqueueDownload(download: PendingDownload) {
        runCatching {
            val fileName = URLUtil.guessFileName(
                download.url,
                download.contentDisposition.ifBlank { null },
                download.mimeType.ifBlank { null }
            )
            val request = DownloadManager.Request(Uri.parse(download.url)).apply {
                setTitle(fileName)
                setDescription("Descargando con Frost Browser")
                if (download.mimeType.isNotBlank()) {
                    setMimeType(download.mimeType)
                }
                if (download.userAgent.isNotBlank()) {
                    addRequestHeader("User-Agent", download.userAgent)
                }
                val cookies = CookieManager.getInstance().getCookie(download.url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookies)
                }
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Descargando $fileName", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(this, "No se pudo iniciar la descarga", Toast.LENGTH_SHORT).show()
        }
    }
}
