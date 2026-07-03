package com.abra.domain.monetization.model

enum class AdNetworkId {
    AdMob,
}

data class AdImpressionEvent(
    val placement: AdPlacement,
    val networkId: AdNetworkId,
)
