package com.template.webview

import org.junit.Assert.*
import org.junit.Test

class ShareRequestParserTest {
    private val page = "https://example.org/home"
    private val share = "webapp-share://share?text=Hello%20world&title=Test%20title"

    @Test fun acceptsValidTextAndTitle() {
        val result = ShareRequestParser.parse(share, page, true, "example.org")
        assertEquals("Hello world", result?.text)
        assertEquals("Test title", result?.title)
    }

    @Test fun rejectsMalformedPercentEncoding() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=100% natural", page, true, "example.org"))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=%zz", page, true, "example.org"))
    }

    @Test fun rejectsSubframeWrongHostAndHttpPage() {
        assertNull(ShareRequestParser.parse(share, page, false, "example.org"))
        assertNull(ShareRequestParser.parse(share, "https://evil.test/", true, "example.org"))
        assertNull(ShareRequestParser.parse(share, "http://example.org/", true, "example.org"))
    }

    @Test fun rejectsNonShareScheme() {
        assertNull(ShareRequestParser.parse("javascript:alert(1)", page, true, "example.org"))
    }
}
