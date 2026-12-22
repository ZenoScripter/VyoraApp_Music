package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchLocalizationTest {
    @Test
    fun everyCatalogLanguageShipsSettingsSearchCopy() {
        val codes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(codes, settingsSearchLocalizationCodes())
        VyoraStrings.all().forEach { strings ->
            assertTrue(strings.code, strings.settingsSearchPlaceholder.isNotBlank())
            assertTrue(strings.code, strings.settingsSearchEmpty.isNotBlank())
        }
    }

    @Test
    fun nonEnglishLanguagesDoNotFallBackToEnglish() {
        val english = VyoraStrings.forCode("en")
        VyoraStrings.all().filterNot { it.code == "en" }.forEach { strings ->
            assertNotEquals(strings.code, english.settingsSearchPlaceholder, strings.settingsSearchPlaceholder)
            assertNotEquals(strings.code, english.settingsSearchEmpty, strings.settingsSearchEmpty)
        }
    }

    @Test
    fun englishAndItalianCopyMatchTheProductWording() {
        assertEquals("Search settings", VyoraStrings.forCode("en").settingsSearchPlaceholder)
        assertEquals("No settings found", VyoraStrings.forCode("en").settingsSearchEmpty)
        assertEquals("Cerca nelle impostazioni", VyoraStrings.forCode("it").settingsSearchPlaceholder)
        assertEquals("Nessuna impostazione trovata", VyoraStrings.forCode("it").settingsSearchEmpty)
    }
}
