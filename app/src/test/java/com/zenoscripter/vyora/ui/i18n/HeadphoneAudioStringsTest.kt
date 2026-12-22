package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.*
import org.junit.Test

class HeadphoneAudioStringsTest {
    @Test
    fun allSelectableLanguagesHaveHeadphoneCopyAndUnknownLocaleFallsBack() {
        val codes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(codes, HeadphoneAudioStrings.localizationCodes())
        codes.forEach { code ->
            assertTrue(HeadphoneAudioStrings.title(code).isNotBlank())
            assertTrue(HeadphoneAudioStrings.subtitle(code).isNotBlank())
        }
        assertEquals(HeadphoneAudioStrings.title("en"), HeadphoneAudioStrings.title("unknown"))
        assertNotEquals(HeadphoneAudioStrings.title("en"), HeadphoneAudioStrings.title("it"))
    }
}
