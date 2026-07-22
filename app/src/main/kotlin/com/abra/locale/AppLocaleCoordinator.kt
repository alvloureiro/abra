package com.abra.locale

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.abra.domain.model.AppLocalePreference
import com.abra.domain.usecase.ObserveAppLocalePreferenceUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Applies persisted UI locale preference via AppCompat per-app languages.
 * Follow-system uses an empty locale list; explicit uses the product BCP-47 tag.
 */
@Singleton
class AppLocaleCoordinator
    @Inject
    constructor(
        private val observeAppLocalePreference: ObserveAppLocalePreferenceUseCase,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        fun start() {
            scope.launch {
                observeAppLocalePreference()
                    .distinctUntilChanged()
                    .collect { preference -> applyPreference(preference) }
            }
        }

        private fun applyPreference(preference: AppLocalePreference) {
            val locales =
                when (preference) {
                    AppLocalePreference.FollowSystem -> LocaleListCompat.getEmptyLocaleList()
                    is AppLocalePreference.Explicit ->
                        LocaleListCompat.forLanguageTags(preference.locale.tag)
                }
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }
