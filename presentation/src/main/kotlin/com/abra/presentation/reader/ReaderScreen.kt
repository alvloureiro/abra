package com.abra.presentation.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abra.domain.model.PlaybackStatus
import com.abra.presentation.R

@Composable
fun ReaderRoute(
    ebookId: String?,
    modifier: Modifier = Modifier,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(ebookId) {
        if (ebookId != null) viewModel.openEbook(ebookId)
    }

    ReaderScreen(
        ebookId = ebookId,
        state = state,
        actions =
            ReaderActions(
                onPlay = viewModel::play,
                onPause = viewModel::pause,
                onResume = viewModel::resume,
                onStop = viewModel::stop,
                onSkipBackward = viewModel::skipBackward,
                onSkipForward = viewModel::skipForward,
            ),
        modifier = modifier,
    )
}

@Composable
private fun ReaderScreen(
    ebookId: String?,
    state: ReaderUiState,
    actions: ReaderActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = stringResource(R.string.reader_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        ReaderContent(
            ebookId = ebookId,
            state = state,
            actions = actions,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ReaderContent(
    ebookId: String?,
    state: ReaderUiState,
    actions: ReaderActions,
    modifier: Modifier = Modifier,
) {
    if (ebookId == null) {
        EmptyReader(modifier = modifier)
        return
    }

    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val ebook = state.ebook
    if (ebook == null) {
        Text(
            text = stringResource(R.string.reader_ebook_not_found),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ReaderSummary(
            title = ebook.metadata.title,
            segmentCount = state.segments.size,
        )

        ReaderProgress(state = state)

        state.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
            )
        }

        PlaybackControls(
            status = state.playbackState.status,
            canPlay = state.segments.isNotEmpty(),
            actions = actions,
        )
    }
}

@Composable
private fun ReaderSummary(
    title: String,
    segmentCount: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text =
                pluralStringResource(
                    R.plurals.reader_segment_count,
                    segmentCount,
                    segmentCount,
                ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReaderProgress(state: ReaderUiState) {
    val progress = state.playbackProgress()
    val progressCd = stringResource(R.string.reader_progress_cd)
    LinearProgressIndicator(
        progress = { progress },
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { contentDescription = progressCd },
    )
    Text(
        text = state.progressLabel(),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun EmptyReader(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.reader_empty_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.reader_empty_body),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PlaybackControls(
    status: PlaybackStatus,
    canPlay: Boolean,
    actions: ReaderActions,
) {
    val skipBackwardCd = stringResource(R.string.playback_skip_backward_cd)
    val pauseCd = stringResource(R.string.playback_pause_cd)
    val resumeCd = stringResource(R.string.playback_resume_cd)
    val loadingCd = stringResource(R.string.playback_loading_cd)
    val startCd = stringResource(R.string.playback_start_cd)
    val stopCd = stringResource(R.string.playback_stop_cd)
    val skipForwardCd = stringResource(R.string.playback_skip_forward_cd)

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = actions.onSkipBackward,
            enabled = canPlay,
            modifier = Modifier.semantics { contentDescription = skipBackwardCd },
        ) {
            Text(stringResource(R.string.playback_back))
        }

        when (status) {
            PlaybackStatus.PLAYING ->
                Button(
                    onClick = actions.onPause,
                    modifier = Modifier.semantics { contentDescription = pauseCd },
                ) {
                    Text(stringResource(R.string.playback_pause))
                }

            PlaybackStatus.PAUSED ->
                Button(
                    onClick = actions.onResume,
                    modifier = Modifier.semantics { contentDescription = resumeCd },
                ) {
                    Text(stringResource(R.string.playback_resume))
                }

            PlaybackStatus.LOADING ->
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.semantics { contentDescription = loadingCd },
                ) {
                    Text(stringResource(R.string.playback_loading))
                }

            else ->
                Button(
                    onClick = actions.onPlay,
                    enabled = canPlay,
                    modifier = Modifier.semantics { contentDescription = startCd },
                ) {
                    Text(stringResource(R.string.playback_play))
                }
        }

        OutlinedButton(
            onClick = actions.onStop,
            enabled = canPlay && status != PlaybackStatus.IDLE,
            modifier = Modifier.semantics { contentDescription = stopCd },
        ) {
            Text(stringResource(R.string.playback_stop))
        }

        OutlinedButton(
            onClick = actions.onSkipForward,
            enabled = canPlay,
            modifier = Modifier.semantics { contentDescription = skipForwardCd },
        ) {
            Text(stringResource(R.string.playback_next))
        }
    }
}

private data class ReaderActions(
    val onPlay: () -> Unit,
    val onPause: () -> Unit,
    val onResume: () -> Unit,
    val onStop: () -> Unit,
    val onSkipBackward: () -> Unit,
    val onSkipForward: () -> Unit,
)

private fun ReaderUiState.playbackProgress(): Float {
    val total = playbackState.totalSegments.takeIf { it > 0 } ?: segments.size
    if (total <= 0) return 0f
    if (playbackState.status == PlaybackStatus.COMPLETED) return 1f
    val index =
        if (playbackState.ebookId == ebook?.id) {
            playbackState.segmentIndex
        } else {
            progress?.segmentIndex ?: 0
        }
    return ((index + 1).toFloat() / total).coerceIn(0f, 1f)
}

@Composable
private fun ReaderUiState.progressLabel(): String {
    if (segments.isEmpty()) return stringResource(R.string.reader_no_extracted_text)
    val segment =
        if (playbackState.ebookId == ebook?.id) {
            playbackState.segmentIndex
        } else {
            progress?.segmentIndex ?: 0
        }.coerceIn(0, segments.lastIndex)
    val segmentNumber = segment + 1
    val total = segments.size
    return when (playbackState.status) {
        PlaybackStatus.PLAYING ->
            stringResource(R.string.reader_playing_segment, segmentNumber, total)
        PlaybackStatus.PAUSED ->
            stringResource(R.string.reader_paused_segment, segmentNumber, total)
        PlaybackStatus.LOADING ->
            stringResource(R.string.reader_loading_segment, segmentNumber, total)
        PlaybackStatus.COMPLETED -> stringResource(R.string.reader_completed)
        PlaybackStatus.ERROR ->
            playbackState.message ?: stringResource(R.string.reader_playback_error)
        else -> stringResource(R.string.reader_ready_segment, segmentNumber, total)
    }
}
