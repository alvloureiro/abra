package com.abra.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.abra.data.locale.AppLocaleDataStore
import com.abra.domain.locale.AppLocalePreferenceCodec
import com.abra.domain.model.AppLocalePreference
import com.abra.domain.repository.AppLocaleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreAppLocaleRepository
    @Inject
    constructor(
        @AppLocaleDataStore private val dataStore: DataStore<Preferences>,
    ) : AppLocaleRepository {
        override fun observePreference(): Flow<AppLocalePreference> =
            dataStore.data.map { preferences ->
                AppLocalePreferenceCodec.decode(preferences[APP_LOCALE_KEY])
            }

        override suspend fun setPreference(preference: AppLocalePreference) {
            dataStore.edit { preferences ->
                preferences[APP_LOCALE_KEY] = AppLocalePreferenceCodec.encode(preference)
            }
        }

        private companion object {
            val APP_LOCALE_KEY = stringPreferencesKey("app_locale")
        }
    }
