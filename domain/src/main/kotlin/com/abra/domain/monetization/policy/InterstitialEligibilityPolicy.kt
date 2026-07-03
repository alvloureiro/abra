package com.abra.domain.monetization.policy

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.InterstitialEligibility
import com.abra.domain.monetization.model.ListeningSessionSnapshot
import com.abra.domain.monetization.model.canRequestAds

object InterstitialEligibilityPolicy {
    fun evaluate(
        consent: AdConsentState,
        playback: AudioPlaybackState,
        session: ListeningSessionSnapshot,
        hasCompletedFirstListenSession: Boolean,
        interstitialShownThisVisit: Boolean,
    ): InterstitialEligibility {
        if (!consent.canRequestAds()) {
            return InterstitialEligibility.Ineligible(InterstitialEligibility.Ineligible.Reason.NoConsent)
        }
        if (playback.blocksInterstitialAds) {
            return InterstitialEligibility.Ineligible(
                InterstitialEligibility.Ineligible.Reason.PlaybackActive,
            )
        }
        if (!InterstitialCapPolicy.sessionQualifies(session)) {
            return InterstitialEligibility.Ineligible(InterstitialEligibility.Ineligible.Reason.TooShort)
        }
        if (!hasCompletedFirstListenSession) {
            return InterstitialEligibility.Ineligible(InterstitialEligibility.Ineligible.Reason.FirstSession)
        }
        if (!InterstitialCapPolicy.visitCapAllowsShow(interstitialShownThisVisit)) {
            return InterstitialEligibility.Ineligible(InterstitialEligibility.Ineligible.Reason.CapReached)
        }
        if (
            !AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consent,
                isOnListenTab = false,
                playback = playback,
            )
        ) {
            return InterstitialEligibility.Ineligible(
                InterstitialEligibility.Ineligible.Reason.PlaybackActive,
            )
        }
        return InterstitialEligibility.Eligible
    }
}
