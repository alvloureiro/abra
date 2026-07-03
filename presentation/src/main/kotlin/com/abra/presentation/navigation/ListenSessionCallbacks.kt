package com.abra.presentation.navigation

import com.abra.domain.model.AudioPlaybackState

data class ListenSessionCallbacks(
    val onEnterListenTab: () -> Unit,
    val onExitListenTab: () -> Unit,
    val onPlaybackUpdate: (AudioPlaybackState) -> Unit,
)
