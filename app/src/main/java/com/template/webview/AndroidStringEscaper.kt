package com.template.webview

object AndroidStringEscaper {
    fun escape(value: String): String = buildString {
        value.forEachIndexed { index, c ->
            when (c) {
                '\\' -> append("\\\\")
                '\'' -> append("\\'")
                '"' -> append("\\\"")
                '@' -> if (index == 0) append("\\@") else append(c)
                '?' -> if (index == 0) append("\\?") else append(c)
                '<' -> append("&lt;")
                '&' -> append("&amp;")
                else -> append(c)
            }
        }
    }
}
