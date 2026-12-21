package com.template.webview

import org.junit.Assert.assertEquals
import org.junit.Test

class AndroidStringEscaperTest {
    @Test fun escapesApostrophe() = assertEquals("it\\'s", AndroidStringEscaper.escape("it's"))
    @Test fun escapesQuotes() = assertEquals("\\\"ok\\\"", AndroidStringEscaper.escape("\"ok\""))
    @Test fun escapesLeadingResourceMarkers() {
        assertEquals("\\@home", AndroidStringEscaper.escape("@home"))
        assertEquals("\\?x", AndroidStringEscaper.escape("?x"))
    }
    @Test fun escapesMarkupAndBackslash() {
        val escapedMarkup = buildString {
            append('\\').append('u').append("003c")
            append('b').append('>')
            append('\\').append('u').append("0026")
        }
        assertEquals(escapedMarkup, AndroidStringEscaper.escape("<b>&"))
        assertEquals("\\\\", AndroidStringEscaper.escape("\\"))
    }
}
