package com.template.webview

import java.net.URI
import java.util.Locale

enum class UrlDecision { INTERNAL, EXTERNAL, BLOCKED }

class UrlPolicy(private val mainHost: String, allowedHosts: Set<String>, private val externalLinks: Boolean) {
    private val hosts = (allowedHosts + mainHost).map { it.lowercase(Locale.ROOT) }.toSet()
    fun decide(raw: String): UrlDecision {
        val uri = try { URI(raw.trim().replace(" ", "%20")) } catch (_: Exception) { return UrlDecision.BLOCKED }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return UrlDecision.BLOCKED
        if ((scheme == "https" || scheme == "http") && (uri.host.isNullOrBlank() || uri.rawUserInfo != null)) return UrlDecision.BLOCKED
        return when (scheme) {
            "https", "http" -> if (uri.host?.lowercase(Locale.ROOT) in hosts) UrlDecision.INTERNAL else if (externalLinks) UrlDecision.EXTERNAL else UrlDecision.INTERNAL
            "tel", "mailto", "sms", "geo" -> UrlDecision.EXTERNAL
            else -> UrlDecision.BLOCKED
        }
    }
    fun isMainHost(host: String?): Boolean = host?.lowercase(Locale.ROOT) in hosts
}
