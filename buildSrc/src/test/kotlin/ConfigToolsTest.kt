package com.template.webview

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows

class ConfigToolsTest {
    private val valid = """{"appName":"Demo","applicationId":"com.example.demo","versionName":"1","versionCode":1,"websiteUrl":"https://example.org","themeColor":"#AABBCC","allowedHosts":[]}"""
    @Test fun acceptsValidConfig() { assertEquals("Demo", ConfigTools.validate(valid).getString("appName")) }
    @Test fun rejectsHttpCredentialsAndMissingHost() {
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("https://", "http://")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("https://example.org", "https://user:pass@example.org")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("https://example.org", "https:///path")) }
    }
    @Test fun rejectsBadPackageColorVersionAndHosts() {
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("com.example.demo", "bad")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("#AABBCC", "#ABC")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("\"versionCode\":1", "\"versionCode\":0")) }
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(valid.replace("\"allowedHosts\":[]", "\"allowedHosts\":[\"https://bad.test\"]")) }
    }
    @Test fun rejectsAllowedHostsThatAreNotAnArray() {
        val invalid = valid.replace("\\\"allowedHosts\\\":[]", "\\\"allowedHosts\\\":\\\"example.org\\\"")
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(invalid) }
    }
    @Test fun validatesSplashBackgroundColor() {
        val good = valid.dropLast(1) + ",\"splash\":{\"backgroundColor\":\"#112233\"}}"
        assertEquals("#112233", ConfigTools.validate(good).getJSONObject("splash").getString("backgroundColor"))
        val bad = valid.dropLast(1) + ",\"splash\":{\"backgroundColor\":\"#123\"}}"
        assertThrows(IllegalArgumentException::class.java) { ConfigTools.validate(bad) }
    }
    @Test fun escapesAndroidStringSpecialCharacters() {
        assertEquals("it\\'s", ConfigTools.escapeAndroidString("it's"))
        assertEquals("\\\"quoted\\\"", ConfigTools.escapeAndroidString("\"quoted\""))
        assertEquals("\\@home", ConfigTools.escapeAndroidString("@home"))
        assertEquals("\\?x", ConfigTools.escapeAndroidString("?x"))
        assertEquals("&lt;b>&amp;", ConfigTools.escapeAndroidString("<b>&"))
        assertEquals("\\\\", ConfigTools.escapeAndroidString("\\"))
    }
}
