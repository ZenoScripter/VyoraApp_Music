package com.zenoscripter.vyora.ui.i18n

internal data class OnboardingIntroDiscoveryCopy(val title: String, val body: String)

internal object VyoraOnboardingIntroStrings {
    fun forCode(code: String): OnboardingIntroDiscoveryCopy =
        VyoraL10n.app(code).memo("onboarding_intro") { p ->
            OnboardingIntroDiscoveryCopy(
                title = p["onboarding_intro_title"],
                body = p["onboarding_intro_body"]
            )
        }
}
