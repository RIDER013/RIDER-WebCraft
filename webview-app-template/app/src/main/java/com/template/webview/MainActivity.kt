package com.template.webview

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : AppCompatActivity() {
    private lateinit var config: AppConfig
    private lateinit var policy: UrlPolicy
    private lateinit var web: WebView
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var offline: LinearLayout
    private lateinit var progress: ProgressBar
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val filePicker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        fileCallback?.onReceiveValue(uris.toTypedArray()); fileCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        config = AppConfig.load(this)
        policy = UrlPolicy(config.host, config.allowedHosts, config.features.optBoolean("openExternalLinksInBrowser", true))
        window.statusBarColor = android.graphics.Color.parseColor(config.raw.optString("themeColor", "#202124"))
        buildUi()
        configureWebView()
        val restored = savedInstanceState?.let { web.restoreState(it) }
        if (restored == null) web.loadUrl(config.url)
    }

    private fun buildUi() {
        swipe = SwipeRefreshLayout(this)
        val root = FrameLayout(this)
        web = WebView(this)
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        root.addView(progress, FrameLayout.LayoutParams(-1, 4))
        offline = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = android.view.Gravity.CENTER; setPadding(32,32,32,32)
            addView(TextView(this@MainActivity).apply { text = config.offline.optString("title", "You are offline"); textSize = 22f })
            addView(TextView(this@MainActivity).apply { text = config.offline.optString("message", "Check your connection."); setPadding(0,16,0,16) })
            addView(Button(this@MainActivity).apply { text = config.offline.optString("buttonText", "Retry"); setOnClickListener { offline.visibility=View.GONE; web.reload() } })
            visibility = View.GONE
        }
        root.addView(offline, FrameLayout.LayoutParams(-1,-1))
        swipe.addView(root)
        swipe.isEnabled = config.features.optBoolean("pullToRefresh", true)
        swipe.setOnChildScrollUpCallback { _, _ -> web.scrollY > 0 }
        swipe.setOnRefreshListener { web.reload() }
        setContentView(swipe)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        web.settings.apply {
            javaScriptEnabled = config.features.optBoolean("javascript", true)
            domStorageEnabled = true
            allowFileAccess = false; allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            safeBrowsingEnabled = true
            userAgentString += config.raw.optString("userAgentSuffix", "")
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.scheme.equals("webapp-share", true) && uri.host == "share") {
                    if (!request.isForMainFrame || !policy.isMainHost(Uri.parse(view.url ?: "").host)) return true
                    val text = uri.getQueryParameter("text").orEmpty()
                    val title = uri.getQueryParameter("title").orEmpty()
                    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,text).putExtra(Intent.EXTRA_TITLE,title), title.ifBlank { "Share" }))
                    return true
                }
                return when (policy.decide(uri.toString())) {
                    UrlDecision.INTERNAL -> false
                    UrlDecision.EXTERNAL -> { try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) { Toast.makeText(this@MainActivity,"No app can open this link",Toast.LENGTH_SHORT).show() }; true }
                    UrlDecision.BLOCKED -> true
                }
            }
            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) { offline.visibility=View.GONE; swipe.isRefreshing=false }
            override fun onPageFinished(view: WebView, url: String?) { swipe.isRefreshing=false; progress.visibility=View.GONE }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame && config.features.optBoolean("offlineScreen", true)) offline.visibility=View.VISIBLE
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, value: Int) { progress.progress=value; progress.visibility=if(value<100) View.VISIBLE else View.GONE }
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                if (!config.features.optBoolean("fileUpload", true)) return false
                fileCallback?.onReceiveValue(null); fileCallback=callback
                filePicker.launch("*/*")
                return true
            }
        }
        if (config.features.optBoolean("fileDownload", true)) web.setDownloadListener { url, userAgent, contentDisposition, mime, _ ->
            try {
                val request=DownloadManager.Request(Uri.parse(url)).setMimeType(mime).addRequestHeader("User-Agent",userAgent)
                CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie",it) }
                request.setTitle(URLUtil.guessFileName(url,contentDisposition,mime)).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show()
            } catch (_: Exception) { Toast.makeText(this,"Download could not start",Toast.LENGTH_SHORT).show() }
        }
    }

    @Deprecated("Deprecated by Android; retained for API 24 compatibility")
    override fun onBackPressed() {
        if (config.features.optBoolean("backButtonHistory", true) && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
    override fun onSaveInstanceState(outState: Bundle) { web.saveState(outState); super.onSaveInstanceState(outState) }
    override fun onDestroy() { fileCallback?.onReceiveValue(null); fileCallback=null; web.destroy(); super.onDestroy() }
}
