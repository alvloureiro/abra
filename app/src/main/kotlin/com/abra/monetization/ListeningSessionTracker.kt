package com.abra.monetization

import com.abra.domain.model.AudioPlaybackState
import com.abra.domain.model.PlaybackStatus
import com.abra.domain.monetization.model.ListeningSessionSnapshot
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListeningSessionTracker
    @Inject
    constructor() {
        private var visitStartedAtEpochMs: Long? = null
        private var maxSegmentIndex: Int = -1
        private var interstitialShownThisVisit: Boolean = false

        fun onEnterListenTab() {
            visitStartedAtEpochMs = System.currentTimeMillis()
            maxSegmentIndex = -1
            interstitialShownThisVisit = false
        }

        fun onPlaybackUpdate(playback: AudioPlaybackState) {
            val isActivePlayback =
                playback.status == PlaybackStatus.PLAYING ||
                    playback.status == PlaybackStatus.PAUSED
            if (isActivePlayback) {
                if (playback.segmentIndex > maxSegmentIndex) {
                    maxSegmentIndex = playback.segmentIndex
                }
            }
        }

        fun consumeVisitSnapshot(): ListeningSessionSnapshot {
            val startedAt = visitStartedAtEpochMs ?: System.currentTimeMillis()
            val durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(0L)
            val segmentsPlayed = if (maxSegmentIndex >= 0) maxSegmentIndex + 1 else 0
            visitStartedAtEpochMs = null
            return ListeningSessionSnapshot(
                segmentsPlayed = segmentsPlayed,
                listenDurationMs = durationMs,
            )
        }

        fun hasShownInterstitialThisVisit(): Boolean = interstitialShownThisVisit

        fun markInterstitialShownThisVisit() {
            interstitialShownThisVisit = true
        }
    }
