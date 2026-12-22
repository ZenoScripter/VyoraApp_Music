package com.zenoscripter.vyora.ui.i18n

internal data class OnboardingAppearanceCopy(
    val title: String,
    val body: String,
    val dark: String,
    val darkBody: String,
    val light: String,
    val lightBody: String,
    val footnote: String
)

internal object VyoraOnboardingAppearanceStrings {
    fun forCode(code: String): OnboardingAppearanceCopy =
        VyoraL10n.app(code).memo("onboarding_appearance") { p ->
            OnboardingAppearanceCopy(
                title = p["onboarding_appearance_title"],
                body = p["onboarding_appearance_body"],
                dark = p["onboarding_appearance_dark"],
                darkBody = p["onboarding_appearance_dark_body"],
                light = p["onboarding_appearance_light"],
                lightBody = p["onboarding_appearance_light_body"],
                footnote = p["onboarding_appearance_footnote"]
            )
        }
}
