package com.abra.monetization

import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdShowResult
import com.abra.domain.monetization.model.InterstitialEligibility
import com.abra.domain.monetization.model.ListeningSessionSnapshot
import com.abra.domain.monetization.policy.InterstitialCapPolicy
import com.abra.domain.monetization.usecase.EvaluateInterstitialEligibilityUseCase
import com.abra.domain.monetization.usecase.HasCompletedFirstListenSessionUseCase
import com.abra.domain.monetization.usecase.MarkFirstListenSessionCompleteUseCase
import com.abra.domain.monetization.usecase.ObserveAdConsentStateUseCase
import com.abra.domain.monetization.usecase.PrefetchInterstitialAdUseCase
import com.abra.domain.monetization.usecase.ShowInterstitialAdUseCase
import com.abra.domain.usecase.ObservePlaybackStateUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class AdInterstitialCoordinator
    @Inject
    constructor(
        private val observeAdConsentState: ObserveAdConsentStateUseCase,
        private val observePlaybackState: ObservePlaybackStateUseCase,
        private val evaluateInterstitialEligibility: EvaluateInterstitialEligibilityUseCase,
        private val hasCompletedFirstListenSession: HasCompletedFirstListenSessionUseCase,
        private val markFirstListenSessionComplete: MarkFirstListenSessionCompleteUseCase,
        private val prefetchInterstitialAd: PrefetchInterstitialAdUseCase,
        private val showInterstitialAd: ShowInterstitialAdUseCase,
        private val listeningSessionTracker: ListeningSessionTracker,
    ) {
        suspend fun onListenTabExit() {
            val session = listeningSessionTracker.consumeVisitSnapshot()
            val consent = observeAdConsentState().first()
            val playback = observePlaybackState().value
            val completedFirstSession = hasCompletedFirstListenSession()

            if (!completedFirstSession && sessionQualifiesForFirstSessionMark(session)) {
                markFirstListenSessionComplete()
                return
            }

            val interstitialShownThisVisit = listeningSessionTracker.hasShownInterstitialThisVisit()
            val eligibility =
                evaluateInterstitialEligibility(
                    consent = consent,
                    playback = playback,
                    session = session,
                    hasCompletedFirstListenSession = completedFirstSession,
                    interstitialShownThisVisit = interstitialShownThisVisit,
                )
            if (eligibility !is InterstitialEligibility.Eligible) {
                return
            }

            prefetchInterstitialAd()
            when (showInterstitialAd()) {
                AdShowResult.Shown -> {
                    listeningSessionTracker.markInterstitialShownThisVisit()
                }
                AdShowResult.Skipped,
                AdShowResult.NotReady,
                -> Unit
            }
        }

        private fun sessionQualifiesForFirstSessionMark(
            session: ListeningSessionSnapshot,
        ): Boolean = InterstitialCapPolicy.sessionQualifies(session)
    }
