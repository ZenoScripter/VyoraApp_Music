package com.zenoscripter.vyora.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QueuePrefetchPolicyTest {

    @Test
    fun `next track preload stays enabled by default`() {
        assertTrue(VyoraAudioSettings().preloadNextTrack)
        assertTrue(queuePrefetchAllowed(VyoraAudioSettings()))
    }

    @Test
    fun `disabling preload blocks the optional queue prefetch`() {
        assertFalse(queuePrefetchAllowed(VyoraAudioSettings(preloadNextTrack = false)))
    }

    @Test
    fun `preload stays independent from gapless`() {
        assertTrue(queuePrefetchAllowed(VyoraAudioSettings(gaplessEnabled = false)))
        assertFalse(queuePrefetchAllowed(VyoraAudioSettings(gaplessEnabled = true, preloadNextTrack = false)))
    }
}
