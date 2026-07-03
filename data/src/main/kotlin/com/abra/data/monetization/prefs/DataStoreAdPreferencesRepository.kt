package com.abra.data.monetization.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.abra.data.monetization.di.AdPreferencesDataStore
import com.abra.domain.monetization.repository.AdPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreAdPreferencesRepository
    @Inject
    constructor(
        @AdPreferencesDataStore private val dataStore: DataStore<Preferences>,
    ) : AdPreferencesRepository {
        override fun observeHasCompletedFirstListenSession(): Flow<Boolean> =
            dataStore.data.map { preferences ->
                preferences[FIRST_LISTEN_SESSION_KEY] ?: false
            }

        override suspend fun markFirstListenSessionComplete() {
            dataStore.edit { preferences ->
                preferences[FIRST_LISTEN_SESSION_KEY] = true
            }
        }

        private companion object {
            val FIRST_LISTEN_SESSION_KEY =
                booleanPreferencesKey("has_completed_first_listen_session")
        }
    }
