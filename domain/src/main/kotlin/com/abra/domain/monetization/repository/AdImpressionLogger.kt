package com.abra.domain.monetization.repository

import com.abra.domain.monetization.model.AdImpressionEvent

interface AdImpressionLogger {
    fun logImpression(event: AdImpressionEvent)
}
