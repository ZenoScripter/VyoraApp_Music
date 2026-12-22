package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DockMorphLocalizationTest {
    @Test
    fun everySupportedLanguageHasItsOwnDockMorphCopy() {
        val codes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(47, codes.size)
        val english = VyoraStrings.forCode("en").dockMorph()
        codes.forEach { code ->
            val copy = VyoraStrings.forCode(code).dockMorph()
            assertTrue(code, listOf(copy.title, copy.subtitle, copy.tide, copy.merge, copy.mergeSubtitle, copy.off).all { it.isNotBlank() })
            if (code != "en") {
                assertNotEquals(code, english.subtitle, copy.subtitle)
                assertNotEquals(code, english.mergeSubtitle, copy.mergeSubtitle)
            }
        }
    }
}
