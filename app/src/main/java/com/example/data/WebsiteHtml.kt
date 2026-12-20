package com.example.data

/**
 * Creates a self-contained, responsive landing page for projects made inside WebCraft.
 * Text is escaped before it is inserted into HTML to prevent markup/script injection.
 */
object WebsiteHtml {
    fun build(
        appName: String,
        headline: String,
        subtitle: String,
        about: String,
        buttonText: String,
        buttonUrl: String,
        accentHex: String
    ): String {
        val safeName = escape(appName)
        val safeHeadline = escape(headline)
        val safeSubtitle = escape(subtitle)
        val safeAbout = escape(about).replace("\\n", "<br>")
        val safeButton = escape(buttonText)
        val safeUrl = safeLink(buttonUrl)
        val safeAccent = if (accentHex.matches(Regex("#[0-9A-Fa-f]{6}"))) accentHex else "#55B8F2"
        return """<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="theme-color" content="$safeAccent"><title>$safeName</title>
<style>
:root{color-scheme:light;--accent:$safeAccent}*{box-sizing:border-box}
body{margin:0;font-family:Arial,Helvetica,sans-serif;background:#f5f7fa;color:#18212b}
header{padding:22px 7%;background:#fff;border-bottom:1px solid #e6eaf0;font-weight:700}
main{max-width:820px;margin:8vh auto;padding:24px}
.hero{background:#fff;border:1px solid #e6eaf0;border-radius:24px;padding:clamp(28px,7vw,64px);box-shadow:0 18px 55px rgba(20,35,55,.07)}
h1{font-size:clamp(32px,7vw,54px);line-height:1.08;margin:0 0 16px}
.lead{font-size:18px;line-height:1.6;color:#586575;margin:0 0 24px}
.about{font-size:16px;line-height:1.8;color:#394655;margin:0 0 30px;white-space:normal}
a.cta{display:inline-block;background:var(--accent);color:#07131b;text-decoration:none;padding:14px 22px;border-radius:12px;font-weight:700}
footer{text-align:center;color:#8792a0;font-size:12px;padding:30px}
</style></head><body><header>$safeName</header>
<main><section class="hero"><h1>$safeHeadline</h1><p class="lead">$safeSubtitle</p><p class="about">$safeAbout</p>
${if (safeUrl.isNotBlank()) "<a class=\"cta\" href=\"$safeUrl\">$safeButton</a>" else ""}
</section></main><footer>Made with RIDER WebCraft</footer></body></html>"""
    }

    private fun escape(value: String): String = value
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&#39;")

    private fun safeLink(value: String): String {
        val trimmed = value.trim()
        return if (trimmed.startsWith("https://") || trimmed.startsWith("http://") || trimmed.startsWith("mailto:") || trimmed.startsWith("tel:")) escape(trimmed) else ""
    }
}
