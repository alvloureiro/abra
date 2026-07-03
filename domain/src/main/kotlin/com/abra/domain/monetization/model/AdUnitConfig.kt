package com.abra.domain.monetization.model

data class AdUnitConfig(
    val appId: String,
    val libraryBannerUnitId: String,
    val sessionEndInterstitialUnitId: String,
    val useTestAds: Boolean,
) {
    fun unitIdFor(placement: AdPlacement): String =
        when (placement) {
            AdPlacement.LibraryBanner -> libraryBannerUnitId
            AdPlacement.SessionEndInterstitial -> sessionEndInterstitialUnitId
        }
}
