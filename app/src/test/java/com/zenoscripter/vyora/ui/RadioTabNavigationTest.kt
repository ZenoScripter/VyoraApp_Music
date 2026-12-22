package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.NavDestinations
import com.zenoscripter.vyora.ui.i18n.radioTabCopy
import com.zenoscripter.vyora.ui.i18n.radioTabLocalizationCodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioTabNavigationTest {
    @Test
    fun radioReplacesSearchAndSitsLast() {
        assertEquals(
            listOf(VyoraTab.Home, VyoraTab.Explore, VyoraTab.Library, VyoraTab.Radio),
            vyoraBarTabs(NavDestinations.defaultOrder, radioReplacesSearch = true)
        )
    }

    @Test
    fun otherSkinsKeepTheirOrder() {
        assertEquals(NavDestinations.defaultOrder, vyoraBarTabs(NavDestinations.defaultOrder, radioReplacesSearch = false))
    }

    @Test
    fun customOrderAndHiddenTabsAreRespected() {
        val custom = listOf(VyoraTab.Library, VyoraTab.Search, VyoraTab.Home)
        assertEquals(listOf(VyoraTab.Library, VyoraTab.Home, VyoraTab.Radio), vyoraBarTabs(custom, radioReplacesSearch = true))
    }

    @Test
    fun studioReorderKeepsSearchSlotForOtherSkins() {
        val full = listOf(VyoraTab.Home, VyoraTab.Search, VyoraTab.Explore, VyoraTab.Library)
        val rows = navStudioRows(full, radioReplacesSearch = true)
        assertEquals(listOf(VyoraTab.Home, VyoraTab.Explore, VyoraTab.Library), rows)
        val moved = listOf(VyoraTab.Library, VyoraTab.Home, VyoraTab.Explore)
        assertEquals(
            listOf(VyoraTab.Library, VyoraTab.Search, VyoraTab.Home, VyoraTab.Explore),
            navStudioOrder(full, moved, radioReplacesSearch = true)
        )
        assertEquals(moved, navStudioOrder(full, moved, radioReplacesSearch = false))
        assertEquals(full, navStudioRows(full, radioReplacesSearch = false))
    }

    @Test
    fun radioOrdinalFollowsLibraryForForwardTransitions() {
        assertTrue(VyoraTab.Radio.ordinal > VyoraTab.Library.ordinal)
        assertTrue(VyoraTab.Radio.ordinal < VyoraTab.Player.ordinal)
    }

    @Test
    fun everySelectableLanguageShipsRadioTabCopy() {
        val selectable = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(selectable, radioTabLocalizationCodes())
        val english = radioTabCopy("en")
        selectable.forEach { code ->
            val copy = radioTabCopy(code)
            assertTrue(code, listOf(copy.tab, copy.forYou, copy.forYouSubtitle, copy.podcastsSubtitle).all(String::isNotBlank))
            if (code != "en") assertNotEquals(code, english.forYouSubtitle, copy.forYouSubtitle)
        }
    }
}
