package com.abra.domain.monetization.policy

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.InterstitialEligibility
import com.abra.domain.monetization.model.InterstitialEligibility.Ineligible.Reason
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
        val reason =
            ineligibleReason(
                consent = consent,
                playback = playback,
                session = session,
                hasCompletedFirstListenSession = hasCompletedFirstListenSession,
                interstitialShownThisVisit = interstitialShownThisVisit,
            )
        return reason?.let { InterstitialEligibility.Ineligible(it) }
            ?: InterstitialEligibility.Eligible
    }

    private fun ineligibleReason(
        consent: AdConsentState,
        playback: AudioPlaybackState,
        session: ListeningSessionSnapshot,
        hasCompletedFirstListenSession: Boolean,
        interstitialShownThisVisit: Boolean,
    ): Reason? =
        when {
            !consent.canRequestAds() -> Reason.NoConsent
            playback.blocksInterstitialAds -> Reason.PlaybackActive
            !InterstitialCapPolicy.sessionQualifies(session) -> Reason.TooShort
            !hasCompletedFirstListenSession -> Reason.FirstSession
            !InterstitialCapPolicy.visitCapAllowsShow(interstitialShownThisVisit) ->
                Reason.CapReached
            !AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consent,
                isOnListenTab = false,
                playback = playback,
            ) -> Reason.PlaybackActive
            else -> null
        }
}
