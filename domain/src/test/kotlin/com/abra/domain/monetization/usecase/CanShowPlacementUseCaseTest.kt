package com.abra.domain.monetization.usecase

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import org.junit.Assert.assertFalse
import org.junit.Test

class CanShowPlacementUseCaseTest {
    private val useCase = CanShowPlacementUseCase()

    @Test
    fun invoke_delegatesToAdEligibilityPolicy() {
        assertFalse(
            useCase(
                placement = AdPlacement.LibraryBanner,
                consent = AdConsentState.Obtained(canRequestPersonalizedAds = true),
                isOnListenTab = true,
                playback = AudioPlaybackState(status = PlaybackStatus.IDLE),
            ),
        )
    }
}
