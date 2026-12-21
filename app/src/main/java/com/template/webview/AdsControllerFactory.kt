package com.template.webview

import android.app.Activity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdsControllerFactory {
    fun create(activity: Activity, config: AppConfig): TemplateAdsController {
        val enabled = config.raw.optJSONObject("ads")?.optBoolean("enabled", false) == true
        if (!enabled) return object : TemplateAdsController {
            override fun attach(container: LinearLayout) = Unit
            override fun onPageLoaded() = Unit
            override fun destroy() = Unit
        }
        MobileAds.initialize(activity)
        return object : TemplateAdsController {
            private val ads = config.raw.optJSONObject("ads")
            private val every = (ads?.optInt("interstitialEveryNPageLoads", 0) ?: 0).coerceAtLeast(0)
            private val interstitialId = ads?.optString("interstitialUnitId").orEmpty()
            private var pageLoads = 0
            private var interstitial: InterstitialAd? = null
            private var banner: AdView? = null
            private var destroyed = false

            override fun attach(container: LinearLayout) {
                val bannerId = ads?.optString("bannerUnitId").orEmpty()
                if (bannerId.isNotBlank()) {
                    val adView = AdView(activity)
                    banner = adView
                    adView.adUnitId = bannerId
                    val widthDp = (activity.resources.displayMetrics.widthPixels / activity.resources.displayMetrics.density).toInt()
                    adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp))
                    container.addView(adView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                    adView.loadAd(AdRequest.Builder().build())
                }
                loadInterstitial()
            }

            private fun loadInterstitial() {
                if (destroyed || every <= 0 || interstitialId.isBlank() || activity.isFinishing) return
                InterstitialAd.load(activity, interstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) { if (!destroyed && !activity.isFinishing) interstitial = ad }
                    override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
                })
            }

            override fun onPageLoaded() {
                if (destroyed) return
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

            override fun destroy() {
                destroyed = true
                banner?.destroy()
                banner = null
                interstitial = null
            }
        }
    }
}
