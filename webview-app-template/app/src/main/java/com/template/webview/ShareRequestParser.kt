package com.template.webview

import java.net.URI

data class SharePayload(val text: String, val title: String)

object ShareRequestParser {
    fun parse(raw: String, pageHost: String?, isMainFrame: Boolean, allowedHosts: Set<String>): SharePayload? {
        if (!isMainFrame || pageHost.isNullOrBlank() || allowedHosts.none { it.equals(pageHost, true) }) return null
        val uri = try { URI(raw) } catch (_: Exception) { return null }
        if (!uri.scheme.equals("webapp-share", true) || uri.host != "share" || uri.path.isNotEmpty()) return null
        val values = uri.rawQuery.orEmpty().split("&").mapNotNull {
            val pair = it.split("=", limit = 2)
            if (pair.size == 2) pair[0] to java.net.URLDecoder.decode(pair[1], Charsets.UTF_8.name()) else null
        }.toMap()
        return SharePayload(values["text"].orEmpty(), values["title"].orEmpty())
    }
}
