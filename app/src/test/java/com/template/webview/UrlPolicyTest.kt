package com.template.webview

import org.junit.Assert.*
import org.junit.Test

class UrlPolicyTest {
    private val p = UrlPolicy("example.org", setOf("sub.example.org", "my_site.example"), true)

    @Test fun internalHosts() {
        assertEquals(UrlDecision.INTERNAL, p.decide("https://example.org/a"))
        assertEquals(UrlDecision.INTERNAL, p.decide("https://sub.example.org"))
        assertEquals(UrlDecision.INTERNAL, p.decide("https://my_site.example/path"))
    }

    @Test fun externalSchemes() {
        listOf("https://other.test", "tel:123", "mailto:a@b.com", "sms:123", "geo:1,2")
            .forEach { assertEquals(UrlDecision.EXTERNAL, p.decide(it)) }
    }

    @Test fun blockedSchemesAndCredentials() {
        listOf("intent://x", "file:///x", "content://x", "javascript:alert(1)", "ftp://x",
            "https://user:pass@example.org").forEach { assertEquals(UrlDecision.BLOCKED, p.decide(it)) }
    }

    @Test fun uppercaseSchemeAndSpecialCharacters() {
        assertEquals(UrlDecision.INTERNAL, p.decide("HTTPS://EXAMPLE.ORG/a?q=$%20"))
        assertEquals(UrlDecision.INTERNAL, p.decide("https://example.org/a b"))
    }
}
