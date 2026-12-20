package com.template.webview
import org.junit.Assert.*
import org.junit.Test
class AndroidStringEscaperTest {
 @Test fun escapesAndroidSpecialCharacters(){ assertEquals("it\\'s \\\"ok\\\" \\@home \\?x \\u003cb\\u0026 \\\\", AndroidStringEscaper.escape("it's \"ok\" @home ?x <b>& \\")) }
}
