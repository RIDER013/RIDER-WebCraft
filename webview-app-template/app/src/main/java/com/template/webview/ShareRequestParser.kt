package com.template.webview

import java.net.URI
import java.net.URLDecoder

data class SharePayload(val text: String, val title: String)

object ShareRequestParser {
    fun parse(raw: String, pageUrl: String?, isMainFrame: Boolean, mainHost: String): SharePayload? {
        if (!isMainFrame || pageUrl.isNullOrBlank()) return null
        val page = try { URI(pageUrl) } catch (_: Exception) { return null }
        if (!page.scheme.equals("https", true) || !page.host.equals(mainHost, true) || page.rawUserInfo != null) return null
        val uri = try { URI(raw) } catch (_: Exception) { return null }
        if (!uri.scheme.equals("webapp-share", true) || uri.host != "share" || uri.path.isNotEmpty() || uri.rawFragment != null) return null
        val values = uri.rawQuery.orEmpty().split("&").mapNotNull { item ->
            val pair = item.split("=", limit = 2)
            if (pair.size == 2) {
                val key = URLDecoder.decode(pair[0], Charsets.UTF_8.name())
                val value = URLDecoder.decode(pair[1], Charsets.UTF_8.name())
                key to value
            } else null
        }.toMap()
        return SharePayload(values["text"].orEmpty(), values["title"].orEmpty())
    }
}
