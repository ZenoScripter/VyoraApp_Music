package com.zenoscripter.vyora.ui.i18n

fun VyoraStrings.moreByArtist(artist: String): String = moreByArtist(code, artist)

fun moreByArtist(code: String, artist: String): String =
    VyoraL10n.app(code).withText("album_suggestion_more_by_artist", artist.trim())
