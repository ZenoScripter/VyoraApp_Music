package com.zenoscripter.vyora.ui.i18n

internal data class SavedPlaylistCopy(
    val save: String,
    val remove: String,
    val section: String
)

internal fun savedPlaylistCopy(code: String): SavedPlaylistCopy =
    VyoraL10n.app(code).memo("saved_playlist") { p ->
        SavedPlaylistCopy(
            save = p["saved_playlist_save"],
            remove = p["saved_playlist_remove"],
            section = p["saved_playlist_section"]
        )
    }

internal fun savedPlaylistLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
