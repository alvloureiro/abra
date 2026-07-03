package com.abra.domain.monetization.policy

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.InterstitialEligibility
import com.abra.domain.monetization.model.ListeningSessionSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterstitialEligibilityPolicyTest {
    private val consent = AdConsentState.Obtained(canRequestPersonalizedAds = true)
    private val qualifyingSession =
        ListeningSessionSnapshot(segmentsPlayed = 2, listenDurationMs = 60_000L)

    @Test
    fun eligibleWhenStoppedAfterQualifyingSession() {
        val result =
            InterstitialEligibilityPolicy.evaluate(
                consent = consent,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
                session = qualifyingSession,
                hasCompletedFirstListenSession = true,
                interstitialShownThisVisit = false,
            )
        assertEquals(InterstitialEligibility.Eligible, result)
    }

    @Test
    fun ineligibleWhenPlaybackPaused() {
        val result =
            InterstitialEligibilityPolicy.evaluate(
                consent = consent,
                playback = AudioPlaybackState(status = PlaybackStatus.PAUSED),
                session = qualifyingSession,
                hasCompletedFirstListenSession = true,
                interstitialShownThisVisit = false,
            )
        assertTrue(result is InterstitialEligibility.Ineligible)
        assertEquals(
            InterstitialEligibility.Ineligible.Reason.PlaybackActive,
            (result as InterstitialEligibility.Ineligible).reason,
        )
    }

    @Test
    fun ineligibleOnFirstListenSession() {
        val result =
            InterstitialEligibilityPolicy.evaluate(
                consent = consent,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
                session = qualifyingSession,
                hasCompletedFirstListenSession = false,
                interstitialShownThisVisit = false,
            )
        assertEquals(
            InterstitialEligibility.Ineligible.Reason.FirstSession,
            (result as InterstitialEligibility.Ineligible).reason,
        )
    }

    @Test
    fun ineligibleWhenCapReached() {
        val result =
            InterstitialEligibilityPolicy.evaluate(
                consent = consent,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
                session = qualifyingSession,
                hasCompletedFirstListenSession = true,
                interstitialShownThisVisit = true,
            )
        assertEquals(
            InterstitialEligibility.Ineligible.Reason.CapReached,
            (result as InterstitialEligibility.Ineligible).reason,
        )
    }

    @Test
    fun ineligibleWhenSessionTooShort() {
        val result =
            InterstitialEligibilityPolicy.evaluate(
                consent = consent,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
                session = ListeningSessionSnapshot(segmentsPlayed = 0, listenDurationMs = 1_000L),
                hasCompletedFirstListenSession = true,
                interstitialShownThisVisit = false,
            )
        assertEquals(
            InterstitialEligibility.Ineligible.Reason.TooShort,
            (result as InterstitialEligibility.Ineligible).reason,
        )
    }
}
