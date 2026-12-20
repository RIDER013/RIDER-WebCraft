package com.template.webview

import android.net.Uri
import java.net.URI
import java.util.Locale

enum class UrlDecision { INTERNAL, EXTERNAL, BLOCKED }

class UrlPolicy(private val mainHost: String, allowedHosts: Set<String>, private val externalLinks: Boolean) {
    private val hosts = (allowedHosts + mainHost).map { it.lowercase(Locale.ROOT) }.toSet()
    fun decide(raw: String): UrlDecision {
        val uri = try { URI(raw.trim()) } catch (_: Exception) { return UrlDecision.BLOCKED }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return UrlDecision.BLOCKED
        return when (scheme) {
            "https", "http" -> if (uri.host?.lowercase(Locale.ROOT) in hosts) UrlDecision.INTERNAL else if (externalLinks) UrlDecision.EXTERNAL else UrlDecision.INTERNAL
            "tel", "mailto", "sms", "geo" -> UrlDecision.EXTERNAL
            else -> UrlDecision.BLOCKED
        }
    }
    fun isMainHost(host: String?): Boolean = host?.lowercase(Locale.ROOT) in hosts
}
