package com.template.webview

import android.app.Activity
import android.widget.LinearLayout

object AdsControllerFactory {
    fun create(activity: Activity, config: AppConfig): TemplateAdsController = object : TemplateAdsController {
        override fun attach(container: LinearLayout) = Unit
        override fun onPageLoaded() = Unit
        override fun destroy() = Unit
    }
}
