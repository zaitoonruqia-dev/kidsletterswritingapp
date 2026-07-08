package com.ruqiazaitoon.kidsalphbetwriting.ads

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.Calendar

class LetterCompleteAdManager(
    private val context: Context,
    private val productionAdUnitId: String
) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("letter_complete_ads", Context.MODE_PRIVATE)
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var initialized = false

    private val adUnitId: String
        get() = if (isDebuggable()) TEST_INTERSTITIAL_AD_UNIT_ID else productionAdUnitId

    fun initialize() {
        if (initialized) return
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )
        MobileAds.initialize(appContext) {
            preload()
        }
        initialized = true
    }

    fun preload() {
        if (isLoading || interstitialAd != null || !canShowToday()) return
        isLoading = true
        InterstitialAd.load(
            appContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isLoading = false
                }
            }
        )
    }

    fun showAfterLetterComplete(activity: Activity, onFinished: () -> Unit) {
        resetDailyCountIfNeeded()
        val ad = interstitialAd
        if (!canShowToday() || ad == null) {
            preload()
            onFinished()
            return
        }

        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                recordShownAd()
                preload()
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                preload()
                onFinished()
            }
        }
        ad.show(activity)
    }

    private fun canShowToday(): Boolean {
        resetDailyCountIfNeeded()
        return preferences.getInt(KEY_DAILY_COUNT, 0) < DAILY_AD_LIMIT
    }

    private fun recordShownAd() {
        resetDailyCountIfNeeded()
        preferences.edit()
            .putInt(KEY_DAILY_COUNT, preferences.getInt(KEY_DAILY_COUNT, 0) + 1)
            .apply()
    }

    private fun resetDailyCountIfNeeded() {
        val today = todayKey()
        if (preferences.getInt(KEY_DAY, -1) != today) {
            preferences.edit()
                .putInt(KEY_DAY, today)
                .putInt(KEY_DAILY_COUNT, 0)
                .apply()
        }
    }

    private fun todayKey(): Int {
        val calendar = Calendar.getInstance()
        return calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
    }

    private fun isDebuggable(): Boolean {
        return appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }

    private companion object {
        const val DAILY_AD_LIMIT = 4
        const val KEY_DAY = "day"
        const val KEY_DAILY_COUNT = "daily_count"
        const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    }
}
