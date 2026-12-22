package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PodcastLocalizationTest {
    @Test
    fun everySupportedLanguageShipsCompleteCopy() {
        val supported = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(supported, podcastLocalizationCodes())
        supported.forEach { code ->
            val copy = podcastCopy(code)
            assertTrue(code, copy.all().all(String::isNotBlank))
            assertTrue(code, copy.minutesLeft.contains("%d"))
        }
    }

    @Test
    fun italianCopyFormatsRemainingMinutes() {
        assertEquals("Podcast", podcastCopy("it").title)
        assertEquals("12 min rimanenti", podcastCopy("it").minutesLeft(12))
    }
}
