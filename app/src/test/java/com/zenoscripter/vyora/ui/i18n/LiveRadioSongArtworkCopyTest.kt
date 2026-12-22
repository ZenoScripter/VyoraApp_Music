package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveRadioSongArtworkCopyTest {

    @Test
    fun copyCoversEveryCatalogLanguage() {
        val catalog = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalog, liveRadioSongArtworkLocalizationCodes())
        catalog.forEach { code ->
            val copy = liveRadioSongArtworkCopy(code)
            assertTrue("$code has blank copy", copy.title.isNotBlank() && copy.subtitle.isNotBlank())
        }
    }
}
