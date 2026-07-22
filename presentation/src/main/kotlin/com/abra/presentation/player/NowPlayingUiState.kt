package com.abra.presentation.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.presentation.R

data class NowPlayingUiState(
    val playbackState: AudioPlaybackState = AudioPlaybackState(),
    val ebookTitle: String? = null,
) {
    val progress: Float
        get() {
            val total = playbackState.totalSegments
            if (total <= 0) return 0f
            if (playbackState.status == PlaybackStatus.COMPLETED) return 1f
            val index = playbackState.segmentIndex.coerceIn(0, total - 1)
            return ((index + 1).toFloat() / total).coerceIn(0f, 1f)
        }
}

@Composable
fun NowPlayingUiState.segmentLabel(): String {
    val total = playbackState.totalSegments
    if (total <= 0) return stringResource(R.string.mini_player_listening)
    val segment = playbackState.segmentIndex.coerceIn(0, total - 1)
    return stringResource(R.string.mini_player_segment, segment + 1, total)
}

fun AudioPlaybackState.shouldShowMiniPlayer(): Boolean =
    status == PlaybackStatus.PLAYING ||
        status == PlaybackStatus.PAUSED ||
        status == PlaybackStatus.LOADING

fun shouldShowMiniPlayerBar(
    playbackState: AudioPlaybackState,
    onListenTab: Boolean,
    selectedEbookId: String?,
): Boolean {
    if (!playbackState.shouldShowMiniPlayer()) return false
    val onFullPlayerForActiveBook =
        onListenTab && selectedEbookId == playbackState.ebookId
    return !onFullPlayerForActiveBook
}
