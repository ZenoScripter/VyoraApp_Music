package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.jamQrKeys
import com.zenoscripter.vyora.ui.i18n.jamQrLocalizationEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JamQrLocalizationTest {
    @Test
    fun everyLanguageResolvesQrActionsWithAnIntentionalEnglishFallback() {
        VyoraStrings.all().forEach { strings ->
            assertTrue(strings.entryKeys.containsAll(jamQrKeys))
            jamQrKeys.forEach { assertTrue(strings.value(it).isNotBlank()) }
        }
        assertEquals(jamQrLocalizationEntries("en"), jamQrLocalizationEntries("unknown"))
    }
}
