package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SpectrumLocalizationTest {
    @Test
    fun everyCatalogLanguageHasCompleteSpectrumCopy() {
        val catalog = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalog, spectrumCompleteLocalizationCodes())
        assertEquals(spectrumLocalizationCodes(), spectrumCompleteLocalizationCodes())
    }

    @Test
    fun localizedCopyIsUsedInsteadOfEnglish() {
        val english = VyoraStrings.forCode("en").spectrumCopy
        val italian = VyoraStrings.forCode("it").spectrumCopy
        val russian = VyoraStrings.forCode("ru").spectrumCopy
        assertEquals("Visualizer", english[SpectrumText.Title])
        assertEquals("Visualizzatore", italian[SpectrumText.Title])
        assertEquals("Визуализатор", russian[SpectrumText.Title])
        assertNotEquals(english[SpectrumText.LatencyDesc], italian[SpectrumText.LatencyDesc])
    }
}
