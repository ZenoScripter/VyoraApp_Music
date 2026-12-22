package com.zenoscripter.vyora.player.enhanced

import com.zenoscripter.vyora.data.backupAudioSettingsFromJson
import com.zenoscripter.vyora.data.backupAudioSettingsToJson
import com.zenoscripter.vyora.domain.VyoraAudioSettings
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnhancedAudioSettingsPersistenceTest {

    @Test
    fun defaultEnhancedAudio_isEnabledByDefault() {
        val settings = VyoraAudioSettings()
        assertTrue("Vyora Enhanced Audio must be enabled by default", settings.enhancedAudioEnabled)
    }

    @Test
    fun toggleEnhancedAudio_updatesSettingsCorrectly() {
        val original = VyoraAudioSettings(enhancedAudioEnabled = true)
        assertTrue(original.enhancedAudioEnabled)

        val disabled = original.copy(enhancedAudioEnabled = false)
        assertFalse(disabled.enhancedAudioEnabled)

        val reEnabled = disabled.copy(enhancedAudioEnabled = true)
        assertTrue(reEnabled.enhancedAudioEnabled)
    }

    @Test
    fun backupRoundTrip_preservesEnhancedAudioState() {
        val enabledSettings = VyoraAudioSettings(enhancedAudioEnabled = true)
        val restoredEnabled = backupAudioSettingsFromJson(backupAudioSettingsToJson(enabledSettings))
        assertTrue(restoredEnabled.enhancedAudioEnabled)

        val disabledSettings = VyoraAudioSettings(enhancedAudioEnabled = false)
        val restoredDisabled = backupAudioSettingsFromJson(backupAudioSettingsToJson(disabledSettings))
        assertFalse(restoredDisabled.enhancedAudioEnabled)
    }

    @Test
    fun legacyBackup_defaultsEnhancedAudioToTrue() {
        val legacyJson = JSONObject()
        val restored = backupAudioSettingsFromJson(legacyJson)
        assertTrue("Legacy backups without enhancedAudioEnabled must default to true", restored.enhancedAudioEnabled)
    }
}
