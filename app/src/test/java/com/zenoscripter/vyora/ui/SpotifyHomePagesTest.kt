package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.i18n.VyoraSpotifyHomeStrings
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.searchProjection
import org.junit.Assert.*
import org.junit.Test

class SpotifyHomePagesTest {
    @Test
    fun musicTabRemainsAvailableWithoutSavedStations() {
        assertTrue(SpotifyHomeFilter.Music in SpotifyHomeFilter.available(emptyList()))
    }

    @Test
    fun nativeVideoModeInvalidatesSearchPreviewProjection() {
        val state = VyoraUiState()
        assertNotEquals(searchProjection(state), searchProjection(state.copy(isVideoMode = true)))
    }

    @Test
    fun homePromptsHaveCopyForEverySupportedLanguage() {
        val codes = listOf("en", "it", "es", "fr", "de", "pt", "nl", "pl", "ru", "uk", "ja", "ko", "zh", "zh-Hant", "ar", "ro", "sq", "bg", "el", "sv", "da", "cs", "sk", "bn", "kk", "sr", "hr", "hu", "fi", "et", "nb", "ca", "tr", "fa", "hi", "id", "ms", "vi", "th", "fil", "he")
        codes.forEach { code ->
            val copy = VyoraSpotifyHomeStrings.forCode(code)
            assertTrue(code, listOf(copy.popularRadio, copy.popularAlbums, copy.popularArtists, copy.latestReleases, copy.betterRecommendations, copy.chooseDescription, copy.chooseArtists).all(String::isNotBlank))
        }
    }
}
