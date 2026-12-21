package com.template.webview

import android.content.Context
import org.json.JSONObject

object ConfigParser {
    fun parse(json: String): AppConfig {
        val parsed = JSONObject(json)
        ConfigValidator.validate(parsed)
        return AppConfig(parsed)
    }
    fun load(context: Context): AppConfig =
        parse(context.assets.open("app-config.json").bufferedReader().use { it.readText() })
}

object ConfigValidator {
    // Build-time and runtime validation share the same rules.
    fun validate(config: JSONObject) {
        ConfigTools.validate(config.toString())
    }
}
