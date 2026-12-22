package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualCraftLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteCopy() {
        val catalogCodes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalogCodes, visualCraftLocalizationCodes())
        assertTrue(visualCraftIncompleteLocalizationCodes().toString(), visualCraftIncompleteLocalizationCodes().isEmpty())
    }

    @Test
    fun translatedLanguagesDoNotFallBackToEnglish() {
        val english = VyoraStrings.forCode("en").visualCraftCopy
        VyoraStrings.all().filter { it.code != "en" }.forEach { strings ->
            val copy = strings.visualCraftCopy
            assertNotEquals(strings.code, english[VisualCraftText.ArtworkCropSubtitle], copy[VisualCraftText.ArtworkCropSubtitle])
            assertNotEquals(strings.code, english[VisualCraftText.WallpaperColorsUnavailable], copy[VisualCraftText.WallpaperColorsUnavailable])
        }
    }
}
