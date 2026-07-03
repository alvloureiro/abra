package com.abra.domain.monetization.repository

interface AdConsentFormGateway {
    suspend fun showConsentFormIfRequired(): Boolean

    suspend fun showPrivacyOptionsForm(): Boolean
}
