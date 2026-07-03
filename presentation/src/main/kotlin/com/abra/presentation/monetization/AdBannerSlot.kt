package com.abra.presentation.monetization

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abra.domain.monetization.model.AdSlotUiState

@Composable
fun AdBannerSlot(
    state: AdSlotUiState,
    bannerCompositor: BannerAdCompositor,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is AdSlotUiState.Ready ->
            bannerCompositor.Banner(
                placement = state.placement,
                modifier = modifier.fillMaxWidth(),
            )
        AdSlotUiState.Loading,
        AdSlotUiState.Hidden,
        AdSlotUiState.Empty,
        AdSlotUiState.Error,
        -> Unit
    }
}
