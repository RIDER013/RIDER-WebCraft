package com.template.webview

import android.widget.LinearLayout

interface TemplateAdsController {
    fun attach(container: LinearLayout)
    fun onPageLoaded()
    fun destroy()
}
