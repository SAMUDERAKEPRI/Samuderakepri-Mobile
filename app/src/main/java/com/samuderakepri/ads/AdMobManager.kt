package com.samuderakepri.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.samuderakepri.config.AdsConfig

/**
 * Pengelola iklan layar penuh (Interstitial & Rewarded) dengan proteksi frequency cap,
 * status jaringan, dan penanganan error yang aman.
 */
object AdMobManager {
    private const val TAG = "SamuderaAdMob"

    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false
    private var interstitialShownThisSession = false
    private var articleOpenCount = 0

    private var rewardedAd: RewardedAd? = null
    private var isRewardedLoading = false

    fun preloadInterstitial(context: Context, isOnline: Boolean) {
        if (AdsConfig.INTERSTITIAL_UNIT_ID.isBlank() ||
            !isOnline ||
            interstitialShownThisSession ||
            interstitialAd != null ||
            isInterstitialLoading
        ) {
            return
        }
        isInterstitialLoading = true
        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                AdsConfig.INTERSTITIAL_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isInterstitialLoading = false
                        Log.i(TAG, "Interstitial siap ditampilkan.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isInterstitialLoading = false
                        Log.w(TAG, "Interstitial gagal dimuat: ${error.message}")
                    }
                },
            )
        }.onFailure { err ->
            isInterstitialLoading = false
            Log.e(TAG, "Error memuat Interstitial", err)
        }
    }

    fun onArticleOpened(
        activity: Activity?,
        isOnline: Boolean,
        hasError: Boolean,
    ) {
        if (AdsConfig.INTERSTITIAL_UNIT_ID.isBlank() || !isOnline || hasError) return
        articleOpenCount += 1

        if (interstitialShownThisSession) return
        if (articleOpenCount < AdsConfig.INTERSTITIAL_AFTER_ARTICLE_OPENS) {
            if (activity != null) {
                preloadInterstitial(activity, isOnline = true)
            }
            return
        }

        val ad = interstitialAd
        if (ad == null || activity == null || activity.isFinishing || activity.isDestroyed) {
            if (activity != null) {
                preloadInterstitial(activity, isOnline = true)
            }
            return
        }

        interstitialShownThisSession = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                Log.w(TAG, "Interstitial gagal tampil: ${adError.message}")
            }

            override fun onAdShowedFullScreenContent() {
                interstitialAd = null
                Log.i(TAG, "Interstitial tampil (1x per sesi terpenuhi).")
            }
        }
        runCatching { ad.show(activity) }
            .onFailure { err ->
                interstitialAd = null
                Log.e(TAG, "Gagal menampilkan Interstitial", err)
            }
    }

    fun preloadRewarded(context: Context, isOnline: Boolean) {
        if (AdsConfig.REWARDED_UNIT_ID.isBlank() || !isOnline || rewardedAd != null || isRewardedLoading) return
        isRewardedLoading = true
        runCatching {
            RewardedAd.load(
                context.applicationContext,
                AdsConfig.REWARDED_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isRewardedLoading = false
                        Log.i(TAG, "Rewarded ad siap.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isRewardedLoading = false
                        Log.w(TAG, "Rewarded ad gagal dimuat: ${error.message}")
                    }
                },
            )
        }.onFailure { err ->
            isRewardedLoading = false
            Log.e(TAG, "Error memuat Rewarded ad", err)
        }
    }

    fun showRewarded(
        activity: Activity?,
        isOnline: Boolean,
        onRewarded: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        if (AdsConfig.REWARDED_UNIT_ID.isBlank()) {
            onUnavailable("Unit iklan apresiasi belum diaktifkan.")
            return
        }
        if (!isOnline) {
            onUnavailable("Perlu koneksi internet untuk memuat iklan apresiasi.")
            return
        }
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailable("Tampilan belum siap. Silakan coba lagi.")
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            preloadRewarded(activity, isOnline = true)
            onUnavailable("Iklan sedang disiapkan. Ketuk lagi beberapa detik lagi.")
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewarded(activity, isOnline = true)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                onUnavailable("Iklan belum tersedia saat ini.")
            }
        }

        runCatching {
            ad.show(activity) {
                onRewarded()
            }
        }.onFailure { err ->
            rewardedAd = null
            Log.e(TAG, "Gagal menampilkan Rewarded ad", err)
            onUnavailable("Gagal membuka iklan apresiasi.")
        }
    }
}
