package com.template.webview

import java.net.URI
import java.util.Locale

enum class UrlDecision { INTERNAL, EXTERNAL, BLOCKED }

class UrlPolicy(private val mainHost: String, allowedHosts: Set<String>, private val externalLinks: Boolean) {
    private val hosts = (allowedHosts + mainHost).map { it.lowercase(Locale.ROOT) }.toSet()

    fun decide(raw: String): UrlDecision {
        val value = raw.trim().replace(" ", "%20")
        val scheme = Regex("^([A-Za-z][A-Za-z0-9+.-]*):").find(value)?.groupValues?.get(1)
            ?.lowercase(Locale.ROOT) ?: return UrlDecision.BLOCKED
        return when (scheme) {
            "https", "http" -> {
                val uri = try { URI(value) } catch (_: Exception) { null }
                val uriHost = uri?.host
                val authorityHost = extractHost(value)
                if (uri?.rawUserInfo != null || authorityHost == null) return UrlDecision.BLOCKED
                val host = (uriHost ?: authorityHost).lowercase(Locale.ROOT)
                if (host in hosts) UrlDecision.INTERNAL
                else if (externalLinks) UrlDecision.EXTERNAL else UrlDecision.INTERNAL
            }
            "tel", "mailto", "sms", "geo" -> UrlDecision.EXTERNAL
            else -> UrlDecision.BLOCKED
        }
    }

    private fun extractHost(value: String): String? {
        val match = Regex("^[A-Za-z][A-Za-z0-9+.-]*://([^/?#]*)").find(value) ?: return null
        val authority = match.groupValues[1]
        if (authority.isBlank() || authority.contains("@")) return null
        if (authority.startsWith("[")) {
            val end = authority.indexOf(']')
            return if (end > 1) authority.substring(1, end) else null
        }
        return authority.substringBeforeLast(':').takeIf { authority.count { it == ':' } == 1 }
            ?: authority.takeIf { !it.contains(':') }
    }

    fun isMainHost(host: String?): Boolean = host?.lowercase(Locale.ROOT) in hosts
}
