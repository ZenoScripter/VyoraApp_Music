package com.zenoscripter.vyora.ui.i18n

internal data class AdvancedPrefetchCopy(
    val title: String,
    val description: String,
    val off: String,
    private val tracksTemplate: String
) {
    fun tracks(count: Int): String = tracksTemplate.replace("{count}", count.toString())
}

internal fun advancedPrefetchCopy(code: String): AdvancedPrefetchCopy =
    VyoraL10n.app(code).memo("advanced_prefetch") { p ->
        AdvancedPrefetchCopy(
            title = p["advanced_prefetch_title"],
            description = p["advanced_prefetch_description"],
            off = p["advanced_prefetch_off"],
            tracksTemplate = p["advanced_prefetch_tracks_template"]
        )
    }

internal fun advancedPrefetchLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal data class AdvancedPrefetchMobileDataCopy(
    val title: String,
    val description: String
)

internal fun advancedPrefetchMobileDataCopy(code: String): AdvancedPrefetchMobileDataCopy =
    VyoraL10n.app(code).memo("advanced_prefetch_mobile") { p ->
        AdvancedPrefetchMobileDataCopy(
            title = p["advanced_prefetch_mobile_title"],
            description = p["advanced_prefetch_mobile_description"]
        )
    }

internal fun advancedPrefetchMobileDataLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
