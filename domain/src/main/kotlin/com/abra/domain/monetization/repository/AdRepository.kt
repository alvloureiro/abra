package com.abra.domain.monetization.repository

import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.AdShowResult
import com.abra.domain.monetization.model.AdSlotUiState
import kotlinx.coroutines.flow.Flow

interface AdRepository {
    fun observeBannerState(placement: AdPlacement): Flow<AdSlotUiState>

    suspend fun loadBanner(placement: AdPlacement)

    suspend fun prefetchInterstitial(placement: AdPlacement)

    suspend fun showInterstitial(placement: AdPlacement): AdShowResult
}
