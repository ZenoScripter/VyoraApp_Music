package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.ExploreCatalog
import com.zenoscripter.vyora.domain.ExploreCategory
import com.zenoscripter.vyora.ui.i18n.VyoraSpotifySkinStrings
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SpotifyBrowseLocalizationTest {
    @Test
    fun browseKeepsLocalizedZonesAndProviderMoodsInEverySupportedLanguage() {
        VyoraStrings.all().forEach { strings ->
            val zones = ExploreCatalog.getZones(strings)
            val moods = listOf(ExploreCategory(strings.collectionWorkout, "workout", strings.exploreMoodSection))
            val entries = spotifyBrowseEntries(zones, moods, emptyMap(), {}, {})

            assertEquals(strings.code, zones.map { it.label } + moods.map { it.title }, entries.map { it.label })
            assertTrue(strings.code, entries.all { it.label.isNotBlank() })
            assertTrue(strings.code, VyoraSpotifySkinStrings.forCode(strings.code).searchPrompt.isNotBlank())
            assertTrue(strings.code, VyoraSpotifySkinStrings.forCode(strings.code).discoverNew.isNotBlank())
            if (strings.code != "en") assertNotEquals(
                strings.code,
                VyoraSpotifySkinStrings.forCode("en").searchPrompt,
                VyoraSpotifySkinStrings.forCode(strings.code).searchPrompt
            )
        }
    }

    @Test
    fun providerCardsUseOnlyArtworkBelongingToTheirCategory() {
        val categories = listOf(ExploreCategory("Gospel", "gospel"), ExploreCategory("Country", "country"))
        val entries = spotifyBrowseEntries(emptyList(), categories, mapOf("gospel" to "https://example.com/gospel.jpg"), {}, {})

        assertEquals("https://example.com/gospel.jpg", entries[0].artworkUrl)
        assertEquals("", entries[1].artworkUrl)
    }
}
