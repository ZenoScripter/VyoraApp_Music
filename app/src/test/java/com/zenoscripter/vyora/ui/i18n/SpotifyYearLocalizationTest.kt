package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotifyYearLocalizationTest {

    @Test
    fun everySelectableLanguageShipsSpotifyYearCopy() {
        val selectable = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertTrue((selectable - spotifyYearLocalizationCodes()).toString(), spotifyYearLocalizationCodes().containsAll(selectable))
        selectable.forEach { code ->
            val copy = spotifyYearCopy(code)
            assertTrue(code, copy.topOfYear.contains("%d") && copy.topTracks.isNotBlank())
        }
    }
}
