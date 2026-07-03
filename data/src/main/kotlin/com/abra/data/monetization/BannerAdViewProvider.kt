package com.abra.data.monetization

import android.view.View
import com.abra.domain.monetization.model.AdPlacement

interface BannerAdViewProvider {
    fun getBannerView(placement: AdPlacement): View?
}
