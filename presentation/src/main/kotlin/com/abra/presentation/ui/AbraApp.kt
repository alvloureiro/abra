package com.abra.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abra.domain.model.AudioPlaybackState
import com.abra.presentation.R
import com.abra.presentation.library.LibraryRoute
import com.abra.presentation.monetization.BannerAdCompositor
import com.abra.presentation.navigation.ListenSessionCallbacks
import com.abra.presentation.player.NowPlayingRoute
import com.abra.presentation.player.NowPlayingViewModel
import com.abra.presentation.player.NowPlayingUiState
import com.abra.presentation.player.shouldShowMiniPlayerBar
import com.abra.presentation.reader.ReaderRoute
import com.abra.presentation.settings.SettingsRoute
import com.abra.presentation.ui.theme.AbraTheme

@Composable
fun AbraApp(
    bannerAdCompositor: BannerAdCompositor,
    listenSessionCallbacks: ListenSessionCallbacks,
) {
    AbraTheme {
        var destination by rememberSaveable { mutableStateOf(MainDestination.Library) }
        var selectedEbookId by rememberSaveable { mutableStateOf<String?>(null) }
        var previousDestination by remember { mutableStateOf(destination) }
        val nowPlayingViewModel: NowPlayingViewModel = hiltViewModel()
        val nowPlayingState by nowPlayingViewModel.uiState.collectAsStateWithLifecycle()

        ListenTabSessionEffects(
            destination = destination,
            previousDestination = previousDestination,
            onPreviousDestinationChange = { previousDestination = it },
            playbackState = nowPlayingState.playbackState,
            listenSessionCallbacks = listenSessionCallbacks,
        )

        val showMiniPlayer =
            shouldShowMiniPlayerBar(
                playbackState = nowPlayingState.playbackState,
                onListenTab = destination == MainDestination.Listen,
                selectedEbookId = selectedEbookId,
            )

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                AbraBottomBar(
                    showMiniPlayer = showMiniPlayer,
                    destination = destination,
                    nowPlayingState = nowPlayingState,
                    nowPlayingViewModel = nowPlayingViewModel,
                    onExpandListen = { ebookId ->
                        selectedEbookId = ebookId
                        destination = MainDestination.Listen
                    },
                    onDestinationChange = { destination = it },
                )
            },
        ) { innerPadding ->
            AbraMainContent(
                destination = destination,
                selectedEbookId = selectedEbookId,
                innerPadding = innerPadding,
                bannerAdCompositor = bannerAdCompositor,
                onListen = { ebookId ->
                    selectedEbookId = ebookId
                    destination = MainDestination.Listen
                },
            )
        }
    }
}

@Composable
private fun ListenTabSessionEffects(
    destination: MainDestination,
    previousDestination: MainDestination,
    onPreviousDestinationChange: (MainDestination) -> Unit,
    playbackState: AudioPlaybackState,
    listenSessionCallbacks: ListenSessionCallbacks,
) {
    LaunchedEffect(destination) {
        val enteringListen =
            destination == MainDestination.Listen &&
                previousDestination != MainDestination.Listen
        val leavingListen =
            previousDestination == MainDestination.Listen &&
                destination != MainDestination.Listen
        if (enteringListen) {
            listenSessionCallbacks.onEnterListenTab()
        }
        if (leavingListen) {
            listenSessionCallbacks.onExitListenTab()
        }
        onPreviousDestinationChange(destination)
    }

    LaunchedEffect(destination, playbackState) {
        if (destination == MainDestination.Listen) {
            listenSessionCallbacks.onPlaybackUpdate(playbackState)
        }
    }
}

@Composable
private fun AbraBottomBar(
    showMiniPlayer: Boolean,
    destination: MainDestination,
    nowPlayingState: NowPlayingUiState,
    nowPlayingViewModel: NowPlayingViewModel,
    onExpandListen: (String) -> Unit,
    onDestinationChange: (MainDestination) -> Unit,
) {
    Column {
        NowPlayingRoute(
            visible = showMiniPlayer,
            onExpand = {
                nowPlayingState.playbackState.ebookId?.let(onExpandListen)
            },
            viewModel = nowPlayingViewModel,
        )
        NavigationBar {
            MainDestination.entries.forEach { item ->
                NavigationBarItem(
                    selected = destination == item,
                    onClick = { onDestinationChange(item) },
                    label = { Text(stringResource(item.labelRes)) },
                    icon = { Text(stringResource(item.iconLabelRes)) },
                )
            }
        }
    }
}

@Composable
private fun AbraMainContent(
    destination: MainDestination,
    selectedEbookId: String?,
    innerPadding: PaddingValues,
    bannerAdCompositor: BannerAdCompositor,
    onListen: (String) -> Unit,
) {
    when (destination) {
        MainDestination.Library ->
            LibraryRoute(
                modifier = Modifier.padding(innerPadding),
                bannerCompositor = bannerAdCompositor,
                onListen = onListen,
            )

        MainDestination.Listen ->
            ReaderRoute(
                ebookId = selectedEbookId,
                modifier = Modifier.padding(innerPadding),
            )

        MainDestination.Settings ->
            SettingsRoute(
                modifier = Modifier.padding(innerPadding),
            )
    }
}

internal enum class MainDestination(
    @StringRes val labelRes: Int,
    @StringRes val iconLabelRes: Int,
) {
    Library(R.string.nav_library, R.string.nav_library_icon),
    Listen(R.string.nav_listen, R.string.nav_listen_icon),
    Settings(R.string.nav_settings, R.string.nav_settings_icon),
}
