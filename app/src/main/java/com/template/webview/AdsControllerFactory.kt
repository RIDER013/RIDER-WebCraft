package com.template.webview

import android.app.Activity
import android.content.Context
import android.view.ViewGroup
import android.widget.LinearLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.LoadAdError

object AdsControllerFactory {
    fun create(activity: Activity, config: AppConfig): TemplateAdsController {
        val ads = config.raw.optJSONObject("ads")
        if (ads?.optBoolean("enabled") != true) return object : TemplateAdsController {
            override fun attach(container: LinearLayout) = Unit
            override fun onPageLoaded() = Unit
        }
        MobileAds.initialize(activity)
        return object : TemplateAdsController {
            private var pageLoads = 0
            private var interstitial: InterstitialAd? = null
            private val every = (ads?.optInt("interstitialEveryNPageLoads", 0) ?: 0).coerceAtLeast(0)
            private val interstitialId = ads?.optString("interstitialUnitId").orEmpty()

            override fun attach(container: LinearLayout) {
                val bannerId = ads?.optString("bannerUnitId").orEmpty()
                if (bannerId.isBlank()) return
                val banner = AdView(activity)
                banner.adUnitId = bannerId
                val widthDp = (activity.resources.displayMetrics.widthPixels / activity.resources.displayMetrics.density).toInt()
                banner.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp))
                container.addView(banner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                banner.loadAd(AdRequest.Builder().build())
                loadInterstitial()
            }

            private fun loadInterstitial() {
                if (every <= 0 || interstitialId.isBlank()) return
                InterstitialAd.load(activity, interstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                    override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
                })
            }

            override fun onPageLoaded() {
                pageLoads++
                if (every > 0 && pageLoads % every == 0) {
                    val ad = interstitial
                    if (ad != null && !activity.isFinishing) {
                        interstitial = null
                        ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() { loadInterstitial() }
                            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) { loadInterstitial() }
                        }
                        ad.show(activity)
                    } else if (ad == null) loadInterstitial()
                }
            }
        }
    }
}
