package com.template.webview

import org.junit.Assert.*
import org.junit.Test

class UrlPolicyTest {
    private val p = UrlPolicy("example.org", setOf("sub.example.org"), true)

    @Test fun internalHosts() {
        assertEquals(UrlDecision.INTERNAL, p.decide("https://example.org/a"))
        assertEquals(UrlDecision.INTERNAL, p.decide("https://sub.example.org"))
    }

    @Test fun externalSchemes() {
        listOf("https://other.test", "tel:123", "mailto:a@b.com", "sms:123", "geo:1,2").forEach {
            assertEquals(UrlDecision.EXTERNAL, p.decide(it))
        }
    }

    @Test fun blockedSchemes() {
        listOf("intent://x", "file:///x", "content://x", "javascript:alert(1)", "ftp://x").forEach {
            assertEquals(UrlDecision.BLOCKED, p.decide(it))
        }
    }

    @Test fun uppercaseSchemeDollarAndSpaces() {
        assertEquals(UrlDecision.INTERNAL, p.decide("HTTPS://EXAMPLE.ORG/a?q=$%20"))
        assertEquals(UrlDecision.INTERNAL, p.decide("https://example.org/a b"))
    }

    @Test fun underscoreHostUsesManualFallback() {
        val policy = UrlPolicy("my_site.example", emptySet(), true)
        assertEquals(UrlDecision.INTERNAL, policy.decide("https://my_site.example/path"))
    }

    @Test fun credentialsRemainBlocked() {
        assertEquals(UrlDecision.BLOCKED, p.decide("https://user:pass@example.org/path"))
    }
}
