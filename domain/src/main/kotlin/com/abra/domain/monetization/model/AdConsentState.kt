package com.abra.domain.monetization.model

sealed interface AdConsentState {
    data object NotRequired : AdConsentState

    data object ConsentRequired : AdConsentState

    data class Obtained(
        val canRequestPersonalizedAds: Boolean,
    ) : AdConsentState

    data object Denied : AdConsentState
}

fun AdConsentState.canRequestAds(): Boolean =
    when (this) {
        is AdConsentState.ConsentRequired -> false
        is AdConsentState.NotRequired,
        is AdConsentState.Obtained,
        is AdConsentState.Denied,
        -> true
    }
