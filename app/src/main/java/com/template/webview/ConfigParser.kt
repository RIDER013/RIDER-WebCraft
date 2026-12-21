package com.template.webview

import android.content.Context
import org.json.JSONObject
import java.net.URI

object ConfigParser {
    fun parse(json: String): AppConfig {
        val parsed = JSONObject(json)
        ConfigValidator.validate(parsed)
        return AppConfig(parsed)
    }
    fun load(context: Context): AppConfig =
        parse(context.assets.open("app-config.json").bufferedReader().use { it.readText() })
}

object ConfigValidator {
    fun validate(config: JSONObject) {
        require(config.optString("appName").isNotBlank()) { "appName must not be empty" }
        require(config.optString("versionName").isNotBlank()) { "versionName must not be empty" }
        val id = config.optString("applicationId")
        require(id.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+"))) { "applicationId must be a valid dotted Android package ID" }
        val website = try { URI(config.optString("websiteUrl")) } catch (_: Exception) { null }
        require(website != null && website.scheme.equals("https", true) && !website.host.isNullOrBlank() && website.rawUserInfo == null) {
            "websiteUrl must be a valid HTTPS URL without credentials"
        }
        require(config.optString("themeColor").matches(Regex("#[0-9A-Fa-f]{6}"))) { "themeColor must use #RRGGBB" }
        require(config.optString("statusBarStyle", "light") in setOf("light", "dark")) { "statusBarStyle must be light or dark" }
        val versionCode = config.opt("versionCode")
        require(versionCode is Int && versionCode >= 1) { "versionCode must be an integer >= 1" }
        val hosts = config.optJSONArray("allowedHosts")
        if (hosts != null) for (i in 0 until hosts.length()) {
            val host = hosts.getString(i)
            require(host.matches(Regex("(?i)[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?")) && !host.contains("..")) {
                "allowedHosts entries must be hostnames without scheme or path: $host"
            }
        }
        val splash = config.optJSONObject("splash")
        if (splash != null && splash.has("backgroundColor")) {
            require(splash.getString("backgroundColor").matches(Regex("#[0-9A-Fa-f]{6}"))) { "splash.backgroundColor must use #RRGGBB" }
        }
    }
}
