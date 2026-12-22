package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.domain.VyoraAmbientMode
import com.zenoscripter.vyora.domain.VyoraAmbientSettings
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupAmbientSettingsTest {

    @Test
    fun ambientSettingsRoundTripThroughBackupJson() {
        val settings = VyoraAmbientSettings(
            brightness = 0.72f,
            autoDim = false,
            autoDimAfterSeconds = 45,
            pixelShift = false,
            proximityBlackout = true,
            showLyrics = false,
            showCanvas = false,
            mode = VyoraAmbientMode.Spotlight,
            showClock = false,
            showTitle = false,
            showProgress = false,
            amoledBlack = false
        )

        val restored = backupAmbientSettingsFromJson(backupAmbientSettingsToJson(settings))

        assertEquals(settings, restored)
    }

    @Test
    fun nonFiniteBrightnessFallsBackToDefault() {
        val restored = backupAmbientSettingsFromJson(
            JSONObject().put("brightness", "NaN")
        )

        assertEquals(VyoraAmbientSettings().brightness, restored.brightness)
    }

    @Test
    fun missingAmbientSettingsUseCurrentDefaults() {
        assertEquals(VyoraAmbientSettings(), backupAmbientSettingsFromJson(null))
        assertEquals(VyoraAmbientSettings(), backupAmbientSettingsFromJson(JSONObject()))
    }
}
