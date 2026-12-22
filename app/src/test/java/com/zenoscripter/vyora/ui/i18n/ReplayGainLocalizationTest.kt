package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.ReplayGainMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplayGainLocalizationTest {
    @Test
    fun everySupportedLanguageHasUsableReplayGainCopy() {
        VyoraStrings.all().forEach { strings ->
            val copy = strings.replayGainCopy()
            assertTrue(strings.code, copy.track.isNotBlank())
            assertTrue(strings.code, copy.album.isNotBlank())
            assertTrue(strings.code, copy.smart.isNotBlank())
            assertTrue(strings.code, copy.clippingProtection.isNotBlank())
            assertTrue(strings.code, copy.peakAware.contains("ReplayGain", ignoreCase = true))
        }
    }

    @Test
    fun everyNonEnglishLanguageHasDedicatedReplayGainCopy() {
        val english = VyoraStrings.forCode("en").replayGainCopy()
        VyoraStrings.all()
            .filterNot { it.code == "en" }
            .forEach { strings ->
                assertNotEquals(strings.code, english, strings.replayGainCopy())
            }
    }

    @Test
    fun italianModeLabelsAreLocalized() {
        val copy = VyoraStrings.forCode("it").replayGainCopy()
        assertEquals("Traccia", copy.modeLabel(ReplayGainMode.TRACK))
        assertEquals("Album", copy.modeLabel(ReplayGainMode.ALBUM))
        assertEquals("Smart", copy.modeLabel(ReplayGainMode.SMART))
    }
}
