package com.example.util

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AdManager {
    private const val TAG = "AdManager"
    private const val PREFS_NAME = "ad_manager_prefs"
    private const val KEY_LAST_REWARDED_DATE = "last_rewarded_ad_date"

    // Unity Ads Placement IDs directly from Unity Dashboard
    const val UNITY_INTERSTITIAL_PLACEMENT_ID = "Interstitial_Android"
    const val UNITY_REWARDED_PLACEMENT_ID = "Rewarded_Android"
    
    // Unity Game ID from Unity Dashboard
    const val UNITY_GAME_ID = "800360876"
    
    // TEST MODE = true guarantees test ads will show on emulator & devices before store publishing
    private const val UNITY_TEST_MODE = true

    private var isUnityInitialized = false
    private val loadedPlacements = mutableSetOf<String>()
    private var isAdShowingCurrently = false

    fun initialize(context: Context) {
        if (isUnityInitialized) return

        try {
            Log.d(TAG, "Initializing Unity Ads with Game ID: $UNITY_GAME_ID, TestMode: $UNITY_TEST_MODE...")
            UnityAds.initialize(
                context.applicationContext,
                UNITY_GAME_ID,
                UNITY_TEST_MODE,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        isUnityInitialized = true
                        Log.d(TAG, "Unity Ads initialized successfully for Game ID: $UNITY_GAME_ID.")
                        preloadAllPlacements(context.applicationContext)
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError?,
                        message: String?
                    ) {
                        Log.w(TAG, "Unity Ads init failed: $error - $message")
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing Unity Ads SDK", e)
        }
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun isFirstOutToday(context: Context): Boolean {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastDate = getPrefs(context).getString(KEY_LAST_REWARDED_DATE, "") ?: ""
        return today != lastDate
    }

    private fun markFirstOutCompletedToday(context: Context) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        getPrefs(context).edit().putString(KEY_LAST_REWARDED_DATE, today).apply()
        Log.d(TAG, "Marked daily rewarded ad completed for date: $today")
    }

    fun preloadAllPlacements(context: Context) {
        if (!UnityAds.isInitialized) {
            initialize(context)
            return
        }

        loadPlacement(UNITY_REWARDED_PLACEMENT_ID)
        loadPlacement(UNITY_INTERSTITIAL_PLACEMENT_ID)
    }

    private fun loadPlacement(placementId: String) {
        UnityAds.load(
            placementId,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placement: String) {
                    loadedPlacements.add(placement)
                    Log.d(TAG, "Unity Ad loaded successfully: $placement")
                }

                override fun onUnityAdsFailedToLoad(
                    placement: String,
                    error: UnityAds.UnityAdsLoadError,
                    message: String
                ) {
                    loadedPlacements.remove(placement)
                    Log.w(TAG, "Unity load failed for '$placement' ($error): $message")
                }
            }
        )
    }

    /**
     * Primary Ad Trigger:
     * - First out of the day -> Shows Unity Rewarded Ad (Rewarded_Android)
     * - Subsequent outs -> Shows Unity Interstitial Ad (Interstitial_Android)
     */
    fun showGameOverAd(
        activity: Activity,
        onHeartAwarded: () -> Unit,
        onAdClosed: () -> Unit
    ) {
        if (isAdShowingCurrently) {
            Log.w(TAG, "Ad is already displaying, ignoring duplicate trigger.")
            return
        }

        val needsRewardedToday = isFirstOutToday(activity)
        val targetPlacement = if (needsRewardedToday) UNITY_REWARDED_PLACEMENT_ID else UNITY_INTERSTITIAL_PLACEMENT_ID
        val fallbackPlacement = if (needsRewardedToday) UNITY_INTERSTITIAL_PLACEMENT_ID else UNITY_REWARDED_PLACEMENT_ID

        Log.d(TAG, "showGameOverAd triggered. Needs Rewarded: $needsRewardedToday, Target: $targetPlacement")

        if (UnityAds.isInitialized) {
            isAdShowingCurrently = true
            showPlacementWithFallback(
                activity = activity,
                primaryPlacement = targetPlacement,
                fallbackPlacement = fallbackPlacement,
                isRewarded = needsRewardedToday,
                onHeartAwarded = onHeartAwarded,
                onAdClosed = onAdClosed
            )
        } else {
            Log.w(TAG, "Unity Ads not initialized yet. Initializing now...")
            initialize(activity)
            onHeartAwarded()
            onAdClosed()
        }
    }

    private fun showPlacementWithFallback(
        activity: Activity,
        primaryPlacement: String,
        fallbackPlacement: String,
        isRewarded: Boolean,
        onHeartAwarded: () -> Unit,
        onAdClosed: () -> Unit
    ) {
        val showOptions = UnityAdsShowOptions()
        
        // Force load if not loaded
        UnityAds.load(primaryPlacement, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placement: String) {
                loadedPlacements.add(placement)
            }
            override fun onUnityAdsFailedToLoad(placement: String, error: UnityAds.UnityAdsLoadError, message: String) {
                Log.w(TAG, "Direct load before show failed: $placement, error: $error")
            }
        })

        UnityAds.show(
            activity,
            primaryPlacement,
            showOptions,
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowStart(placementId: String) {
                    Log.d(TAG, "Unity Ad started showing: $placementId")
                }

                override fun onUnityAdsShowClick(placementId: String) {
                    Log.d(TAG, "Unity Ad clicked: $placementId")
                }

                override fun onUnityAdsShowComplete(
                    placementId: String,
                    state: UnityAds.UnityAdsShowCompletionState
                ) {
                    Log.d(TAG, "Unity Ad completed: $placementId, state: $state")
                    isAdShowingCurrently = false
                    if (isRewarded) {
                        markFirstOutCompletedToday(activity)
                    }
                    preloadAllPlacements(activity.applicationContext)
                    onHeartAwarded()
                    onAdClosed()
                }

                override fun onUnityAdsShowFailure(
                    placementId: String,
                    error: UnityAds.UnityAdsShowError,
                    message: String
                ) {
                    Log.w(TAG, "Primary show failed for $placementId: $message. Trying fallback placement $fallbackPlacement...")
                    
                    // Try fallback placement once
                    UnityAds.show(
                        activity,
                        fallbackPlacement,
                        showOptions,
                        object : IUnityAdsShowListener {
                            override fun onUnityAdsShowStart(placementId: String) {
                                Log.d(TAG, "Fallback Unity Ad started showing: $placementId")
                            }

                            override fun onUnityAdsShowClick(placementId: String) {}

                            override fun onUnityAdsShowComplete(
                                placementId: String,
                                state: UnityAds.UnityAdsShowCompletionState
                            ) {
                                Log.d(TAG, "Fallback Unity Ad completed: $placementId")
                                isAdShowingCurrently = false
                                if (isRewarded) {
                                    markFirstOutCompletedToday(activity)
                                }
                                preloadAllPlacements(activity.applicationContext)
                                onHeartAwarded()
                                onAdClosed()
                            }

                            override fun onUnityAdsShowFailure(
                                placementId: String,
                                error: UnityAds.UnityAdsShowError,
                                message: String
                            ) {
                                Log.w(TAG, "Fallback Unity Ad show failed: $message. Resuming game.")
                                isAdShowingCurrently = false
                                preloadAllPlacements(activity.applicationContext)
                                onHeartAwarded()
                                onAdClosed()
                            }
                        }
                    )
                }
            }
        )
    }
}
