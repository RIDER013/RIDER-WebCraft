package com.template.webview

import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {
    @Test
    fun launchesWithWebViewAndPullToRefresh() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.window.decorView
                val webView = findView(root, WebView::class.java)
                assertNotNull("MainActivity should contain a WebView", webView)
                assertTrue("Pull-to-refresh container should be present", findView(root, SwipeRefreshLayout::class.java) != null)
                webView!!
                assertFalse("File access must remain disabled", webView.settings.allowFileAccess)
                assertFalse("Content access must remain disabled", webView.settings.allowContentAccess)
                assertTrue("Mixed content must never be allowed", webView.settings.mixedContentMode == WebSettings.MIXED_CONTENT_NEVER_ALLOW)
                assertTrue("JavaScript should follow the template default", webView.settings.javaScriptEnabled)
            }
        }
    }

    private fun <T : View> findView(view: View, type: Class<T>): T? {
        if (type.isInstance(view)) return type.cast(view)
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findView(view.getChildAt(index), type)?.let { return it }
            }
        }
        return null
    }
}
