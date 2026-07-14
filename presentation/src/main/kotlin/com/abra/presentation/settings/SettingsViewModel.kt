package com.abra.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import com.abra.domain.model.LanguageOption
import com.abra.domain.model.VoiceProfile
import com.abra.domain.monetization.usecase.ShowAdPrivacyOptionsUseCase
import com.abra.domain.usecase.GetAvailableVoicesUseCase
import com.abra.domain.usecase.ObserveVoiceSettingsUseCase
import com.abra.domain.usecase.UpdateVoiceIdUseCase
import com.abra.domain.usecase.UpdateVoiceLanguageUseCase
import com.abra.domain.usecase.UpdateVoiceProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
        private val observeVoiceSettings: ObserveVoiceSettingsUseCase,
        private val updateVoiceLanguage: UpdateVoiceLanguageUseCase,
        private val updateVoiceProfile: UpdateVoiceProfileUseCase,
        private val updateVoiceId: UpdateVoiceIdUseCase,
        private val getAvailableVoices: GetAvailableVoicesUseCase,
        private val showAdPrivacyOptions: ShowAdPrivacyOptionsUseCase,
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsUiState())
        val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

        init {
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
                                    errorMessage = error.message ?: "Unable to load voices.",
                                )
                            }
                        }
                }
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
    }
