package com.template.webview

import org.junit.Assert.*
import org.junit.Test

class ShareRequestParserTest {
    @Test fun acceptsMainFramePrimaryHttpsOrigin() {
        val result = ShareRequestParser.parse("webapp-share://share?text=Hello&title=Test", "https://example.org/home", true, "example.org")
        assertEquals("Hello", result?.text)
        assertEquals("Test", result?.title)
    }
    @Test fun rejectsSubframeAndUntrustedOrigin() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x", "https://example.org/", false, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x", "https://evil.test/", true, "example.org"))
    }
    @Test fun rejectsHttpAndOtherSchemes() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x", "http://example.org/", true, "example.org"))
        assertNull(ShareRequestParser.parse("javascript:alert(1)", "https://example.org/", true, "example.org"))
    }
}
