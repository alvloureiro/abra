package com.abra.domain.monetization.usecase

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.policy.AdEligibilityPolicy

class CanShowPlacementUseCase {
    operator fun invoke(
        placement: AdPlacement,
        consent: AdConsentState,
        isOnListenTab: Boolean,
        playback: AudioPlaybackState,
    ): Boolean =
        AdEligibilityPolicy.canShowPlacement(
            placement = placement,
            consent = consent,
            isOnListenTab = isOnListenTab,
            playback = playback,
        )
}
