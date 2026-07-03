package com.abra.data.monetization.admob

import android.app.Activity
import com.abra.data.monetization.AdSdkInitializer
import com.abra.data.monetization.BannerAdViewProvider
import com.abra.data.monetization.CurrentActivityHolder
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdShowResult
import com.abra.domain.monetization.model.AdSlotUiState
import com.abra.domain.monetization.model.AdUnitConfig
import com.abra.domain.monetization.repository.AdRepository
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

@Singleton
class AdMobAdRepository
    @Inject
    constructor(
        private val config: AdUnitConfig,
        private val adSdkInitializer: AdSdkInitializer,
        private val currentActivityHolder: CurrentActivityHolder,
    ) : AdRepository,
        BannerAdViewProvider {
        private val bannerStates = MutableStateFlow<Map<AdPlacement, AdSlotUiState>>(emptyMap())
        private val bannerViews = mutableMapOf<AdPlacement, AdView>()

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
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                newAdView.destroy()
                                setBannerState(placement, AdSlotUiState.Empty)
                            }
                        }
                    newAdView.loadAd(buildAdRequest())
                }.onFailure {
                    setBannerState(placement, AdSlotUiState.Empty)
                }
            }
        }

        override suspend fun prefetchInterstitial(placement: AdPlacement) = Unit

        override suspend fun showInterstitial(placement: AdPlacement): AdShowResult =
            AdShowResult.NotReady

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
    }
