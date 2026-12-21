package com.template.webview

import java.net.URI
import java.util.Locale

enum class UrlDecision { INTERNAL, EXTERNAL, BLOCKED }

class UrlPolicy(private val mainHost: String, allowedHosts: Set<String>, private val externalLinks: Boolean) {
    private val hosts = (allowedHosts + mainHost).map { it.lowercase(Locale.ROOT) }.toSet()

    fun decide(raw: String): UrlDecision {
        val value = raw.trim().replace(" ", "%20")
        val parsed = try { URI(value) } catch (_: Exception) { null }
        val scheme = (parsed?.scheme ?: Regex("^([A-Za-z][A-Za-z0-9+.-]*):").find(value)?.groupValues?.get(1))
            ?.lowercase(Locale.ROOT) ?: return UrlDecision.BLOCKED

        return when (scheme) {
            "https", "http" -> {
                if (parsed?.rawUserInfo != null || hasUserInfo(value)) return UrlDecision.BLOCKED
                val host = parsed?.host?.takeIf { it.isNotBlank() } ?: extractHttpHost(value) ?: return UrlDecision.BLOCKED
                if (host.lowercase(Locale.ROOT) in hosts) UrlDecision.INTERNAL
                else if (externalLinks) UrlDecision.EXTERNAL else UrlDecision.INTERNAL
            }
            "tel", "mailto", "sms", "geo" -> UrlDecision.EXTERNAL
            else -> UrlDecision.BLOCKED
        }
    }

    private fun hasUserInfo(value: String): Boolean {
        val authority = Regex("(?i)^https?://([^/?#]*)").find(value)?.groupValues?.get(1) ?: return false
        return '@' in authority
    }

    private fun extractHttpHost(value: String): String? {
        val authority = Regex("(?i)^https?://([^/?#]*)").find(value)?.groupValues?.get(1) ?: return null
        if (authority.isBlank() || '@' in authority) return null

        val host = if (authority.startsWith("[")) {
            val closingBracket = authority.indexOf(']')
            if (closingBracket <= 1) return null
            if (authority.length > closingBracket + 1) {
                val suffix = authority.substring(closingBracket + 1)
                if (!suffix.startsWith(":") || suffix.drop(1).isEmpty() || !suffix.drop(1).all(Char::isDigit)) return null
            }
            authority.substring(1, closingBracket)
        } else {
            val colon = authority.lastIndexOf(':')
            if (colon >= 0) {
                val port = authority.substring(colon + 1)
                if (port.isEmpty() || !port.all(Char::isDigit) || authority.indexOf(':') != colon) return null
                authority.substring(0, colon)
            } else authority
        }
        return host.takeIf { it.isNotBlank() && it.none(Char::isWhitespace) }?.lowercase(Locale.ROOT)
    }

    fun isMainHost(host: String?): Boolean = host?.lowercase(Locale.ROOT) in hosts
}
