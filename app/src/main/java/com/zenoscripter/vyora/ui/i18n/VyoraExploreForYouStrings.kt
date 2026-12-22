package com.zenoscripter.vyora.ui.i18n

internal data class ExploreForYouCopy(val title: String, val subtitle: String)

internal fun exploreForYouCopy(code: String): ExploreForYouCopy =
    VyoraL10n.app(code).memo("explore_for_you") { p ->
        ExploreForYouCopy(
            title = p["explore_for_you_title"],
            subtitle = p["explore_for_you_subtitle"]
        )
    }

internal fun exploreForYouLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
