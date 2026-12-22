package com.zenoscripter.vyora.domain

import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraContentLocalesTest {
    @Test
    fun everySupportedLanguageHasDistinctArtistSuggestions() {
        VyoraLanguageCatalog.languages.forEach { language ->
            val suggestions = VyoraContentLocales.artistSuggestions(language.code)
            assertTrue(suggestions.size >= 10)
            assertEquals(suggestions.size, suggestions.map(::artistIdentityKey).distinct().size)
            assertTrue(suggestions.all { it.isNotBlank() })
        }
    }

    @Test
    fun nonItalianLanguagesDoNotReuseItalianSuggestions() {
        val italian = VyoraContentLocales.artistSuggestions("it").map(::artistIdentityKey).toSet()
        VyoraLanguageCatalog.languages
            .filterNot { it.code == "it" }
            .forEach { language ->
                val localized = VyoraContentLocales.artistSuggestions(language.code).map(::artistIdentityKey).toSet()
                assertTrue(italian.intersect(localized).isEmpty())
            }
    }

    @Test
    fun everySupportedLanguageResolvesToAnExplicitChartRegion() {
        val regionIds = ChartsCatalog.regions.map { it.id }.toSet()
        VyoraLanguageCatalog.languages.forEach { language ->
            val locale = VyoraContentLocales.forLanguage(language.code)
            assertTrue("Missing chart region for ${language.code}: ${locale.chartRegionId}", locale.chartRegionId in regionIds)
            assertEquals(locale.chartRegionId, ChartsCatalog.defaultRegionForLanguage(language.code).id)
        }
    }

    @Test
    fun initialChartRegionFollowsUiLanguage() {
        assertEquals("it", ChartsCatalog.defaultRegionForLanguage("it").id)
        assertEquals("it", ChartsCatalog.defaultRegionForLanguage("it-IT").id)
        assertEquals("pt", ChartsCatalog.defaultRegionForLanguage("pt").id)
        assertEquals(VyoraContentLocales.forLanguage("ja").chartRegionId, ChartsCatalog.defaultRegionForLanguage("ja").id)
    }

    @Test
    fun animeJpopExploreZoneDoesNotReusePartyQuery() {
        listOf("en", "ja", "zh", "ko").forEach { code ->
            val strings = VyoraStrings.forCode(code)
            val locale = VyoraContentLocales.forLanguage(code)
            val zone = ExploreCatalog.getZones(strings).first { it.id == "anime-jpop" }
            assertFalse("Anime/J-pop should not reuse party query for $code", zone.query == locale.queryForTaste("party"))
            assertTrue("Anime/J-pop query should remain explicit for $code", zone.query.contains("J-POP", ignoreCase = true))
        }
    }

    @Test
    fun exploreMoodCatalogHasCompletePairsForEverySupportedLanguage() {
        VyoraLanguageCatalog.languages.forEach { language ->
            val strings = VyoraStrings.forCode(language.code)
            val moods = ExploreCatalog.getZones(strings)
                .filterNot { it.id == ExploreCatalog.NEW_RELEASES_ZONE_ID }

            assertEquals("Uneven mood grid for ${language.code}", 0, moods.size % 2)
            assertEquals("Duplicate mood for ${language.code}", moods.size, moods.map { it.id }.distinct().size)
            assertEquals(
                "Afrobeats label for ${language.code}",
                strings.exploreAfrobeats,
                moods.single { it.id == "afrobeats" }.label
            )
            assertTrue("Empty Afrobeats label for ${language.code}", strings.exploreAfrobeats.isNotBlank())
        }
    }

    @Test
    fun majorAsianLanguagesUseLocalizedDiscoveryData() {
        assertEquals("jp", VyoraContentLocales.forLanguage("ja-JP").chartRegionId)
        assertEquals("kr", VyoraContentLocales.forLanguage("ko-KR").chartRegionId)
        assertEquals("in", VyoraContentLocales.forLanguage("hi-IN").chartRegionId)
        assertEquals("id", VyoraContentLocales.forLanguage("in-ID").chartRegionId)
        assertEquals("vn", VyoraContentLocales.forLanguage("vi-VN").chartRegionId)
        assertEquals("th", VyoraContentLocales.forLanguage("th-TH").chartRegionId)
        assertEquals("ph", VyoraContentLocales.forLanguage("fil-PH").chartRegionId)
        assertEquals("ph", VyoraContentLocales.forLanguage("tl-PH").chartRegionId)
        assertEquals("il", VyoraContentLocales.forLanguage("he-IL").chartRegionId)
        assertEquals("il", VyoraContentLocales.forLanguage("iw-IL").chartRegionId)
        assertTrue(VyoraContentLocales.artistSuggestions("ja").contains("YOASOBI"))
        assertTrue(VyoraContentLocales.artistSuggestions("ko").contains("BTS"))
        assertTrue(VyoraContentLocales.artistSuggestions("vi").contains("Sơn Tùng M-TP"))
        assertTrue(VyoraContentLocales.artistSuggestions("fil").contains("Cup of Joe"))
        assertTrue(VyoraContentLocales.artistSuggestions("he").contains("נועה קירל"))
    }

    @Test
    fun artistSuggestionMatchingUsesNormalizedLanguageAndPrimaryArtist() {
        assertTrue(VyoraContentLocales.isArtistSuggestionForLanguage("Bad Bunny feat. Feid", "es-MX"))
        assertTrue(VyoraContentLocales.isArtistSuggestionForLanguage("周杰伦", "zh-CN"))
        assertTrue(VyoraContentLocales.isArtistSuggestionForLanguage("MiyaGi & Andy Panda", "ru-RU"))
        assertFalse(VyoraContentLocales.isArtistSuggestionForLanguage("Sfera Ebbasta", "fr-FR"))
    }
}
