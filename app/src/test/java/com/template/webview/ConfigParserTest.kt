package com.template.webview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConfigParserTest {
    private val valid = """{"appName":"Demo","applicationId":"com.example.demo","versionName":"1.0","versionCode":1,"websiteUrl":"https://example.org","allowedHosts":["shop.example.org"],"themeColor":"#112233","statusBarStyle":"light"}"""
    @Test fun acceptsValidConfig() { assertEquals("Demo", ConfigParser.parse(valid).raw.getString("appName")) }
    @Test fun rejectsHttpUrl() { assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("https://", "http://")) } }
    @Test fun rejectsCredentialsAndMissingHost() {
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("https://example.org", "https://user:pass@example.org")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("https://example.org", "https:///path")) }
    }
    @Test fun rejectsInvalidApplicationIdColorAndVersionCode() {
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("com.example.demo", "invalid")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("#112233", "#123")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("\"versionCode\":1", "\"versionCode\":0")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("\"versionCode\":1", "\"versionCode\":1.5")) }
    }
    @Test fun rejectsHostsWithSchemeOrPath() {
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("shop.example.org", "https://shop.example.org")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigParser.parse(valid.replace("shop.example.org", "shop.example.org/path")) }
    }
}
