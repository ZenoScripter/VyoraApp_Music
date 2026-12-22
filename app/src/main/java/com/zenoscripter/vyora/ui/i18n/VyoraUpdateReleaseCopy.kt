package com.zenoscripter.vyora.ui.i18n

internal data class VyoraUpdateReleaseCopy(
    val releaseReady: String,
    val releaseFrom: String,
    val releaseTo: String,
    val releaseHighlights: String,
    val releaseProtection: String,
    val releaseProtectionDetail: String
)

private fun updateReleaseCopy(
    ready: String,
    from: String,
    to: String,
    highlights: String,
    protection: String,
    protectionDetail: String
) = VyoraUpdateReleaseCopy(
    releaseReady = ready,
    releaseFrom = from,
    releaseTo = to,
    releaseHighlights = highlights,
    releaseProtection = protection,
    releaseProtectionDetail = protectionDetail
)

internal fun VyoraStrings.updateReleaseCopy(): VyoraUpdateReleaseCopy =
    VyoraL10n.app(code).memo("update_release") { p ->
        VyoraUpdateReleaseCopy(
            releaseReady = p["update_release_release_ready"],
            releaseFrom = p["update_release_release_from"],
            releaseTo = p["update_release_release_to"],
            releaseHighlights = p["update_release_release_highlights"],
            releaseProtection = p["update_release_release_protection"],
            releaseProtectionDetail = p["update_release_release_protection_detail"]
        )
    }

internal fun updateReleaseLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
