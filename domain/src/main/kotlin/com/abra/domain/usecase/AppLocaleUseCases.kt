package com.abra.domain.usecase

import com.abra.domain.locale.AppLocaleResolver
import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference
import com.abra.domain.repository.AppLocaleRepository
import kotlinx.coroutines.flow.Flow

class ObserveAppLocalePreferenceUseCase(
    private val appLocaleRepository: AppLocaleRepository,
) {
    operator fun invoke(): Flow<AppLocalePreference> = appLocaleRepository.observePreference()
}

class SetAppLocalePreferenceUseCase(
    private val appLocaleRepository: AppLocaleRepository,
) {
    suspend operator fun invoke(preference: AppLocalePreference) {
        appLocaleRepository.setPreference(preference)
    }
}

class ResolveEffectiveAppLocaleUseCase {
    operator fun invoke(
        preference: AppLocalePreference,
        systemLanguageTags: List<String>,
    ): AppLocale = AppLocaleResolver.resolve(preference, systemLanguageTags)
}
