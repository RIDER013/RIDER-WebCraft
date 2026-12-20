package com.template.webview

import android.app.Activity
import android.content.Context
import android.widget.LinearLayout

interface TemplateAdsController {
    fun attach(container: LinearLayout)
    fun onPageLoaded()
}

object AdsControllerFactory {
    fun create(activity: Activity, config: AppConfig): TemplateAdsController = object : TemplateAdsController {
        override fun attach(container: LinearLayout) = Unit
        override fun onPageLoaded() = Unit
    }
}
