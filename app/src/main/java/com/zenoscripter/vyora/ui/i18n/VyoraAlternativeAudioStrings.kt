package com.zenoscripter.vyora.ui.i18n

internal val alternativeAudioKeys = setOf(
    "alternativeAudioTitle",
    "alternativeAudioSubtitle",
    "alternativeAudioOff",
    "alternativeAudioAutomatic",
    "alternativeAudioPrefer320",
    "alternativeAudioPreferLossless",
    "qobuzAudioSubtitle"
)

internal fun alternativeAudioLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, alternativeAudioKeys)

internal fun alternativeAudioLocalizationCodes(): Set<String> = supportedLocalizationCodes()
