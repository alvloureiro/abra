package com.abra.presentation.monetization

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abra.domain.monetization.model.AdPlacement

interface BannerAdCompositor {
    @Composable
    fun Banner(
        placement: AdPlacement,
        modifier: Modifier,
    )
}
