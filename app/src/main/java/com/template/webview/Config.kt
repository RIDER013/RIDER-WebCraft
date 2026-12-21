package com.template.webview

import android.content.Context
import org.json.JSONObject

data class AppConfig(val raw: JSONObject) {
    val url get() = raw.getString("websiteUrl")
    val host get() = android.net.Uri.parse(url).host.orEmpty()
    val features get() = raw.optJSONObject("features") ?: JSONObject()
    val permissions get() = raw.optJSONObject("permissions") ?: JSONObject()
    val offline get() = raw.optJSONObject("offline") ?: JSONObject()
    val allowedHosts get() = buildSet {
        val a = raw.optJSONArray("allowedHosts") ?: return@buildSet
        for (i in 0 until a.length()) add(a.optString(i))
    }
    companion object {
        fun load(context: Context): AppConfig = AppConfig(JSONObject(context.assets.open("app-config.json").bufferedReader().use { it.readText() }))
    }
}
