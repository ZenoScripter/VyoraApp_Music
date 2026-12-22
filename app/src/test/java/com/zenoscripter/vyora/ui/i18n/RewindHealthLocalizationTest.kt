package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.*
import org.junit.Test

class RewindHealthLocalizationTest {
    @Test fun everySupportedLanguageHasEveryTextAndMatchingCoveragePlaceholder() {
        VyoraLanguageCatalog.selectableLanguages.map { it.code }.forEach { code ->
            val strings = VyoraStrings.forCode(code)
            MusicExperienceText.entries.forEach { text ->
                assertTrue("$code ${text.name}", strings.musicExperience(text).isNotBlank())
            }
            assertEquals(code, 1, strings.musicExperience(MusicExperienceText.Coverage).windowed(2).count { it == "%s" })
        }
    }
}
