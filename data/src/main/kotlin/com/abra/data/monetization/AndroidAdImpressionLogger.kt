package com.abra.data.monetization

import android.util.Log
import com.abra.domain.monetization.model.AdImpressionEvent
import com.abra.domain.monetization.repository.AdImpressionLogger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAdImpressionLogger
    @Inject
    constructor() : AdImpressionLogger {
        override fun logImpression(event: AdImpressionEvent) {
            Log.i(
                TAG,
                "impression placement=${event.placement.name} network=${event.networkId.name}",
            )
        }

        private companion object {
            const val TAG = "AbraAds"
        }
    }
