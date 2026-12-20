package com.template.webview
import org.junit.Assert.*
import org.junit.Test
class ShareRequestParserTest {
    private val hosts = setOf("example.org", "trusted.example")
    @Test fun acceptsMainFrameTrustedOrigin() { assertEquals("Hello", ShareRequestParser.parse("webapp-share://share?text=Hello&title=Test","example.org",true,hosts)?.text) }
    @Test fun rejectsSubframeAndUntrustedOrigin() {
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x","example.org",false,hosts))
        assertNull(ShareRequestParser.parse("webapp-share://share?text=x","evil.test",true,hosts))
    }
    @Test fun rejectsOtherSchemes() { assertNull(ShareRequestParser.parse("javascript:alert(1)","example.org",true,hosts)) }
}
