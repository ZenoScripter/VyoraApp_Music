package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.domain.ChartsCatalog
import com.zenoscripter.vyora.domain.VyoraContentLocales
import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.domain.VyoraMusicRegion
import com.zenoscripter.vyora.ui.i18n.VyoraRegionalStrings
import com.zenoscripter.vyora.ui.regional.preferredAudioLanguageOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalPreferencesIndependenceTest {
    @Test
    fun blankAndAutomaticAliasesNormalizeToAutomatic() {
        listOf(null, "", "   ", "auto", "AUTO", "original", "Default", "-", "_").forEach { value ->
            assertEquals("", AudioLanguageIntelligence.normalizeLanguage(value))
        }
    }

    @Test
    fun languageCodesNormalizeToLowercaseCanonicalTags() {
        assertEquals("it", AudioLanguageIntelligence.normalizeLanguage(" IT "))
        assertEquals("pt-br", AudioLanguageIntelligence.normalizeLanguage("pt_BR"))
        assertEquals("zh-hant", AudioLanguageIntelligence.normalizeLanguage("zh-Hant"))
        assertEquals("he", AudioLanguageIntelligence.normalizeLanguage("iw"))
        assertEquals("id", AudioLanguageIntelligence.normalizeLanguage("in"))
        assertEquals("fil", AudioLanguageIntelligence.normalizeLanguage("tl"))
    }

    @Test
    fun everySelectableAudioLanguageRoundTripsThroughStoredValue() {
        VyoraLanguageCatalog.selectableLanguages.forEach { language ->
            val stored = AudioLanguageIntelligence.normalizeLanguage(language.code)

            assertEquals(stored, AudioLanguageIntelligence.normalizeLanguage(stored))
            assertEquals(language, preferredAudioLanguageOption(stored))
        }
    }

    @Test
    fun audioLanguageOptionKeepsAutomaticAndUnknownValuesDistinct() {
        assertNull(preferredAudioLanguageOption(""))
        assertNull(preferredAudioLanguageOption("xx"))
        assertEquals("en", preferredAudioLanguageOption("en-US")?.code)
    }

    @Test
    fun explicitRegionKeepsCountryWhileInterfaceLanguageChanges() {
        val russian = VyoraContentLocales.catalogLocale("ru")
        val inItaly = VyoraContentLocales.withMusicRegion(russian, "it")

        assertEquals(russian.hl, inItaly.hl)
        assertEquals("IT", inItaly.gl)
        assertEquals("it", inItaly.chartRegionId)
        assertEquals("it", ChartsCatalog.regionAfterLanguageChange("it", "it", "en", "ru").id)
    }

    @Test
    fun changingTheUiLanguageResetsTheTop50CountryEvenAfterManualSelection() {
        assertEquals("us", ChartsCatalog.regionAfterLanguageChange("it", "it", "it", "en", followNewLanguage = true).id)
        assertEquals("br", ChartsCatalog.regionAfterLanguageChange("it", "it", "en", "pt-BR", followNewLanguage = true).id)
    }

    @Test
    fun automaticRegionFollowsLanguage() {
        val russian = VyoraContentLocales.catalogLocale("ru")

        assertEquals(russian, VyoraContentLocales.withMusicRegion(russian, VyoraMusicRegion.AUTO))
        assertEquals(
            ChartsCatalog.defaultRegionForLanguage("ru").id,
            ChartsCatalog.regionAfterLanguageChange(
                storedRegionId = VyoraMusicRegion.AUTO,
                currentRegionId = ChartsCatalog.defaultRegionForLanguage("en").id,
                previousLanguageCode = "en",
                languageCode = "ru"
            ).id
        )
    }

    @Test
    fun regionalCopyIsTranslatedForEverySelectableLanguage() {
        val english = VyoraRegionalStrings.forCode("en")

        assertEquals(
            VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet(),
            VyoraRegionalStrings.localizedCodes
        )
        VyoraLanguageCatalog.selectableLanguages
            .filter { it.code != "en" }
            .forEach { language ->
                val copy = VyoraRegionalStrings.forCode(language.code)

                assertNotEquals(language.code, english.audioLanguageTitle, copy.audioLanguageTitle)
                assertNotEquals(language.code, english.fallbackNote, copy.fallbackNote)
                assertTrue(language.code, copy.automaticBody.isNotBlank())
            }
    }
}
