package com.zenoscripter.vyora.ui.i18n

internal data class OnboardingArtistCopy(val title: String, val body: String, val empty: String)

internal object VyoraOnboardingArtistStrings {
    fun forCode(code: String): OnboardingArtistCopy =
        VyoraL10n.app(code).memo("onboarding_artist") { p ->
            OnboardingArtistCopy(
                title = p["onboarding_artist_title"],
                body = p["onboarding_artist_body"],
                empty = p["onboarding_artist_empty"]
            )
        }
}
