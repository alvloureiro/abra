package com.abra.domain.monetization.policy

import com.abra.domain.monetization.model.ListeningSessionSnapshot

object InterstitialCapPolicy {
    const val MIN_LISTEN_DURATION_MS: Long = 30_000L

    fun sessionQualifies(snapshot: ListeningSessionSnapshot): Boolean =
        snapshot.qualifiesForInterstitial(MIN_LISTEN_DURATION_MS)

    fun visitCapAllowsShow(interstitialShownThisVisit: Boolean): Boolean =
        !interstitialShownThisVisit
}
