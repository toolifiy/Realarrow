package com.example.util

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Clean, Play Store & AdMob compliant manager for Arrow Reflex ads:
 * - Interstitial: natural game-over transition break when 5s timer expires.
 * - Rewarded: explicit user opt-in for +1 Heart (Out popup) or 24h skin trial (Shop).
 * Release builds use the publisher's real AdMob unit IDs; debug builds use Google's
 * official sample IDs to prevent invalid-traffic flags during development.
 */
object AdManager {
    private const val TAG = "AdManager"

    // Production AdMob Unit IDs
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-9356808065862787/8427158342"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-9356808065862787/9716189285"

    // Google official test Unit IDs (used ONLY when BuildConfig.DEBUG == true)
    private const val DEBUG_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val DEBUG_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    // Video ads on emulators / mobile networks often need 6–10s on first fetch
    private const val ON_DEMAND_TIMEOUT_MS = 10_000L
    private const val RETRY_DELAY_MS = 4_000L

    private val mainHandler = Handler(Looper.getMainLooper())

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private var isInitialized = false
    private var isInitializing = false
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var isShowing = false

    // Waiters attached to an in-flight load so tapping mid-preload never cancels or duplicates it
    private var pendingRewardedWaiter: ((RewardedAd?, String?) -> Unit)? = null
    private var pendingInterstitialWaiter: ((InterstitialAd?, String?) -> Unit)? = null

    private val activeInterstitialUnitId: String
        get() = if (BuildConfig.DEBUG) DEBUG_TEST_INTERSTITIAL_ID else INTERSTITIAL_AD_UNIT_ID

    private val activeRewardedUnitId: String
        get() = if (BuildConfig.DEBUG) DEBUG_TEST_REWARDED_ID else REWARDED_AD_UNIT_ID

    fun initialize(context: Context, onReady: (() -> Unit)? = null) {
        val appContext = context.applicationContext
        if (isInitialized) {
            preloadInterstitial(appContext)
            preloadRewarded(appContext)
            onReady?.invoke()
            return
        }
        if (isInitializing) return
        isInitializing = true

        mainHandler.post {
            try {
                MobileAds.initialize(appContext) {
                    isInitializing = false
                    isInitialized = true
                    Log.d(TAG, "MobileAds initialized (debug=${BuildConfig.DEBUG})")
                    preloadInterstitial(appContext)
                    preloadRewarded(appContext)
                    onReady?.invoke()
                }
            } catch (e: Exception) {
                isInitializing = false
                Log.e(TAG, "Failed to initialize MobileAds", e)
                onReady?.invoke()
            }
        }
    }

    fun preloadInterstitial(context: Context) {
        val appContext = context.applicationContext
        if (!isInitialized) {
            initialize(appContext)
            return
        }
        if (interstitialAd != null || isLoadingInterstitial || (isShowing && pendingInterstitialWaiter == null)) return
        isLoadingInterstitial = true

        mainHandler.post {
            try {
                InterstitialAd.load(
                    appContext,
                    activeInterstitialUnitId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            interstitialAd = ad
                            isLoadingInterstitial = false
                            Log.d(TAG, "Interstitial ad loaded (debug=${BuildConfig.DEBUG}).")
                            val waiter = pendingInterstitialWaiter
                            pendingInterstitialWaiter = null
                            if (waiter != null) {
                                interstitialAd = null
                                waiter(ad, null)
                            }
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            interstitialAd = null
                            isLoadingInterstitial = false
                            val reason = formatLoadError(error)
                            Log.w(TAG, "Interstitial load failed: $reason")
                            val waiter = pendingInterstitialWaiter
                            pendingInterstitialWaiter = null
                            if (waiter != null) {
                                waiter(null, reason)
                            } else {
                                mainHandler.postDelayed({ preloadInterstitial(appContext) }, RETRY_DELAY_MS)
                            }
                        }
                    }
                )
            } catch (e: Exception) {
                isLoadingInterstitial = false
                val reason = e.message ?: "Load error"
                Log.e(TAG, "Exception while loading interstitial", e)
                val waiter = pendingInterstitialWaiter
                pendingInterstitialWaiter = null
                waiter?.invoke(null, reason)
            }
        }
    }

    fun preloadRewarded(context: Context) {
        val appContext = context.applicationContext
        if (!isInitialized) {
            initialize(appContext)
            return
        }
        if (rewardedAd != null || isLoadingRewarded || (isShowing && pendingRewardedWaiter == null)) return
        isLoadingRewarded = true

        mainHandler.post {
            try {
                RewardedAd.load(
                    appContext,
                    activeRewardedUnitId,
                    AdRequest.Builder().build(),
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            rewardedAd = ad
                            isLoadingRewarded = false
                            Log.d(TAG, "Rewarded ad loaded (debug=${BuildConfig.DEBUG}).")
                            val waiter = pendingRewardedWaiter
                            pendingRewardedWaiter = null
                            if (waiter != null) {
                                rewardedAd = null
                                waiter(ad, null)
                            }
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            rewardedAd = null
                            isLoadingRewarded = false
                            val reason = formatLoadError(error)
                            Log.w(TAG, "Rewarded load failed: $reason")
                            val waiter = pendingRewardedWaiter
                            pendingRewardedWaiter = null
                            if (waiter != null) {
                                waiter(null, reason)
                            } else {
                                mainHandler.postDelayed({ preloadRewarded(appContext) }, RETRY_DELAY_MS)
                            }
                        }
                    }
                )
            } catch (e: Exception) {
                isLoadingRewarded = false
                val reason = e.message ?: "Load error"
                Log.e(TAG, "Exception while loading rewarded ad", e)
                val waiter = pendingRewardedWaiter
                pendingRewardedWaiter = null
                waiter?.invoke(null, reason)
            }
        }
    }

    /**
     * Displays the preloaded Interstitial ad on a natural transition break.
     * Reuses any in-flight preload and always invokes [onFinished] exactly once.
     */
    fun showRestartInterstitial(
        activity: Activity,
        onFinished: () -> Unit
    ) {
        if (isShowing) return
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }

        val completed = AtomicBoolean(false)
        fun finishOnce() {
            if (completed.compareAndSet(false, true)) {
                isShowing = false
                pendingInterstitialWaiter = null
                mainHandler.post { onFinished() }
            }
        }

        val cachedAd = interstitialAd
        if (cachedAd != null) {
            interstitialAd = null
            showLoadedInterstitial(activity, cachedAd, ::finishOnce)
            return
        }

        val appContext = activity.applicationContext
        isShowing = true

        val timeoutRunnable = Runnable {
            Log.w(TAG, "Interstitial timed out after ${ON_DEMAND_TIMEOUT_MS}ms; continuing.")
            finishOnce()
        }
        mainHandler.postDelayed(timeoutRunnable, ON_DEMAND_TIMEOUT_MS)

        pendingInterstitialWaiter = { ad, _ ->
            mainHandler.removeCallbacks(timeoutRunnable)
            if (completed.get() || activity.isFinishing || activity.isDestroyed) {
                if (ad != null && interstitialAd == null) interstitialAd = ad
                finishOnce()
            } else if (ad != null) {
                showLoadedInterstitial(activity, ad, ::finishOnce)
            } else {
                finishOnce()
                preloadInterstitial(appContext)
            }
        }

        // Kick off load if nothing is currently in flight
        if (!isLoadingInterstitial) {
            preloadInterstitial(appContext)
        }
    }

    /**
     * Displays a Rewarded Video ad for +1 Heart or a 24-hour skin trial.
     * Reuses any in-flight preload so tapping right after opening a screen works seamlessly.
     * Strictly grants [onRewardEarned] ONLY when AdMob fires the OnUserEarnedRewardListener.
     */
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: (reason: String) -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        if (isShowing) return
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }

        val appContext = activity.applicationContext
        val completed = AtomicBoolean(false)
        fun finishOnce() {
            if (completed.compareAndSet(false, true)) {
                isShowing = false
                pendingRewardedWaiter = null
                mainHandler.post { onFinished() }
            }
        }

        val cachedAd = rewardedAd
        if (cachedAd != null) {
            rewardedAd = null
            showLoadedRewarded(activity, cachedAd, onRewardEarned, onUnavailable, ::finishOnce)
            return
        }

        isShowing = true

        val timeoutRunnable = Runnable {
            Log.w(TAG, "Rewarded ad timed out after ${ON_DEMAND_TIMEOUT_MS}ms.")
            mainHandler.post { onUnavailable("Ad taking too long to load. Please try again.") }
            finishOnce()
        }
        mainHandler.postDelayed(timeoutRunnable, ON_DEMAND_TIMEOUT_MS)

        pendingRewardedWaiter = { ad, errorReason ->
            mainHandler.removeCallbacks(timeoutRunnable)
            if (completed.get() || activity.isFinishing || activity.isDestroyed) {
                if (ad != null && rewardedAd == null) rewardedAd = ad
                finishOnce()
            } else if (ad != null) {
                showLoadedRewarded(activity, ad, onRewardEarned, onUnavailable, ::finishOnce)
            } else {
                val msg = errorReason ?: "Ad not ready yet. Please try again."
                mainHandler.post { onUnavailable(msg) }
                finishOnce()
                preloadRewarded(appContext)
            }
        }

        // Start initialization/load if nothing is currently in flight
        if (!isLoadingRewarded) {
            if (!isInitialized) {
                initialize(appContext)
            } else {
                preloadRewarded(appContext)
            }
        }
    }

    private fun showLoadedInterstitial(
        activity: Activity,
        ad: InterstitialAd,
        finishOnce: () -> Unit
    ) {
        val appContext = activity.applicationContext
        isShowing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Interstitial ad displayed.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Interstitial ad dismissed.")
                finishOnce()
                preloadInterstitial(appContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Interstitial ad failed to show (${adError.code}): ${adError.message}")
                finishOnce()
                preloadInterstitial(appContext)
            }
        }
        try {
            ad.show(activity)
        } catch (e: Exception) {
            Log.e(TAG, "Exception displaying interstitial", e)
            finishOnce()
            preloadInterstitial(appContext)
        }
    }

    private fun showLoadedRewarded(
        activity: Activity,
        ad: RewardedAd,
        onRewardEarned: () -> Unit,
        onUnavailable: (reason: String) -> Unit,
        finishOnce: () -> Unit
    ) {
        val appContext = activity.applicationContext
        val rewardGranted = AtomicBoolean(false)
        isShowing = true

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad displayed.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed (rewardGranted=${rewardGranted.get()}).")
                finishOnce()
                preloadRewarded(appContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded ad failed to show (${adError.code}): ${adError.message}")
                mainHandler.post { onUnavailable("Ad couldn't open (${adError.code}). Try again.") }
                finishOnce()
                preloadRewarded(appContext)
            }
        }
        try {
            ad.show(activity) {
                if (rewardGranted.compareAndSet(false, true)) {
                    mainHandler.post { onRewardEarned() }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception displaying rewarded ad", e)
            mainHandler.post { onUnavailable("Ad couldn't open. Try again.") }
            finishOnce()
            preloadRewarded(appContext)
        }
    }

    private fun formatLoadError(error: LoadAdError): String {
        return when (error.code) {
            AdRequest.ERROR_CODE_NETWORK_ERROR -> "No internet connection for ads."
            AdRequest.ERROR_CODE_NO_FILL ->
                if (BuildConfig.DEBUG) "No test ad available right now (code 3)."
                else "Ad not available right now (code 3). New units can take ~1 hour."
            AdRequest.ERROR_CODE_INVALID_REQUEST -> "Invalid ad request (code 1)."
            else -> "Ad load failed (code ${error.code}). Try again."
        }
    }
}
