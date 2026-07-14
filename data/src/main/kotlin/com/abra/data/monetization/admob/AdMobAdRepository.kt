package com.abra.data.monetization.admob

import android.app.Activity
import com.abra.data.monetization.AdSdkInitializer
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import com.abra.domain.monetization.repository.AdImpressionLogger
import com.abra.data.monetization.BannerAdViewProvider
import com.abra.data.monetization.CurrentActivityHolder
import com.abra.domain.monetization.model.AdImpressionEvent
import com.abra.domain.monetization.model.AdNetworkId
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdShowResult
import com.abra.domain.monetization.model.AdSlotUiState
import com.abra.domain.monetization.model.AdUnitConfig
import com.abra.domain.monetization.repository.AdRepository
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Singleton
class AdMobAdRepository
    @Inject
    constructor(
        private val config: AdUnitConfig,
        private val adSdkInitializer: AdSdkInitializer,
        private val currentActivityHolder: CurrentActivityHolder,
        private val adImpressionLogger: AdImpressionLogger,
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : AdRepository,
        BannerAdViewProvider {
        private val bannerStates = MutableStateFlow<Map<AdPlacement, AdSlotUiState>>(emptyMap())
        private val bannerViews = mutableMapOf<AdPlacement, AdView>()
        private var interstitialAd: InterstitialAd? = null
        private var interstitialLoadedPlacement: AdPlacement? = null

        override fun observeBannerState(placement: AdPlacement): Flow<AdSlotUiState> =
            bannerStates.map { states -> states[placement] ?: AdSlotUiState.Hidden }

        override suspend fun loadBanner(placement: AdPlacement) {
            if (placement != AdPlacement.LibraryBanner) return
            adSdkInitializer.ensureInitialized()
            val activity = currentActivityHolder.getActivity() ?: run {
                setBannerState(placement, AdSlotUiState.Empty)
                return
            }
            setBannerState(placement, AdSlotUiState.Loading)
            withContext(Dispatchers.Main) {
                runCatching {
                    val adView = bannerViews.remove(placement)
                    adView?.destroy()
                    val newAdView = createBannerView(activity, placement)
                    newAdView.adListener =
                        object : AdListener() {
                            override fun onAdLoaded() {
                                bannerViews[placement] = newAdView
                                setBannerState(placement, AdSlotUiState.Ready(placement))
                                logBannerImpression(placement)
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                newAdView.destroy()
                                setBannerState(placement, AdSlotUiState.Empty)
                                logAdFailure(
                                    placement = placement,
                                    code = LoggingErrorCode.AD_LOAD_FAILED,
                                    message = "banner_load_failed code=${error.code}",
                                )
                            }
                        }
                    newAdView.loadAd(buildAdRequest())
                }.onFailure { error ->
                    setBannerState(placement, AdSlotUiState.Empty)
                    logAdFailure(
                        placement = placement,
                        code = LoggingErrorCode.AD_LOAD_FAILED,
                        message = "banner_load_exception",
                        throwable = error,
                    )
                }
            }
        }

        override suspend fun prefetchInterstitial(placement: AdPlacement) {
            if (placement != AdPlacement.SessionEndInterstitial) return
            if (interstitialAd != null && interstitialLoadedPlacement == placement) return
            adSdkInitializer.ensureInitialized()
            val activity = currentActivityHolder.getActivity() ?: return
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    InterstitialAd.load(
                        activity,
                        config.unitIdFor(placement),
                        buildAdRequest(),
                        object : InterstitialAdLoadCallback() {
                            override fun onAdLoaded(ad: InterstitialAd) {
                                interstitialAd = ad
                                interstitialLoadedPlacement = placement
                                if (continuation.isActive) {
                                    continuation.resume(Unit)
                                }
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                interstitialAd = null
                                interstitialLoadedPlacement = null
                                logAdFailure(
                                    placement = placement,
                                    code = LoggingErrorCode.AD_LOAD_FAILED,
                                    message = "interstitial_load_failed code=${error.code}",
                                )
                                if (continuation.isActive) {
                                    continuation.resume(Unit)
                                }
                            }
                        },
                    )
                }
            }
        }

        override suspend fun showInterstitial(placement: AdPlacement): AdShowResult {
            if (placement != AdPlacement.SessionEndInterstitial) return AdShowResult.Skipped
            val ad = interstitialAd
            val activity = currentActivityHolder.getActivity()
            if (ad == null || activity == null) return AdShowResult.NotReady
            return withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    ad.fullScreenContentCallback =
                        object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                clearInterstitial()
                                if (continuation.isActive) {
                                    continuation.resume(AdShowResult.Shown)
                                }
                            }

                            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                clearInterstitial()
                                logAdFailure(
                                    placement = placement,
                                    code = LoggingErrorCode.AD_SHOW_FAILED,
                                    message = "interstitial_show_failed code=${error.code}",
                                )
                                if (continuation.isActive) {
                                    continuation.resume(AdShowResult.NotReady)
                                }
                            }

                            override fun onAdShowedFullScreenContent() {
                                logInterstitialImpression(placement)
                            }
                        }
                    ad.show(activity)
                }
            }
        }

        override fun getBannerView(placement: AdPlacement): android.view.View? =
            bannerViews[placement]

        private fun createBannerView(
            activity: Activity,
            placement: AdPlacement,
        ): AdView =
            AdView(activity).apply {
                adUnitId = config.unitIdFor(placement)
                setAdSize(AdSize.BANNER)
            }

        private fun buildAdRequest(): AdRequest = AdRequest.Builder().build()

        private fun setBannerState(
            placement: AdPlacement,
            state: AdSlotUiState,
        ) {
            bannerStates.update { current -> current + (placement to state) }
        }

        private fun clearInterstitial() {
            interstitialAd = null
            interstitialLoadedPlacement = null
        }

        private fun logBannerImpression(placement: AdPlacement) {
            if (placement == AdPlacement.LibraryBanner) {
                adImpressionLogger.logImpression(
                    AdImpressionEvent(
                        placement = placement,
                        networkId = AdNetworkId.AdMob,
                    ),
                )
            }
        }

        private fun logInterstitialImpression(placement: AdPlacement) {
            adImpressionLogger.logImpression(
                AdImpressionEvent(
                    placement = placement,
                    networkId = AdNetworkId.AdMob,
                ),
            )
        }

        private fun logAdFailure(
            placement: AdPlacement,
            code: LoggingErrorCode,
            message: String,
            throwable: Throwable = IllegalStateException(message),
        ) {
            val attributes =
                LogAttributes.builder()
                    .placement(placement.name)
                    .network(AdNetworkId.AdMob.name)
                    .errorCode(code)
                    .feature(LogTag.MONETIZATION)
                    .build()
            appLogger.log(LogLevel.ERROR, LogTag.MONETIZATION, message, attributes)
            crashReporter.recordNonFatal(code, throwable, attributes)
        }
    }
