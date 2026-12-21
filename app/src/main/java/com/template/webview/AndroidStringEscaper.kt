package com.template.webview

object AndroidStringEscaper {
    fun escape(value: String): String = ConfigTools.escapeAndroidString(value)
}
