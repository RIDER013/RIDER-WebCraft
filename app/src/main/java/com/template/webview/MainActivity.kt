package com.template.webview

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import java.io.File
import androidx.core.content.FileProvider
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
    private lateinit var adsController: TemplateAdsController
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var pendingCameraUri: Uri? = null
    private var pendingFileChooserParams: WebChromeClient.FileChooserParams? = null
    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val params = pendingFileChooserParams
        pendingFileChooserParams = null
        if (params != null) launchFileChooser(params, granted)
    }
    private var pendingWebPermission: PermissionRequest? = null
    private var pendingWebResources: Array<String> = emptyArray()
    private var pendingGeoOrigin: String? = null
    private var pendingGeoCallback: GeolocationPermissions.Callback? = null
    private val filePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val selected = if (result.resultCode == RESULT_OK) WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data) else null
        val finalUris = selected ?: if (result.resultCode == RESULT_OK) pendingCameraUri?.let { arrayOf(it) } else null
        fileCallback?.onReceiveValue(finalUris)
        fileCallback = null
        pendingCameraUri = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        config = AppConfig.load(this)
        policy = UrlPolicy(config.host, config.allowedHosts, config.features.optBoolean("openExternalLinksInBrowser", true))
        window.statusBarColor = android.graphics.Color.parseColor(config.raw.optString("themeColor", "#202124"))
        val lightStatus = config.raw.optString("statusBarStyle", "light") == "dark"
        if (android.os.Build.VERSION.SDK_INT >= 23) window.decorView.systemUiVisibility = if (lightStatus) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0
        buildUi()
        configureWebView()
        val restored = savedInstanceState?.let { web.restoreState(it) }
        if (restored == null) web.loadUrl(config.url)
    }

    private fun buildUi() {
        swipe = SwipeRefreshLayout(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val content = FrameLayout(this)
        web = WebView(this)
        content.addView(web, FrameLayout.LayoutParams(-1, -1))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        content.addView(progress, FrameLayout.LayoutParams(-1, 4))
        offline = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = android.view.Gravity.CENTER; setPadding(32,32,32,32)
            addView(TextView(this@MainActivity).apply { text = config.offline.optString("title", "You are offline"); textSize = 22f })
            addView(TextView(this@MainActivity).apply { text = config.offline.optString("message", "Check your connection."); setPadding(0,16,0,16) })
            addView(Button(this@MainActivity).apply { text = config.offline.optString("buttonText", "Retry"); setOnClickListener { offline.visibility=View.GONE; web.reload() } })
            visibility = View.GONE
        }
        content.addView(offline, FrameLayout.LayoutParams(-1,-1))
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        adsController = AdsControllerFactory.create(this, config)
        if (config.raw.optJSONObject("ads")?.optBoolean("enabled") == true) adsController.attach(root)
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
            if (android.os.Build.VERSION.SDK_INT >= 26) safeBrowsingEnabled = true
            userAgentString += config.raw.optString("userAgentSuffix", "")
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.scheme.equals("webapp-share", true) && uri.host == "share") {
                    if (!config.features.optBoolean("nativeShare", true)) return true
                    val payload = try { ShareRequestParser.parse(uri.toString(), view.url, request.isForMainFrame, config.host) } catch (_: Exception) { null } ?: return true
                    try {
                        val shareIntent = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, payload.text)
                            .putExtra(Intent.EXTRA_TITLE, payload.title)
                        startActivity(Intent.createChooser(shareIntent, payload.title.ifBlank { "Share" }))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(this@MainActivity, "No app can share this content", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "Sharing could not be opened", Toast.LENGTH_SHORT).show()
                    }
                    return true
                }
                return when (policy.decide(uri.toString())) {
                    UrlDecision.INTERNAL -> false
                    UrlDecision.EXTERNAL -> { try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: ActivityNotFoundException) { Toast.makeText(this@MainActivity,"No app can open this link",Toast.LENGTH_SHORT).show() } catch (_: Exception) { Toast.makeText(this@MainActivity,"No app can open this link",Toast.LENGTH_SHORT).show() }; true }
                    UrlDecision.BLOCKED -> true
                }
            }
            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) { offline.visibility=View.GONE; swipe.isRefreshing=false }
            override fun onPageFinished(view: WebView, url: String?) {
                swipe.isRefreshing = false
                progress.visibility = View.GONE
                adsController.onPageLoaded()
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) {
                    swipe.isRefreshing = false
                    progress.visibility = View.GONE
                    if (config.features.optBoolean("offlineScreen", true)) offline.visibility = View.VISIBLE
                }
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                val origin = request.origin
                if (!origin.scheme.equals("https", true) || !policy.isMainHost(origin.host)) { request.deny(); return }
                val allowedResources = request.resources.filter { resource ->
                    when (resource) {
                        PermissionRequest.RESOURCE_VIDEO_CAPTURE -> config.permissions.optBoolean("camera")
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE -> config.permissions.optBoolean("microphone")
                        else -> false
                    }
                }.toTypedArray()
                if (allowedResources.isEmpty()) { request.deny(); return }
                val runtimePermissions = mutableListOf<String>()
                if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in allowedResources) runtimePermissions.add(android.Manifest.permission.CAMERA)
                if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in allowedResources) runtimePermissions.add(android.Manifest.permission.RECORD_AUDIO)
                val missing = runtimePermissions.filter { checkSelfPermission(it) != android.content.pm.PackageManager.PERMISSION_GRANTED }
                if (missing.isEmpty()) request.grant(allowedResources)
                else { pendingWebPermission = request; pendingWebResources = allowedResources; requestPermissions(missing.toTypedArray(), 4101) }
            }
            override fun onPermissionRequestCanceled(request: PermissionRequest) {
                if (pendingWebPermission == request) { pendingWebPermission = null; pendingWebResources = emptyArray() }
            }
            override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                val originUri = Uri.parse(origin)
                if (!config.permissions.optBoolean("location") || !originUri.scheme.equals("https", true) || !policy.isMainHost(originUri.host)) { callback.invoke(origin, false, false); return }
                if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) callback.invoke(origin, true, false)
                else { pendingGeoOrigin = origin; pendingGeoCallback = callback; requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), 4102) }
            }
            override fun onProgressChanged(view: WebView, value: Int) { progress.progress=value; progress.visibility=if(config.features.optBoolean("showProgressBar", true) && value<100) View.VISIBLE else View.GONE }
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                if (!config.features.optBoolean("fileUpload", true)) return false
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                val cameraEnabled = config.permissions.optBoolean("camera", false) && params.isCaptureEnabled
                if (cameraEnabled && checkSelfPermission(android.Manifest.permission.CAMERA) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    pendingFileChooserParams = params
                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                } else {
                    launchFileChooser(params, cameraEnabled)
                }
                return true
            }
        }
        if (config.features.optBoolean("fileDownload", true)) web.setDownloadListener { url, userAgent, contentDisposition, mime, _ ->
            if (url.startsWith("blob:", true) || url.startsWith("data:", true)) {
                Toast.makeText(this, "This download type is not supported by Android Download Manager", Toast.LENGTH_LONG).show()
                return@setDownloadListener
            }
            try {
                val downloadUri = Uri.parse(url)
                if (!downloadUri.scheme.equals("https", true) && !downloadUri.scheme.equals("http", true)) {
                    Toast.makeText(this, "Blocked unsupported download URL", Toast.LENGTH_SHORT).show()
                    return@setDownloadListener
                }
                val request=DownloadManager.Request(downloadUri).setMimeType(mime).addRequestHeader("User-Agent",userAgent)
                CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie",it) }
                request.setTitle(URLUtil.guessFileName(url,contentDisposition,mime)).setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show()
            } catch (_: Exception) { Toast.makeText(this,"Download could not start",Toast.LENGTH_SHORT).show() }
        }
    }

    private fun launchFileChooser(params: WebChromeClient.FileChooserParams, includeCamera: Boolean) {
        try {
            val chooserIntent = params.createIntent()
            if (includeCamera) {
                val captureDirectory = File(cacheDir, "web_uploads").apply { mkdirs() }
                val captureFile = File.createTempFile("web_capture_", ".jpg", captureDirectory)
                val captureUri = FileProvider.getUriForFile(this, "$packageName.fileprovider", captureFile)
                pendingCameraUri = captureUri
                val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    .putExtra(MediaStore.EXTRA_OUTPUT, captureUri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                val chooser = Intent.createChooser(chooserIntent, "Choose file")
                chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))
                filePicker.launch(chooser)
            } else {
                filePicker.launch(chooserIntent)
            }
        } catch (_: Exception) {
            pendingCameraUri = null
            fileCallback?.onReceiveValue(null)
            fileCallback = null
            Toast.makeText(this, "File picker could not be opened", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 4101) {
            val request = pendingWebPermission
            if (request != null && grantResults.isNotEmpty() && grantResults.all { it == android.content.pm.PackageManager.PERMISSION_GRANTED }) request.grant(pendingWebResources) else request?.deny()
            pendingWebPermission = null
            pendingWebResources = emptyArray()
        } else if (requestCode == 4102) {
            val origin = pendingGeoOrigin
            pendingGeoCallback?.invoke(origin, grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED, false)
            pendingGeoOrigin = null
            pendingGeoCallback = null
        }
    }

    @Deprecated("Deprecated by Android; retained for API 24 compatibility")
    override fun onBackPressed() {
        if (config.features.optBoolean("backButtonHistory", true) && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
    override fun onSaveInstanceState(outState: Bundle) { web.saveState(outState); super.onSaveInstanceState(outState) }
    override fun onDestroy() {
        fileCallback?.onReceiveValue(null)
        fileCallback = null
        pendingFileChooserParams = null
        pendingWebPermission?.deny()
        pendingWebPermission = null
        pendingWebResources = emptyArray()
        pendingGeoOrigin?.let { pendingGeoCallback?.invoke(it, false, false) }
        pendingGeoOrigin = null
        pendingGeoCallback = null
        adsController.destroy()
        web.stopLoading()
        web.webChromeClient = null
        web.webViewClient = null
        web.destroy()
        super.onDestroy()
    }
}
