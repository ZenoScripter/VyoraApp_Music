package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.relayKeys
import com.zenoscripter.vyora.ui.i18n.relayLocalizationEntries
import com.zenoscripter.vyora.ui.i18n.relayText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelayLocalizationTest {
    @Test
    fun everyLanguageResolvesRelayStringsWithAnIntentionalEnglishFallback() {
        VyoraStrings.all().forEach { strings ->
            assertTrue(strings.entryKeys.containsAll(relayKeys))
            relayKeys.forEach { assertTrue(strings.value(it).isNotBlank()) }
        }
        assertEquals(relayLocalizationEntries("en"), relayLocalizationEntries("unknown"))
    }

    @Test
    fun placeholdersSurviveTranslation() {
        VyoraStrings.all().forEach { strings ->
            assertTrue(strings.value("relayPlayingOn").contains("{device}"))
            assertTrue(strings.value("relayNoticeSkipped").contains("{count}"))
        }
        assertEquals("Playing on Desk", relayText(relayLocalizationEntries("en").getValue("relayPlayingOn"), device = "Desk"))
    }
}
