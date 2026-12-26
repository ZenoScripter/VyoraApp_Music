package com.zenoscripter.vyora.ui

internal enum class OnboardingStep {
    Intro,
    Language,
    Appearance,
    Profile,
    Taste,
    Account,
    YoutubeMusic;

    fun next(): OnboardingStep = when (this) {
        Intro -> Language
        Language -> Appearance
        Appearance -> Taste
        Profile -> Taste
        Taste -> Account
        Account -> YoutubeMusic
        YoutubeMusic -> YoutubeMusic
    }

    fun previous(): OnboardingStep = when (this) {
        Intro -> Intro
        Language -> Intro
        Appearance -> Language
        Profile -> Appearance
        Taste -> Appearance
        Account -> Taste
        YoutubeMusic -> Account
    }
}

internal fun onboardingPrimaryEnabled(
    step: OnboardingStep,
    selectedTasteCount: Int
): Boolean = step != OnboardingStep.Taste || selectedTasteCount >= 3

internal fun onboardingShowsChrome(step: OnboardingStep): Boolean = step != OnboardingStep.Intro

internal fun onboardingProgressSteps(): List<OnboardingStep> =
    OnboardingStep.entries.filter { it != OnboardingStep.Profile && onboardingShowsChrome(it) }

internal fun onboardingProgressIndex(step: OnboardingStep): Int =
    onboardingProgressSteps().indexOf(step).coerceAtLeast(0)

internal fun preserveProfileNameInput(input: String): String = input
