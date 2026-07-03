package com.abra.domain.monetization.repository

import kotlinx.coroutines.flow.Flow

interface AdPreferencesRepository {
    fun observeHasCompletedFirstListenSession(): Flow<Boolean>

    suspend fun markFirstListenSessionComplete()
}
