package com.example.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebsiteHtmlTest {
    @Test
    fun escapesMarkupInUserSuppliedText() {
        val html = WebsiteHtml.build(
            appName = "Test <script>",
            headline = "<img src=x onerror=alert(1)>",
            subtitle = "A safe page",
            about = "Hello & welcome",
            buttonText = "Contact",
            buttonUrl = "https://example.com",
            accentHex = "#55B8F2"
        )

        assertTrue(html.contains("Test &lt;script&gt;"))
        assertTrue(html.contains("&lt;img src=x onerror=alert(1)&gt;"))
        assertTrue(html.contains("Hello &amp; welcome"))
        assertFalse(html.contains("<script>"))
        assertFalse(html.contains("<img src=x"))
    }

    @Test
    fun ignoresUnsafeButtonSchemes() {
        val html = WebsiteHtml.build(
            appName = "Test",
            headline = "Hello",
            subtitle = "Welcome",
            about = "About",
            buttonText = "Open",
            buttonUrl = "javascript:alert(1)",
            accentHex = "red"
        )

        assertFalse(html.contains("javascript:"))
        assertTrue(html.contains("--accent:#55B8F2"))
    }

    @Test
    fun generatesResponsiveStandaloneHtml() {
        val html = WebsiteHtml.build(
            appName = "Test",
            headline = "Hello",
            subtitle = "Welcome",
            about = "Line one\nLine two",
            buttonText = "Contact",
            buttonUrl = "",
            accentHex = "#16A36A"
        )

        assertTrue(html.contains("name=\"viewport\""))
        assertTrue(html.contains("Line one<br>Line two"))
        assertTrue(html.contains("Made with RIDER WebCraft"))
    }
}
