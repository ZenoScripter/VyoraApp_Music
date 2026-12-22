package com.zenoscripter.vyora.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraLyricsFontStringsTest {
    @Test
    fun everySupportedLanguageHasItsOwnFontLibraryCopy() {
        val supportedCodes = VyoraStrings.all().map { it.code }.toSet()
        assertEquals(supportedCodes, lyricsFontLocalizationCodes())
        val english = lyricsFontLocalizationEntries("en")
        supportedCodes.forEach { code ->
            val entries = lyricsFontLocalizationEntries(code)
            assertEquals("Incomplete bundle for $code", lyricsFontKeys, entries.keys)
            assertTrue(entries.values.all { it.isNotBlank() })
            if (code != "en") assertNotEquals("English fallback for $code", english["lyricsFontsHint"], entries["lyricsFontsHint"])
        }
    }

    @Test
    fun stringsAreExposedThroughVyoraStrings() {
        assertEquals("I miei font", VyoraStrings.forCode("it").lyricsFontsTitle)
        assertEquals("我的字型", VyoraStrings.forCode("zh-Hant").lyricsFontsTitle)
        assertEquals("Huge", VyoraStrings.forCode("en").lyricsStudioSizeHuge)
    }
}
