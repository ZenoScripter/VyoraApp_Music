package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferLocalAudioCopyTest {

    @Test
    fun copyCoversEveryCatalogLanguage() {
        val catalog = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(catalog, preferLocalAudioLocalizationCodes())
        catalog.forEach { code ->
            val copy = preferLocalAudioCopy(code)
            listOf(copy.title, copy.subtitle, copy.permissionNeeded).forEach {
                assertTrue("$code has blank copy", it.isNotBlank())
            }
        }
    }
}
