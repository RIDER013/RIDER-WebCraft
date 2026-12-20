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
                '<' -> append("\\u003c")
                '&' -> append("\\u0026")
                else -> append(c)
            }
        }
    }
}
