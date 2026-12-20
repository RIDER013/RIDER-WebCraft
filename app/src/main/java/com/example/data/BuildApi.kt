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

    private fun normalize(value: String): String = value.trim().trimEnd('/')
}
