package com.rider.generated

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

private const val START_URL = __WEBSITE_URL__
private const val ENABLE_PULL_TO_REFRESH = __PULL_TO_REFRESH__
private const val ENABLE_OFFLINE_SCREEN = __OFFLINE_SCREEN__
private const val OPEN_EXTERNAL_LINKS = __EXTERNAL_LINKS__
private const val ENABLE_NATIVE_SHARE = __NATIVE_SHARE__
private const val ENABLE_FILE_UPLOAD = __ENABLE_FILE_UPLOAD__
private const val ENABLE_FILE_DOWNLOAD = __ENABLE_FILE_DOWNLOAD__
private const val ENABLE_CUSTOM_SPLASH = __ENABLE_CUSTOM_SPLASH__
private const val HANDLE_BACK_BUTTON = __HANDLE_BACK_BUTTON__
private const val STATUS_BAR_APPEARANCE = __STATUS_BAR_APPEARANCE__
private const val BRAND_COLOR = __THEME_COLOR__

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private var splashOverlay: ImageView? = null
    private var uploadCallback: ValueCallback<Array<Uri>>? = null
    private val filePickerRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = if (STATUS_BAR_APPEARANCE == "Transparent") Color.TRANSPARENT else runCatching { Color.parseColor(BRAND_COLOR) }.getOrDefault(Color.BLACK)
        window.decorView.systemUiVisibility = if (STATUS_BAR_APPEARANCE == "Light") View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0
        swipeRefresh = SwipeRefreshLayout(this)
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = START_URL.startsWith("file:///android_asset/")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    swipeRefresh.isRefreshing = false
                    splashOverlay?.visibility = View.GONE
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val scheme = uri.scheme ?: return false
                    if (scheme == "rider-share") {
                        val currentUrl = view.url.orEmpty()
                        val isTrustedShareOrigin = if (START_URL.startsWith("file:///android_asset/")) {
                            currentUrl.startsWith("file:///android_asset/")
                        } else {
                            Uri.parse(currentUrl).let { it.scheme == "https" && it.host == Uri.parse(START_URL).host }
                        }
                        if (ENABLE_NATIVE_SHARE && request.isForMainFrame && uri.host == "share" && isTrustedShareOrigin) {
                            val text = uri.getQueryParameter("text").orEmpty().take(4000)
                            if (text.isNotBlank()) {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                startActivity(Intent.createChooser(send, "Share"))
                            }
                        }
                        return true
                    }
                    if (scheme != "http" && scheme != "https") {
                        return runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)); true }.getOrDefault(true)
                    }
                    val originalHost = Uri.parse(START_URL).host
                    if (OPEN_EXTERNAL_LINKS && uri.host != null && uri.host != originalHost) {
                        return runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)); true }.getOrDefault(false)
                    }
                    return false
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) splashOverlay?.visibility = View.GONE
                    if (request?.isForMainFrame == true && ENABLE_OFFLINE_SCREEN) {
                        view?.loadDataWithBaseURL(
                            null,
                            "<html><meta name='viewport' content='width=device-width, initial-scale=1'><body style='font-family:sans-serif;padding:32px;text-align:center'><h2>You're offline</h2><p>Check your internet connection and try again.</p></body></html>",
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    if (!ENABLE_FILE_UPLOAD) return false
                    uploadCallback?.onReceiveValue(null)
                    uploadCallback = filePathCallback
                    return try {
                        startActivityForResult(fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).setType("*/*"), filePickerRequest)
                        true
                    } catch (_: Exception) {
                        uploadCallback?.onReceiveValue(null)
                        uploadCallback = null
                        false
                    }
                }
            }
            setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                if (!ENABLE_FILE_DOWNLOAD) return@setDownloadListener
                runCatching {
                    val request = DownloadManager.Request(Uri.parse(url))
                        .setMimeType(mimeType)
                        .addRequestHeader("User-Agent", userAgent)
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimeType))
                    (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                    Toast.makeText(this@MainActivity, "Download started", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(this@MainActivity, "Unable to download this file", Toast.LENGTH_SHORT).show()
                }
            }
        }
        swipeRefresh.setOnRefreshListener { webView.reload() }
        swipeRefresh.isEnabled = ENABLE_PULL_TO_REFRESH
        swipeRefresh.addView(webView, FrameLayout.LayoutParams(-1, -1))
        val root = FrameLayout(this).apply {
            addView(swipeRefresh, FrameLayout.LayoutParams(-1, -1))
            if (ENABLE_CUSTOM_SPLASH) {
                splashOverlay = ImageView(this@MainActivity).apply {
                    setImageResource(R.drawable.webcraft_splash)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    contentDescription = "Loading"
                }
                addView(splashOverlay, FrameLayout.LayoutParams(-1, -1))
            }
        }
        setContentView(root)
        webView.loadUrl(START_URL)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == filePickerRequest) {
            val result = if (resultCode == RESULT_OK) {
                data?.data?.let { arrayOf(it) }
            } else null
            uploadCallback?.onReceiveValue(result)
            uploadCallback = null
        }
    }

    @Deprecated("Deprecated in Android API; kept for compatibility with older devices")
    override fun onBackPressed() {
        if (HANDLE_BACK_BUTTON && ::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

}
