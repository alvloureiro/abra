package com.abra.domain.monetization.repository

import com.abra.domain.monetization.model.AdConsentState
import kotlinx.coroutines.flow.Flow

interface AdConsentRepository {
    fun observeConsentState(): Flow<AdConsentState>

    suspend fun refreshConsentInfo()
}
