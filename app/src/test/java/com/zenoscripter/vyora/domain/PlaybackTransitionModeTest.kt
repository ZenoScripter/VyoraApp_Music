package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTransitionModeTest {
    @Test
    fun defaultsReadAsGaplessWithAutoMixOff() {
        val settings = VyoraAudioSettings()
        assertEquals(PlaybackTransitionMode.GAPLESS, settings.transitionMode)
        assertFalse(settings.autoMixEnabled)
    }

    @Test
    fun existingCrossfadeUsersKeepTheirMode() {
        assertEquals(PlaybackTransitionMode.CROSSFADE, VyoraAudioSettings(crossfadeSeconds = 8).transitionMode)
        assertEquals(PlaybackTransitionMode.OFF, VyoraAudioSettings(gaplessEnabled = false, crossfadeSeconds = 8).transitionMode)
    }

    @Test
    fun everyModeRoundTrips() {
        PlaybackTransitionMode.entries.forEach { mode ->
            assertEquals(mode, VyoraAudioSettings(crossfadeSeconds = 4).withTransitionMode(mode).transitionMode)
            assertEquals(mode, VyoraAudioSettings().withTransitionMode(mode).transitionMode)
        }
    }

    @Test
    fun crossfadeKeepsChosenLengthAndAutoMixKeepsFallbackSettings() {
        assertEquals(9, VyoraAudioSettings(crossfadeSeconds = 9).withTransitionMode(PlaybackTransitionMode.CROSSFADE).crossfadeSeconds)
        assertEquals(6, VyoraAudioSettings().withTransitionMode(PlaybackTransitionMode.CROSSFADE).crossfadeSeconds)
        val autoMix = VyoraAudioSettings(crossfadeSeconds = 9, djSoftMode = true).withTransitionMode(PlaybackTransitionMode.AUTOMIX)
        assertTrue(autoMix.autoMixEnabled)
        assertEquals(9, autoMix.crossfadeSeconds)
        assertTrue(autoMix.djSoftMode)
        assertEquals(PlaybackTransitionMode.CROSSFADE, autoMix.withTransitionMode(PlaybackTransitionMode.CROSSFADE).transitionMode)
    }
}
