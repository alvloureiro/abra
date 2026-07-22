package com.abra.domain.repository

import com.abra.domain.model.AppLocalePreference
import kotlinx.coroutines.flow.Flow

interface AppLocaleRepository {
    fun observePreference(): Flow<AppLocalePreference>

    suspend fun setPreference(preference: AppLocalePreference)
}
