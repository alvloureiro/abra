package com.abra.domain.monetization.model

sealed interface InterstitialEligibility {
    data object Eligible : InterstitialEligibility

    data class Ineligible(
        val reason: Reason,
    ) : InterstitialEligibility {
        enum class Reason {
            PlaybackActive,
            FirstSession,
            CapReached,
            NoConsent,
            TooShort,
        }
    }
}
