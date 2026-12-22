package com.zenoscripter.vyora.ui.i18n

internal data class SearchBrowseCopy(
    val browseTitle: String,
    val newReleasesDetail: String,
    val moodsAndGenres: String,
    val vyoraPicks: String
)

internal fun searchBrowseCopy(code: String): SearchBrowseCopy =
    VyoraL10n.app(code).memo("search_browse") { p ->
        SearchBrowseCopy(
            browseTitle = p["search_browse_browse_title"],
            newReleasesDetail = p["search_browse_new_releases_detail"],
            moodsAndGenres = p["search_browse_moods_and_genres"],
            vyoraPicks = p["search_browse_vyora_picks"]
        )
    }

internal fun searchBrowseLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
