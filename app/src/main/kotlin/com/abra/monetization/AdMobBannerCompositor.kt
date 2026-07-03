package com.abra.monetization

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.abra.data.monetization.BannerAdViewProvider
import com.abra.domain.monetization.model.AdPlacement
import com.abra.presentation.monetization.BannerAdCompositor
import javax.inject.Inject

class AdMobBannerCompositor
    @Inject
    constructor(
        private val bannerAdViewProvider: BannerAdViewProvider,
    ) : BannerAdCompositor {
        @Composable
        override fun Banner(
            placement: AdPlacement,
            modifier: Modifier,
        ) {
            val bannerView = bannerAdViewProvider.getBannerView(placement) ?: return
            AndroidView(
                factory = { bannerView },
                modifier = modifier,
            )
        }
    }
