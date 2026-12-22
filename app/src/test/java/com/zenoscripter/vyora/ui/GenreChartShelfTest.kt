package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.data.lastfm.LastFmGenreTags
import com.zenoscripter.vyora.domain.ExploreCatalog
import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreChartShelfTest {
    @Test
    fun shelfOffersAtLeastTenPlayableGenreChartsInEveryLanguage() {
        VyoraLanguageCatalog.selectableLanguages.forEach { language ->
            val zones = ExploreCatalog.getZones(VyoraStrings.forCode(language.code))
            val chartZones = exploreGenreChartZones(zones, language.code)
            assertTrue(language.code, chartZones.size >= 10)
            assertEquals(language.code, chartZones.size, chartZones.map { it.id }.toSet().size)
            chartZones.forEach { zone ->
                assertTrue("${language.code}:${zone.id}", LastFmGenreTags.forZone(zone.id).isNotEmpty())
                assertTrue("${language.code}:${zone.id}", zone.label.isNotBlank())
            }
        }
    }

    @Test
    fun chartDestinationRoundTripsZoneId() {
        assertEquals("chart-jazz", exploreGenreChartDestinationId(exploreGenreChartDestination("chart-jazz")))
        assertNull(exploreGenreChartDestinationId(exploreMoodDestination("chart-jazz")))
        assertNull(exploreGenreChartDestinationId(null))
    }
}
