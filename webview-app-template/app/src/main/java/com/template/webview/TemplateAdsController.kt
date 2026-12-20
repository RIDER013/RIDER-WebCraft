package com.template.webview

import android.app.Activity
import android.widget.LinearLayout

interface TemplateAdsController {
    fun attach(container: LinearLayout)
    fun onPageLoaded()
}
