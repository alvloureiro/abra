package com.abra.domain.monetization.usecase

import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdSlotUiState
import com.abra.domain.monetization.repository.AdConsentFormGateway
import com.abra.domain.monetization.repository.AdConsentRepository
import com.abra.domain.monetization.repository.AdRepository
import com.abra.domain.model.AudioPlaybackState
import kotlinx.coroutines.flow.Flow

class ObserveAdConsentStateUseCase(
    private val adConsentRepository: AdConsentRepository,
) {
    operator fun invoke(): Flow<AdConsentState> = adConsentRepository.observeConsentState()
}

class RefreshAdConsentInfoUseCase(
    private val adConsentRepository: AdConsentRepository,
) {
    suspend operator fun invoke() {
        adConsentRepository.refreshConsentInfo()
    }
}

class RequestAdConsentUseCase(
    private val adConsentFormGateway: AdConsentFormGateway,
) {
    suspend operator fun invoke(): Boolean = adConsentFormGateway.showConsentFormIfRequired()
}

class ShowAdPrivacyOptionsUseCase(
    private val adConsentFormGateway: AdConsentFormGateway,
) {
    suspend operator fun invoke(): Boolean = adConsentFormGateway.showPrivacyOptionsForm()
}

class ObserveBannerAdUseCase(
    private val adRepository: AdRepository,
) {
    operator fun invoke(placement: AdPlacement): Flow<AdSlotUiState> =
        adRepository.observeBannerState(placement)
}

class LoadBannerAdUseCase(
    private val adRepository: AdRepository,
) {
    suspend operator fun invoke(placement: AdPlacement) {
        adRepository.loadBanner(placement)
    }
}

class ResolveLibraryBannerStateUseCase(
    private val canShowPlacement: CanShowPlacementUseCase,
) {
    operator fun invoke(
        consent: AdConsentState,
        playback: AudioPlaybackState,
        banner: AdSlotUiState,
    ): AdSlotUiState {
        val canShow =
            canShowPlacement(
                placement = AdPlacement.LibraryBanner,
                consent = consent,
                isOnListenTab = false,
                playback = playback,
            )
        return if (canShow) banner else AdSlotUiState.Hidden
    }
}
