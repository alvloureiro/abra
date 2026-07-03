package com.abra.domain.monetization.usecase

import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdSlotUiState
import com.abra.domain.monetization.model.InterstitialEligibility
import com.abra.domain.monetization.model.ListeningSessionSnapshot
import com.abra.domain.monetization.policy.InterstitialEligibilityPolicy
import com.abra.domain.monetization.repository.AdConsentFormGateway
import com.abra.domain.monetization.repository.AdConsentRepository
import com.abra.domain.monetization.repository.AdPreferencesRepository
import com.abra.domain.monetization.repository.AdRepository
import com.abra.domain.model.AudioPlaybackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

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

class EvaluateInterstitialEligibilityUseCase {
    operator fun invoke(
        consent: AdConsentState,
        playback: AudioPlaybackState,
        session: ListeningSessionSnapshot,
        hasCompletedFirstListenSession: Boolean,
        interstitialShownThisVisit: Boolean,
    ): InterstitialEligibility =
        InterstitialEligibilityPolicy.evaluate(
            consent = consent,
            playback = playback,
            session = session,
            hasCompletedFirstListenSession = hasCompletedFirstListenSession,
            interstitialShownThisVisit = interstitialShownThisVisit,
        )
}

class MarkFirstListenSessionCompleteUseCase(
    private val adPreferencesRepository: AdPreferencesRepository,
) {
    suspend operator fun invoke() {
        adPreferencesRepository.markFirstListenSessionComplete()
    }
}

class ObserveFirstListenSessionCompleteUseCase(
    private val adPreferencesRepository: AdPreferencesRepository,
) {
    operator fun invoke(): Flow<Boolean> =
        adPreferencesRepository.observeHasCompletedFirstListenSession()
}

class PrefetchInterstitialAdUseCase(
    private val adRepository: AdRepository,
) {
    suspend operator fun invoke(placement: AdPlacement = AdPlacement.SessionEndInterstitial) {
        adRepository.prefetchInterstitial(placement)
    }
}

class ShowInterstitialAdUseCase(
    private val adRepository: AdRepository,
) {
    suspend operator fun invoke(placement: AdPlacement = AdPlacement.SessionEndInterstitial) =
        adRepository.showInterstitial(placement)
}

class HasCompletedFirstListenSessionUseCase(
    private val adPreferencesRepository: AdPreferencesRepository,
) {
    suspend operator fun invoke(): Boolean =
        adPreferencesRepository.observeHasCompletedFirstListenSession().first()
}
