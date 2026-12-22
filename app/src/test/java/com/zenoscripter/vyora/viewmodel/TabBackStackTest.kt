package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.domain.VyoraTab
import org.junit.Assert.assertEquals
import org.junit.Test

class TabBackStackTest {
    private val history = TabBackStack()

    @Test
    fun `back from empty search after collapsing player returns to the previous tab`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)
        history.rememberTransition(VyoraTab.Player, VyoraTab.Search)

        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Search))
    }

    @Test
    fun `collapsing player preserves the earlier navigation order`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Explore)
        history.rememberTransition(VyoraTab.Explore, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)
        history.rememberTransition(VyoraTab.Player, VyoraTab.Search)

        assertEquals(VyoraTab.Explore, history.pop(VyoraTab.Search))
        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Explore))
    }

    @Test
    fun `repeated player expansions never reinsert the player on back`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        repeat(20) {
            history.rememberTransition(VyoraTab.Search, VyoraTab.Player)
            history.rememberTransition(VyoraTab.Player, VyoraTab.Search)
        }

        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Search))
        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Home))
    }

    @Test
    fun `switching from player to another tab returns to its original tab`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)
        history.rememberTransition(VyoraTab.Player, VyoraTab.Library)

        assertEquals(VyoraTab.Search, history.pop(VyoraTab.Library))
        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Search))
    }

    @Test
    fun `system back from player still returns to the tab underneath`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)

        assertEquals(VyoraTab.Search, history.pop(VyoraTab.Player))
        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Search))
    }

    @Test
    fun `reselecting current tab preserves back history`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Search)

        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Search))
    }

    @Test
    fun `back from search results returns to search start before leaving the tab`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)
        history.rememberTransition(VyoraTab.Player, VyoraTab.Search)

        assertEquals(TabBackAction.ClearSearch, history.back(VyoraTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VyoraTab.Home), history.back(VyoraTab.Search, ""))
    }

    @Test
    fun `returning to search start preserves the previous browsing screen`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Explore)
        history.rememberTransition(VyoraTab.Explore, VyoraTab.Search)

        assertEquals(TabBackAction.ClearSearch, history.back(VyoraTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VyoraTab.Explore), history.back(VyoraTab.Search, ""))
    }

    @Test
    fun `back from player preserves the search results underneath`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Player)

        assertEquals(TabBackAction.ShowTab(VyoraTab.Search), history.back(VyoraTab.Player, "da dio"))
        assertEquals(TabBackAction.ClearSearch, history.back(VyoraTab.Search, "da dio"))
        assertEquals(TabBackAction.ShowTab(VyoraTab.Home), history.back(VyoraTab.Search, ""))
    }

    @Test
    fun `saved search query does not intercept back from another tab`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Library)

        assertEquals(TabBackAction.ShowTab(VyoraTab.Search), history.back(VyoraTab.Library, "da dio"))
    }

    @Test
    fun `blank search returns to the previous tab without another clear step`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Explore)
        history.rememberTransition(VyoraTab.Explore, VyoraTab.Search)

        assertEquals(TabBackAction.ShowTab(VyoraTab.Explore), history.back(VyoraTab.Search, "  "))
    }

    @Test
    fun `ordinary tab navigation keeps the most recent distinct destinations`() {
        history.rememberTransition(VyoraTab.Home, VyoraTab.Search)
        history.rememberTransition(VyoraTab.Search, VyoraTab.Explore)
        history.rememberTransition(VyoraTab.Explore, VyoraTab.Search)

        assertEquals(VyoraTab.Explore, history.pop(VyoraTab.Search))
        assertEquals(VyoraTab.Home, history.pop(VyoraTab.Explore))
    }
}
