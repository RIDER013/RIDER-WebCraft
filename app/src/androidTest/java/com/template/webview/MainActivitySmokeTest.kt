package com.template.webview

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {

    @Test
    fun appLaunchesAndCreatesWebViewUi() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.window.decorView
                assertNotNull("Activity content view must exist", root)
                assertTrue(
                    "A WebView should be present in the launched app UI",
                    containsView(root, WebView::class.java)
                )
                assertTrue(
                    "Pull-to-refresh container should be present",
                    containsView(root, SwipeRefreshLayout::class.java)
                )
            }
        }
    }

    private fun containsView(view: View, type: Class<out View>): Boolean {
        if (type.isInstance(view)) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsView(view.getChildAt(index), type)) return true
            }
        }
        return false
    }
}
