package com.abra.domain.monetization.policy

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.canRequestAds

object AdEligibilityPolicy {
    fun canShowPlacement(
        placement: AdPlacement,
        consent: AdConsentState,
        isOnListenTab: Boolean,
        playback: AudioPlaybackState,
    ): Boolean {
        if (!consent.canRequestAds()) return false
        if (isOnListenTab) return false
        return when (placement) {
            AdPlacement.LibraryBanner -> true
            AdPlacement.SessionEndInterstitial -> !playback.blocksInterstitialAds
        }
    }
}
