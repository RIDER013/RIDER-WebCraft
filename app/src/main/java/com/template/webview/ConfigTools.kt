package com.template.webview

import org.json.JSONObject
import java.net.URI

object ConfigTools {
    fun escapeAndroidString(value: String): String = buildString {
        value.forEachIndexed { index, character ->
            when (character) {
                '\\' -> { append('\\'); append('\\') }
                '\'' -> { append('\\'); append('\'') }
                '"' -> { append('\\'); append('"') }
                '@' -> if (index == 0) { append('\\'); append('@') } else append(character)
                '?' -> if (index == 0) { append('\\'); append('?') } else append(character)
                '<' -> append("&lt;")
                '&' -> append("&amp;")
                else -> append(character)
            }
        }
    }

    fun validate(json: String): JSONObject {
        val c = JSONObject(json)
        require(c.optString("appName").isNotBlank()) { "appName must not be empty" }
        require(c.optString("versionName").isNotBlank()) { "versionName must not be empty" }
        val id = c.optString("applicationId")
        require(id.matches(Regex("""[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+"""))) { "applicationId must be a valid dotted Android package ID" }
        val website = try { URI(c.optString("websiteUrl")) } catch (_: Exception) { null }
        require(website != null && website.scheme.equals("https", true) && !website.host.isNullOrBlank() && website.rawUserInfo == null) {
            "websiteUrl must be a valid HTTPS URL without credentials"
        }
        require(c.optString("themeColor").matches(Regex("#[0-9A-Fa-f]{6}"))) { "themeColor must use #RRGGBB" }
        require(c.optString("statusBarStyle", "light") in setOf("light", "dark")) { "statusBarStyle must be light or dark" }
        val versionCode = c.opt("versionCode")
        require(versionCode is Int && versionCode >= 1) { "versionCode must be an integer >= 1" }
        require(!c.has("allowedHosts") || c.opt("allowedHosts") is org.json.JSONArray) { "allowedHosts must be a list of hostnames" }
        val hosts = c.optJSONArray("allowedHosts")
        if (hosts != null) for (i in 0 until hosts.length()) {
            val host = hosts.getString(i)
            require(host.matches(Regex("(?i)[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?")) && !host.contains("..")) {
                "allowedHosts entries must be hostnames without scheme or path: $host"
            }
        }
        val splash = c.optJSONObject("splash")
        if (splash != null && splash.has("backgroundColor")) {
            require(splash.getString("backgroundColor").matches(Regex("#[0-9A-Fa-f]{6}"))) { "splash.backgroundColor must use #RRGGBB" }
        }
        val ads = c.optJSONObject("ads")
        if (ads?.optBoolean("enabled", false) == true) {
            val appId = c.optString("adMobAppId", "ca-app-pub-3940256099942544~3347511713")
            require(appId.matches(Regex("ca-app-pub-[0-9]+~[0-9]+"))) { "adMobAppId must be a valid AdMob application ID" }
            listOf("bannerUnitId", "interstitialUnitId").forEach { key ->
                val unitId = ads.optString(key)
                if (unitId.isNotBlank()) require(unitId.matches(Regex("ca-app-pub-[0-9]+/[0-9]+"))) { "$key must be a valid AdMob ad unit ID" }
            }
        }
        return c
    }
}
