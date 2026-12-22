package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHubLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteSettingsHubCopy() {
        val catalogCodes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalogCodes, settingsHubLocalizationCodes())
        assertTrue(settingsHubIncompleteLocalizationCodes().toString(), settingsHubIncompleteLocalizationCodes().isEmpty())
    }

    @Test
    fun brazilianPortugueseShipsItsOwnCompleteCopy() {
        val brazil = VyoraStrings.forCode("pt-BR").settingsHubCopy
        val portugal = VyoraStrings.forCode("pt").settingsHubCopy
        assertEquals("Quando baixar", brazil[SettingsHubText.WhenToDownload])
        assertNotEquals(portugal[SettingsHubText.WhenToDownload], brazil[SettingsHubText.WhenToDownload])
    }

    @Test
    fun translatedLanguagesDoNotFallBackToEnglishGroupTitles() {
        val english = VyoraStrings.forCode("en").settingsHubCopy
        VyoraStrings.all().filter { it.code != "en" }.forEach { strings ->
            assertNotEquals(strings.code, english[SettingsHubText.StudiosHint], strings.settingsHubCopy[SettingsHubText.StudiosHint])
        }
    }
}
