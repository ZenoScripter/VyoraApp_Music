package com.zenoscripter.vyora.ui.i18n

internal data class LiveRadioSongArtworkCopy(
    val title: String,
    val subtitle: String
)

internal fun liveRadioSongArtworkCopy(code: String): LiveRadioSongArtworkCopy =
    VyoraL10n.app(code).memo("live_radio_song_artwork") { p ->
        LiveRadioSongArtworkCopy(
            title = p["live_radio_song_artwork_title"],
            subtitle = p["live_radio_song_artwork_subtitle"]
        )
    }

internal fun liveRadioSongArtworkLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
