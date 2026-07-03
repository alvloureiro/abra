package com.abra.domain.monetization.policy

import com.abra.domain.monetization.model.ListeningSessionSnapshot
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterstitialCapPolicyTest {
    @Test
    fun sessionQualifiesWithAtLeastOneSegment() {
        assertTrue(
            InterstitialCapPolicy.sessionQualifies(
                ListeningSessionSnapshot(segmentsPlayed = 1, listenDurationMs = 0L),
            ),
        )
    }

    @Test
    fun sessionQualifiesWithMinimumDuration() {
        assertTrue(
            InterstitialCapPolicy.sessionQualifies(
                ListeningSessionSnapshot(
                    segmentsPlayed = 0,
                    listenDurationMs = InterstitialCapPolicy.MIN_LISTEN_DURATION_MS,
                ),
            ),
        )
    }

    @Test
    fun sessionDoesNotQualifyWhenTooShort() {
        assertFalse(
            InterstitialCapPolicy.sessionQualifies(
                ListeningSessionSnapshot(segmentsPlayed = 0, listenDurationMs = 1_000L),
            ),
        )
    }

    @Test
    fun visitCapBlocksWhenAlreadyShown() {
        assertFalse(InterstitialCapPolicy.visitCapAllowsShow(interstitialShownThisVisit = true))
        assertTrue(InterstitialCapPolicy.visitCapAllowsShow(interstitialShownThisVisit = false))
    }
}
