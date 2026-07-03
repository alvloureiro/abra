package com.abra.domain.monetization.usecase

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdSlotUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class ResolveLibraryBannerStateUseCaseTest {
    private val useCase = ResolveLibraryBannerStateUseCase(CanShowPlacementUseCase())

    @Test
    fun returnsHiddenWhenConsentBlocksAds() {
        val result =
            useCase(
                consent = AdConsentState.ConsentRequired,
                playback = AudioPlaybackState(),
                banner = AdSlotUiState.Ready(AdPlacement.LibraryBanner),
            )
        assertEquals(AdSlotUiState.Hidden, result)
    }

    @Test
    fun returnsReadyBannerWhenEligible() {
        val ready = AdSlotUiState.Ready(AdPlacement.LibraryBanner)
        val result =
            useCase(
                consent = AdConsentState.Obtained(canRequestPersonalizedAds = true),
                playback = AudioPlaybackState(status = PlaybackStatus.PAUSED),
                banner = ready,
            )
        assertEquals(ready, result)
    }

    @Test
    fun passesThroughEmptyWhenEligible() {
        val result =
            useCase(
                consent = AdConsentState.NotRequired,
                playback = AudioPlaybackState(),
                banner = AdSlotUiState.Empty,
            )
        assertEquals(AdSlotUiState.Empty, result)
    }
}
