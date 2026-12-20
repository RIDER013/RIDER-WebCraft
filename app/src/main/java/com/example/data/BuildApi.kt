package com.example.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class BuildSubmission(val requestId: String, val status: String)
data class BuildStatus(val status: String, val downloadUrl: String, val runUrl: String, val message: String)

object BuildApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun health(baseUrl: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(normalize(baseUrl) + "/health").get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("Build service check failed (" + response.code + ")")
            val data = JSONObject(body)
            val configured = data.optBoolean("buildConfigured", false)
            configured to if (configured) "Build service is online and configured." else "Service is online, but server setup is incomplete."
        }
    }

    suspend fun submit(baseUrl: String, project: ProjectEntity): BuildSubmission = withContext(Dispatchers.IO) {
        val htmlBase64 = if (project.isBuiltInWebsite) {
            android.util.Base64.encodeToString(project.websiteHtml.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
        } else ""
        val payload = JSONObject().apply {
            put("appName", project.appName)
            put("packageId", project.packageId)
            put("websiteUrl", if (project.isBuiltInWebsite) "" else project.websiteUrl)
            put("websiteHtmlB64", htmlBase64)
            val iconBase64 = if (project.iconUri.isBlank()) "" else {
                val iconFile = File(project.iconUri)
                require(iconFile.isFile) { "The selected app icon is no longer available. Choose it again." }
                val iconBytes = iconFile.readBytes()
                require(iconBytes.size <= 15 * 1024) { "The app icon is too large. Choose an image under 15 KB." }
                android.util.Base64.encodeToString(iconBytes, android.util.Base64.NO_WRAP)
            }
            put("iconPngB64", iconBase64)
            val splashBase64 = if (project.splashScreenUri.isBlank() || project.splashScreenUri == "Branded Dark") "" else {
                val splashFile = File(project.splashScreenUri)
                require(splashFile.isFile) { "The selected splash image is no longer available. Choose it again." }
                val splashBytes = splashFile.readBytes()
                require(splashBytes.size <= 10 * 1024) { "The splash image is too large. Choose an image under 10 KB." }
                android.util.Base64.encodeToString(splashBytes, android.util.Base64.NO_WRAP)
            }
            put("splashImageB64", splashBase64)
            require(htmlBase64.length <= 25000) { "Built-in website content is too large. Shorten the page content." }
            require(htmlBase64.length + iconBase64.length + splashBase64.length <= 54000) { "Website and images are too large together. Reduce the website content or image sizes." }
            put("themeColor", when (project.themeColor) {
                "Emerald" -> "#16A36A"
                "Amber" -> "#D99A19"
                "Violet" -> "#805AD5"
                "Electric Blue" -> "#2875E8"
                else -> "#55B8F2"
            })
            put("pullToRefresh", project.pullToRefresh)
            put("offlineScreen", project.offlineScreen)
            put("externalLinks", project.externalLinkHandling)
            put("nativeShare", project.nativeShare)
            put("fileUpload", project.fileUpload)
            put("fileDownload", project.fileDownload)
            put("backButtonHandling", project.backButtonHandling)
            put("statusBarAppearance", project.statusBarAppearance)
        }
        val request = Request.Builder()
            .url(normalize(baseUrl) + "/build")
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = runCatching { JSONObject(body).optString("error") }.getOrDefault("Build request failed")
                throw IllegalStateException(message.ifBlank { "Build request failed (" + response.code + ")" })
            }
            val data = JSONObject(body)
            BuildSubmission(data.getString("requestId"), data.optString("status", "queued"))
        }
    }

    suspend fun status(baseUrl: String, requestId: String): BuildStatus = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(requestId, "UTF-8")
        val request = Request.Builder().url(normalize(baseUrl) + "/status?id=" + encoded).get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("Unable to check build status (" + response.code + ")")
            val data = JSONObject(body)
            BuildStatus(
                status = data.optString("status", "queued"),
                downloadUrl = data.optString("downloadUrl", ""),
                runUrl = data.optString("runUrl", ""),
                message = data.optString("error", "")
            )
        }
    }


    suspend fun downloadApk(context: Context, baseUrl: String, downloadUrl: String, packageId: String): String =
        withContext(Dispatchers.IO) {
            val base = java.net.URL(normalize(baseUrl))
            val target = java.net.URL(downloadUrl)
            require(target.protocol == "https" && target.host.equals(base.host, true) && target.port == base.port) {
                "The download link does not match the configured build service."
            }
            val request = Request.Builder().url(target).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("APK download failed (" + response.code + ")")
                val body = response.body ?: throw IllegalStateException("The build service returned an empty download.")
                val safeName = packageId.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".apk"
                val output: java.io.OutputStream
                var mediaUri: android.net.Uri? = null
                var file: File? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    mediaUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Unable to create the APK download file.")
                    output = context.contentResolver.openOutputStream(mediaUri!!)
                        ?: throw IllegalStateException("Unable to open the APK download file.")
                } else {
                    val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "")
                    if (!directory.exists() && !directory.mkdirs()) throw IllegalStateException("Unable to create the APK download folder.")
                    file = File(directory, safeName)
                    output = FileOutputStream(file!!)
                }
                try {
                    var found = false
                    output.use { destination ->
                        ZipInputStream(body.byteStream()).use { zip ->
                            while (true) {
                                val entry = zip.nextEntry ?: break
                                if (!entry.isDirectory && entry.name.substringAfterLast('/').endsWith(".apk", true)) {
                                    var total = 0L
                                    val buffer = ByteArray(8192)
                                    while (true) {
                                        val count = zip.read(buffer)
                                        if (count < 0) break
                                        total += count
                                        if (total > 250L * 1024L * 1024L) throw IllegalStateException("The APK exceeds the 250 MB safety limit.")
                                        destination.write(buffer, 0, count)
                                    }
                                    found = true
                                    break
                                }
                                zip.closeEntry()
                            }
                        }
                    }
                    if (!found) throw IllegalStateException("No APK file was found in the build package.")
                    if (mediaUri != null) {
                        val values = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                        context.contentResolver.update(mediaUri!!, values, null, null)
                        mediaUri.toString()
                    } else file!!.absolutePath
                } catch (error: Exception) {
                    mediaUri?.let { context.contentResolver.delete(it, null, null) }
                    file?.delete()
                    throw error
                }
            }
        }

    private fun normalize(value: String): String = value.trim().trimEnd('/')
}
