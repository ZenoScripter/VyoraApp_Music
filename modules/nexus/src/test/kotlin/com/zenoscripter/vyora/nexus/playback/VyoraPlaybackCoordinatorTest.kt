package com.zenoscripter.vyora.nexus.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraPlaybackCoordinatorTest {
    private val coordinator = VyoraPlaybackCoordinator()

    @Test
    fun naturalEndIsAlwaysCompletionEvenWithStalePosition() {
        val signal = coordinator.classify(
            VyoraPlaybackSnapshot("track", positionMs = 70_000L, durationMs = 100_000L, ended = true),
            VyoraTransitionReason.AUTO_ADVANCE
        )
        assertTrue(signal is VyoraPlaybackSignal.Completed)
        assertEquals(1.0, (signal as VyoraPlaybackSignal.Completed).completionRatio, 0.0)
    }

    @Test
    fun manualEarlyTransitionIsSkip() {
        val signal = coordinator.classify(
            VyoraPlaybackSnapshot("track", positionMs = 10_000L, durationMs = 100_000L),
            VyoraTransitionReason.USER_NEXT
        )
        assertTrue(signal is VyoraPlaybackSignal.Skipped)
    }

    @Test
    fun incompleteAutomaticTransitionIsNeutral() {
        val signal = coordinator.classify(
            VyoraPlaybackSnapshot("track", positionMs = 20_000L, durationMs = 100_000L),
            VyoraTransitionReason.AUTO_ADVANCE
        )
        assertTrue(signal is VyoraPlaybackSignal.Transitioned)
    }

    @Test
    fun repeatIsNotLearnedAsSkip() {
        val signal = coordinator.classify(
            VyoraPlaybackSnapshot("track", positionMs = 100_000L, durationMs = 100_000L),
            VyoraTransitionReason.REPEAT
        )
        assertTrue(signal is VyoraPlaybackSignal.Replayed)
    }
}
