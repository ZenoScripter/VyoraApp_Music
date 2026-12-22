package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraAudioPresetsTest {

    private val addedPresetIds = listOf(
        VyoraAudioPresets.ROCK,
        VyoraAudioPresets.POP,
        VyoraAudioPresets.ELECTRONIC,
        VyoraAudioPresets.JAZZ,
        VyoraAudioPresets.ACOUSTIC,
        VyoraAudioPresets.CLASSICAL,
        VyoraAudioPresets.AIRPODS_PRO,
        VyoraAudioPresets.SONY_XM4,
        VyoraAudioPresets.SONY_XM5,
        VyoraAudioPresets.SENNHEISER_HD600
    )

    @Test
    fun presetIdsAreUnique() {
        val ids = VyoraAudioPresets.presets.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyPresetKeepsTheTenBandContract() {
        VyoraAudioPresets.presets.forEach { preset ->
            assertEquals(preset.id, VyoraAudioPresets.bandCount, preset.levels.size)
        }
    }

    @Test
    fun addedPresetIdsResolveThroughCatalogHelpers() {
        addedPresetIds.forEach { id ->
            val preset = VyoraAudioPresets.preset(id)

            assertEquals(id, VyoraAudioPresets.normalizePreset(id))
            assertEquals(preset.levels, VyoraAudioPresets.levelsFor(id))
            assertEquals(preset.fallbackLabel, VyoraAudioPresets.labelFor(id))
            assertTrue(VyoraAudioPresets.labelFor(id).isNotBlank())
        }
    }
}
