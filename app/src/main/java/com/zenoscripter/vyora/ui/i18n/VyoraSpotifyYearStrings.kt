package com.zenoscripter.vyora.ui.i18n

internal data class SpotifyYearCopy(val topOfYear: String, val topTracks: String)

internal fun spotifyYearCopy(code: String): SpotifyYearCopy =
    VyoraL10n.app(code).memo("spotify_year") { p ->
        SpotifyYearCopy(
            topOfYear = p["spotify_year_top_of_year"],
            topTracks = p["spotify_year_top_tracks"]
        )
    }

internal fun spotifyYearLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
