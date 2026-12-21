package com.template.webview

object AndroidStringEscaper {
    fun escape(value: String): String = buildString {
        value.forEachIndexed { index, c ->
            when (c) {
                '\\' -> append('\\').append('\\')
                '\'' -> append('\\').append('\'')
                '"' -> append('\\').append('"')
                '@' -> if (index == 0) append('\\').append('@') else append(c)
                '?' -> if (index == 0) append('\\').append('?') else append(c)
                '<' -> append('\\').append('u').append("003c")
                '&' -> append('\\').append('u').append("0026")
                else -> append(c)
            }
        }
    }
}
