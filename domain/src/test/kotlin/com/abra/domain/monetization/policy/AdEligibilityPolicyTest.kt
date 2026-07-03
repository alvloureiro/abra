package com.abra.domain.monetization.policy

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdEligibilityPolicyTest {
    private val consentGranted = AdConsentState.Obtained(canRequestPersonalizedAds = true)
    private val idlePlayback = AudioPlaybackState(status = PlaybackStatus.IDLE)

    @Test
    fun libraryBanner_allowedOnLibraryTab() {
        assertTrue(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.LibraryBanner,
                consent = consentGranted,
                isOnListenTab = false,
                playback = idlePlayback,
            ),
        )
    }

    @Test
    fun libraryBanner_blockedOnListenTab() {
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.LibraryBanner,
                consent = consentGranted,
                isOnListenTab = true,
                playback = idlePlayback,
            ),
        )
    }

    @Test
    fun libraryBanner_allowedWhilePausedPlaybackOnLibraryTab() {
        assertTrue(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.LibraryBanner,
                consent = consentGranted,
                isOnListenTab = false,
                playback = AudioPlaybackState(status = PlaybackStatus.PAUSED),
            ),
        )
    }

    @Test
    fun interstitial_blockedWhilePlaying() {
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consentGranted,
                isOnListenTab = false,
                playback = AudioPlaybackState(status = PlaybackStatus.PLAYING),
            ),
        )
    }

    @Test
    fun interstitial_blockedWhilePaused() {
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consentGranted,
                isOnListenTab = false,
                playback = AudioPlaybackState(status = PlaybackStatus.PAUSED),
            ),
        )
    }

    @Test
    fun interstitial_blockedWhileLoading() {
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consentGranted,
                isOnListenTab = false,
                playback = AudioPlaybackState(status = PlaybackStatus.LOADING),
            ),
        )
    }

    @Test
    fun interstitial_allowedWhenStoppedOnLibraryTab() {
        assertTrue(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consentGranted,
                isOnListenTab = false,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
            ),
        )
    }

    @Test
    fun interstitial_blockedOnListenTabEvenWhenStopped() {
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.SessionEndInterstitial,
                consent = consentGranted,
                isOnListenTab = true,
                playback = AudioPlaybackState(status = PlaybackStatus.STOPPED),
            ),
        )
    }

    @Test
    fun placements_blockedWhenConsentRequired() {
        val consent = AdConsentState.ConsentRequired
        assertFalse(
            AdEligibilityPolicy.canShowPlacement(
                placement = AdPlacement.LibraryBanner,
                consent = consent,
                isOnListenTab = false,
                playback = idlePlayback,
            ),
        )
    }
}
