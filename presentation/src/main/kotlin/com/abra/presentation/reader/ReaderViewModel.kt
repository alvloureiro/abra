package com.abra.presentation.reader

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.usecase.ReaderPlaybackUseCases
import com.abra.domain.usecase.ReaderProgressUseCases
import com.abra.domain.usecase.ReaderQueryUseCases
import com.abra.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReaderViewModel
    @Inject
    constructor(
        @ApplicationContext private val appContext: Context,
        private val queryUseCases: ReaderQueryUseCases,
        private val playbackUseCases: ReaderPlaybackUseCases,
        private val progressUseCases: ReaderProgressUseCases,
    ) : ViewModel() {
        private val selectedEbookId = MutableStateFlow<String?>(null)
        private val _uiState = MutableStateFlow(ReaderUiState())
        val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                selectedEbookId
                    .filterNotNull()
                    .distinctUntilChanged()
                    .flatMapLatest { ebookId ->
                        combine(
                            queryUseCases.getEbook(ebookId),
                            queryUseCases.getEbookText(ebookId),
                            progressUseCases.observeProgress(ebookId),
                            queryUseCases.observeVoiceSettings(),
                            playbackUseCases.observePlaybackState(),
                        ) { ebook, segments, progress, settings, playback ->
                            ReaderUiState(
                                ebook = ebook,
                                segments = segments,
                                progress = progress,
                                voiceSettings = settings,
                                playbackState = playback,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }.collect { state ->
                        _uiState.value = state
                        progressUseCases.persistPlaybackProgress(state.playbackState)
                    }
            }
        }

        fun openEbook(ebookId: String) {
            val alreadyLoaded =
                !shouldSetLoadingWhenOpeningEbook(
                    currentSelectedEbookId = selectedEbookId.value,
                    loadedEbookId = _uiState.value.ebook?.id,
                    ebookId = ebookId,
                )
            selectedEbookId.value = ebookId
            if (!alreadyLoaded) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }
        }

        fun play() {
            val state = uiState.value
            val ebook = state.ebook ?: return
            if (state.segments.isEmpty()) {
                _uiState.update {
                    it.copy(errorMessage = appContext.getString(R.string.reader_error_no_text))
                }
                return
            }

            viewModelScope.launch {
                playbackUseCases.startListening(
                    ebookId = ebook.id,
                    segments = state.segments,
                    startSegmentIndex = state.startSegmentIndex(),
                    settings = state.voiceSettings,
                )
            }
        }

        fun pause() {
            playbackUseCases.pauseListening()
        }

        fun resume() {
            playbackUseCases.resumeListening()
        }

        fun stop() {
            playbackUseCases.stopListening()
        }

        fun skipBackward() {
            skipBy(delta = -1)
        }

        fun skipForward() {
            skipBy(delta = 1)
        }

        private fun skipBy(delta: Int) {
            val state = uiState.value
            if (state.segments.isEmpty()) return
            val currentIndex =
                state.playbackState.segmentIndex
                    .takeIf { state.playbackState.ebookId == state.ebook?.id }
                    ?: state.progress?.segmentIndex
                    ?: 0
            val targetIndex =
                (currentIndex + delta).coerceIn(
                    minimumValue = 0,
                    maximumValue = state.segments.lastIndex,
                )
            playbackUseCases.skipListening(targetIndex)
        }

        private fun ReaderUiState.startSegmentIndex(): Int {
            val activePlaybackIndex =
                playbackState.segmentIndex.takeIf {
                    playbackState.ebookId == ebook?.id &&
                        playbackState.status != PlaybackStatus.COMPLETED
                }
            val savedProgressIndex = progress?.takeUnless { it.completed }?.segmentIndex
            return (activePlaybackIndex ?: savedProgressIndex ?: 0).coerceIn(0, segments.lastIndex)
        }
    }
