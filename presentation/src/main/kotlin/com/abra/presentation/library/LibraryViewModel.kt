package com.abra.presentation.library

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import com.abra.domain.monetization.model.AdPlacement
import com.abra.domain.monetization.model.canRequestAds
import com.abra.domain.monetization.usecase.LoadBannerAdUseCase
import com.abra.domain.monetization.usecase.ObserveAdConsentStateUseCase
import com.abra.domain.monetization.usecase.ObserveBannerAdUseCase
import com.abra.domain.monetization.usecase.ResolveLibraryBannerStateUseCase
import com.abra.domain.usecase.GetEbooksUseCase
import com.abra.domain.usecase.ImportEbookUseCase
import com.abra.domain.usecase.ObservePlaybackStateUseCase
import com.abra.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LibraryViewModel
    @Inject
    constructor(
        @ApplicationContext private val appContext: Context,
        private val getEbooks: GetEbooksUseCase,
        private val importEbook: ImportEbookUseCase,
        private val observeAdConsentState: ObserveAdConsentStateUseCase,
        private val observeBannerAd: ObserveBannerAdUseCase,
        private val loadBannerAd: LoadBannerAdUseCase,
        private val resolveLibraryBannerState: ResolveLibraryBannerStateUseCase,
        private val observePlaybackState: ObservePlaybackStateUseCase,
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LibraryUiState())
        val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

        init {
            observeLibrary()
            observeBannerPlacement()
        }

        private fun observeLibrary() {
            viewModelScope.launch {
                getEbooks()
                    .catch { error ->
                        appLogger.log(
                            LogLevel.ERROR,
                            LogTag.IMPORT,
                            "library_load_failed",
                            LogAttributes.builder().feature(LogTag.IMPORT).build(),
                        )
                        crashReporter.recordNonFatal(
                            LoggingErrorCode.IMPORT_EXTRACTION_FAILED,
                            error,
                            LogAttributes.builder().feature(LogTag.IMPORT).build(),
                        )
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage =
                                    error.message
                                        ?: appContext.getString(R.string.library_error_load),
                            )
                        }
                    }.collect { ebooks ->
                        _uiState.update {
                            it.copy(
                                ebooks = ebooks,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }
            }
        }

        private fun observeBannerPlacement() {
            viewModelScope.launch {
                combine(
                    observeAdConsentState(),
                    observeBannerAd(AdPlacement.LibraryBanner),
                    observePlaybackState(),
                ) { consent, banner, playback ->
                    resolveLibraryBannerState(
                        consent = consent,
                        playback = playback,
                        banner = banner,
                    )
                }.distinctUntilChanged()
                    .collect { bannerState ->
                        _uiState.update { it.copy(bannerAdState = bannerState) }
                    }
            }

            viewModelScope.launch {
                observeAdConsentState()
                    .distinctUntilChanged()
                    .collect { consent ->
                        if (consent.canRequestAds()) {
                            loadBannerAd(AdPlacement.LibraryBanner)
                        }
                    }
            }
        }

        fun importPdf(sourceUri: String) {
            viewModelScope.launch {
                _uiState.update { it.copy(isImporting = true, errorMessage = null) }
                runCatching { importEbook(sourceUri) }
                    .onFailure { error ->
                        appLogger.log(
                            LogLevel.ERROR,
                            LogTag.IMPORT,
                            "import_viewmodel_failed",
                            LogAttributes.builder().feature(LogTag.IMPORT).build(),
                        )
                        crashReporter.recordNonFatal(
                            LoggingErrorCode.IMPORT_EXTRACTION_FAILED,
                            error,
                            LogAttributes.builder().feature(LogTag.IMPORT).build(),
                        )
                        _uiState.update {
                            it.copy(
                                errorMessage =
                                    error.message
                                        ?: appContext.getString(R.string.library_error_import),
                            )
                        }
                    }
                _uiState.update { it.copy(isImporting = false) }
            }
        }
    }
