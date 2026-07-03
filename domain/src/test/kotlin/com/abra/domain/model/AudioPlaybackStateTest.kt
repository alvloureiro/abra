package com.abra.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioPlaybackStateTest {
    @Test
    fun isActive_trueForPlayingAndPaused() {
        assertTrue(AudioPlaybackState(status = PlaybackStatus.PLAYING).isActive)
        assertTrue(AudioPlaybackState(status = PlaybackStatus.PAUSED).isActive)
    }

    @Test
    fun isActive_falseForLoading() {
        assertFalse(AudioPlaybackState(status = PlaybackStatus.LOADING).isActive)
    }

    @Test
    fun blocksInterstitialAds_includesLoadingPlayingPaused() {
        assertTrue(AudioPlaybackState(status = PlaybackStatus.LOADING).blocksInterstitialAds)
        assertTrue(AudioPlaybackState(status = PlaybackStatus.PLAYING).blocksInterstitialAds)
        assertTrue(AudioPlaybackState(status = PlaybackStatus.PAUSED).blocksInterstitialAds)
    }

    @Test
    fun blocksInterstitialAds_falseForStoppedAndIdle() {
        assertFalse(AudioPlaybackState(status = PlaybackStatus.STOPPED).blocksInterstitialAds)
        assertFalse(AudioPlaybackState(status = PlaybackStatus.IDLE).blocksInterstitialAds)
        assertFalse(AudioPlaybackState(status = PlaybackStatus.COMPLETED).blocksInterstitialAds)
    }
}
