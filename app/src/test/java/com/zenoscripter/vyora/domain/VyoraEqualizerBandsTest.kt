package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraEqualizerBandsTest {
    @Test
    fun bandLabelsCoverEveryDspBand() {
        assertEquals(VyoraAudioPresets.bandCount, VyoraAudioPresets.bandFrequencyLabels.size)
        assertEquals("31", VyoraAudioPresets.bandFrequencyLabels.first())
        assertEquals("16k", VyoraAudioPresets.bandFrequencyLabels.last())
    }

    @Test
    fun bandLevelsMapToTheDspDecibelRange() {
        assertEquals(0f, VyoraAudioPresets.bandDb(0), 0.0001f)
        assertEquals(12f, VyoraAudioPresets.bandDb(100), 0.0001f)
        assertEquals(-12f, VyoraAudioPresets.bandDb(-100), 0.0001f)
        assertEquals(6f, VyoraAudioPresets.bandDb(50), 0.0001f)
        assertEquals(12f, VyoraAudioPresets.bandDb(400), 0.0001f)
    }

    @Test
    fun verticalDragMapsTopToBoostAndBottomToCut() {
        assertEquals(100, VyoraAudioPresets.bandLevelFromVerticalFraction(0f))
        assertEquals(0, VyoraAudioPresets.bandLevelFromVerticalFraction(0.5f))
        assertEquals(-100, VyoraAudioPresets.bandLevelFromVerticalFraction(1f))
    }

    @Test
    fun verticalDragOutsideTheCurveIsClamped() {
        assertEquals(100, VyoraAudioPresets.bandLevelFromVerticalFraction(-3f))
        assertEquals(-100, VyoraAudioPresets.bandLevelFromVerticalFraction(4.5f))
    }

    @Test
    fun equalizerResetLeavesTheSpatialValueAlone() {
        val tuned = VyoraAudioSettings(
            equalizerEnabled = true,
            presetId = VyoraAudioPresets.GYM,
            bandLevels = VyoraAudioPresets.levelsFor(VyoraAudioPresets.GYM),
            bassBoost = 80,
            virtualizer = 34,
            preampDb = -3.5f
        )

        val reset = tuned.withNeutralEqualizer()

        assertEquals(34, reset.virtualizer)
        assertEquals(VyoraAudioPresets.FLAT, reset.presetId)
        assertEquals(VyoraAudioPresets.flatLevels, reset.bandLevels)
        assertEquals(0, reset.bassBoost)
        assertEquals(0f, reset.preampDb, 0.0001f)
    }

    @Test
    fun equalizerResetKeepsEveryPlaybackSetting() {
        val tuned = VyoraAudioSettings(
            equalizerEnabled = true,
            crossfadeSeconds = 8,
            djSoftMode = true,
            replayGainEnabled = true,
            limiterEnabled = false,
            playbackSpeed = 1.25f,
            pitch = 0.9f,
            gaplessEnabled = false
        )

        val reset = tuned.withNeutralEqualizer()

        assertEquals(true, reset.equalizerEnabled)
        assertEquals(8, reset.crossfadeSeconds)
        assertEquals(true, reset.djSoftMode)
        assertEquals(true, reset.replayGainEnabled)
        assertEquals(false, reset.limiterEnabled)
        assertEquals(1.25f, reset.playbackSpeed, 0.0001f)
        assertEquals(0.9f, reset.pitch, 0.0001f)
        assertEquals(false, reset.gaplessEnabled)
    }

    @Test
    fun everyPresetKeepsTheDspBandContract() {
        VyoraAudioPresets.presets.forEach { preset ->
            assertEquals(preset.id, VyoraAudioPresets.bandCount, preset.levels.size)
            preset.levels.forEach { level ->
                assertEquals(preset.id, level.coerceIn(-100, 100), level)
            }
        }
    }
}
