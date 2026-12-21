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

    @Test fun malformedPercentEncodingReturnsNull() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=100% natural", "https://example.org/", true, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=%zz", "https://example.org/", true, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=%", "https://example.org/", true, "example.org"))
    }

    @Test fun acceptsValidEncodedTextAndTitle() {
        val result = ShareRequestParser.parse("webapp-share://share?text=Hello%20world&title=My%20page", "https://example.org/", true, "example.org")
        assertEquals("Hello world", result?.text)
        assertEquals("My page", result?.title)
    }

    @Test fun rejectsPageCredentialsAndShareUriExtras() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x", "https://user:pass@example.org/", true, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share/path?text=x", "https://example.org/", true, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x#fragment", "https://example.org/", true, "example.org"))
    }

    @Test fun acceptsCaseInsensitiveTrustedHost() {
        assertEquals("ok", ShareRequestParser.parse("webapp-share://share?text=ok", "https://EXAMPLE.ORG/", true, "example.org")?.text)
    }
}
