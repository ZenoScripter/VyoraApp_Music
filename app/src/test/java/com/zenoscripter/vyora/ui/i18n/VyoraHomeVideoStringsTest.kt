package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraHomeVideoStringsTest {

    @Test
    fun `every supported language has its own video shelf title`() {
        val english = VyoraStrings.forCode("en").homeVideoShelfTitle
        VyoraLanguageCatalog.selectableLanguages.forEach { language ->
            val title = VyoraStrings.forCode(language.code).homeVideoShelfTitle
            assertTrue(language.code, title.isNotBlank())
            if (language.code != "en") assertTrue(language.code, title != english || language.code in sharedWithEnglish)
        }
    }

    @Test
    fun `english and italian describe the shelf plainly`() {
        assertEquals("New music videos", VyoraStrings.forCode("en").homeVideoShelfTitle)
        assertEquals("Nuovi video musicali", VyoraStrings.forCode("it").homeVideoShelfTitle)
    }

    private val sharedWithEnglish = emptySet<String>()
}
