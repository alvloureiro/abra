package com.abra.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import com.abra.domain.model.AppLocalePreference
import com.abra.domain.model.LanguageOption
import com.abra.domain.model.VoiceProfile
import com.abra.domain.monetization.usecase.ShowAdPrivacyOptionsUseCase
import com.abra.domain.usecase.GetAvailableVoicesUseCase
import com.abra.domain.usecase.ObserveAppLocalePreferenceUseCase
import com.abra.domain.usecase.ObserveVoiceSettingsUseCase
import com.abra.domain.usecase.SetAppLocalePreferenceUseCase
import com.abra.domain.usecase.UpdateVoiceIdUseCase
import com.abra.domain.usecase.UpdateVoiceLanguageUseCase
import com.abra.domain.usecase.UpdateVoiceProfileUseCase
import com.abra.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        @ApplicationContext private val appContext: Context,
        private val observeVoiceSettings: ObserveVoiceSettingsUseCase,
        private val updateVoiceLanguage: UpdateVoiceLanguageUseCase,
        private val updateVoiceProfile: UpdateVoiceProfileUseCase,
        private val updateVoiceId: UpdateVoiceIdUseCase,
        private val getAvailableVoices: GetAvailableVoicesUseCase,
        private val observeAppLocalePreference: ObserveAppLocalePreferenceUseCase,
        private val setAppLocalePreference: SetAppLocalePreferenceUseCase,
        private val showAdPrivacyOptions: ShowAdPrivacyOptionsUseCase,
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsUiState())
        val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
        private var versionTapCount = 0

        init {
            viewModelScope.launch {
                observeAppLocalePreference().collectLatest { preference ->
                    _uiState.update { it.copy(appLocalePreference = preference) }
                }
            }
            viewModelScope.launch {
                observeVoiceSettings().collectLatest { settings ->
                    _uiState.update {
                        it.copy(settings = settings, isLoadingVoices = true, errorMessage = null)
                    }
                    runCatching { getAvailableVoices(settings.language) }
                        .onSuccess { voices ->
                            _uiState.update {
                                it.copy(
                                    availableVoices = voices,
                                    isLoadingVoices = false,
                                    errorMessage = null,
                                )
                            }
                        }.onFailure { error ->
                            val attributes =
                                LogAttributes.builder()
                                    .languageCode(settings.language.tag)
                                    .feature(LogTag.VOICE)
                                    .build()
                            appLogger.log(
                                LogLevel.ERROR,
                                LogTag.VOICE,
                                "voices_load_failed",
                                attributes,
                            )
                            crashReporter.recordNonFatal(
                                LoggingErrorCode.VOICES_LOAD_FAILED,
                                error,
                                attributes,
                            )
                            _uiState.update {
                                it.copy(
                                    availableVoices = emptyList(),
                                    isLoadingVoices = false,
                                    errorMessage =
                                        error.message
                                            ?: appContext.getString(
                                                R.string.settings_error_load_voices,
                                            ),
                                )
                            }
                        }
                }
            }
        }

        /**
         * Persists UI locale preference. [com.abra.locale.AppLocaleCoordinator] applies
         * AppCompat locales (activity recreate expected; no mixed-language frame).
         */
        fun selectAppLocalePreference(preference: AppLocalePreference) {
            viewModelScope.launch {
                setAppLocalePreference(preference)
            }
        }

        fun selectLanguage(language: LanguageOption) {
            viewModelScope.launch {
                updateVoiceLanguage(language)
            }
        }

        fun selectVoiceProfile(profile: VoiceProfile) {
            crashReporter.logBreadcrumb(
                "voice_profile_changed",
                LogAttributes.builder()
                    .voiceProfile(profile.name)
                    .feature(LogTag.VOICE)
                    .build(),
            )
            viewModelScope.launch {
                updateVoiceProfile(profile)
            }
        }

        fun selectVoice(voiceId: String?) {
            viewModelScope.launch {
                updateVoiceId(voiceId)
            }
        }

        fun manageAdConsent() {
            viewModelScope.launch {
                showAdPrivacyOptions()
            }
        }

        fun onVersionLabelTapped() {
            versionTapCount += 1
            if (versionTapCount < VERSION_TAPS_TO_UNLOCK) return
            versionTapCount = 0
            _uiState.update {
                it.copy(
                    crashlyticsValidationUnlocked = true,
                    validationMessage = null,
                )
            }
            crashReporter.logBreadcrumb(
                "crashlytics_validation_unlocked",
                LogAttributes.builder().feature(LogTag.APP).build(),
            )
        }

        fun forceTestNonFatal() {
            val attributes =
                LogAttributes.builder()
                    .feature(LogTag.APP)
                    .errorCode(LoggingErrorCode.VALIDATION_TEST)
                    .build()
            crashReporter.logBreadcrumb("validation_test_non_fatal", attributes)
            crashReporter.recordNonFatal(
                LoggingErrorCode.VALIDATION_TEST,
                Exception("US-18 Crashlytics validation non-fatal"),
                attributes,
            )
            _uiState.update {
                it.copy(
                    validationMessage =
                        appContext.getString(R.string.settings_test_non_fatal_sent),
                )
            }
        }

        /**
         * Throws on the main thread so Crashlytics captures an uncaught fatal for US-18.
         * Call only from the unlocked validation UI.
         */
        fun forceTestCrash(): Nothing {
            crashReporter.logBreadcrumb(
                "validation_test_crash",
                LogAttributes.builder().feature(LogTag.APP).build(),
            )
            throw CrashlyticsValidationCrash()
        }

        private companion object {
            const val VERSION_TAPS_TO_UNLOCK = 7
        }

        private class CrashlyticsValidationCrash :
            Exception("US-18 Crashlytics validation crash")
    }
