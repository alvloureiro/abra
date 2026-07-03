package com.abra.domain.monetization.model

data class ListeningSessionSnapshot(
    val segmentsPlayed: Int,
    val listenDurationMs: Long,
) {
    fun qualifiesForInterstitial(minListenDurationMs: Long): Boolean =
        segmentsPlayed >= 1 || listenDurationMs >= minListenDurationMs
}
