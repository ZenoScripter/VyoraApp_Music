package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.PlaylistTrackSort

fun PlaylistTrackSort.label(strings: VyoraStrings): String = when (this) {
    PlaylistTrackSort.Custom -> strings.librarySortCustomOrder
    PlaylistTrackSort.TitleAscending -> strings.librarySortAscending
    PlaylistTrackSort.TitleDescending -> strings.librarySortDescending
    PlaylistTrackSort.NewestFirst -> strings.librarySortNewestFirst
    PlaylistTrackSort.OldestFirst -> strings.librarySortOldestFirst
    PlaylistTrackSort.ShortestFirst -> strings.librarySortShortestFirst
    PlaylistTrackSort.LongestFirst -> strings.librarySortLongestFirst
}
