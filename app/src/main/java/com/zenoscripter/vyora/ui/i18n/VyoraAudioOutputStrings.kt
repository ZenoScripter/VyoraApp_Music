package com.zenoscripter.vyora.ui.i18n

private val overlayKeys = setOf(
    "audioOutputAaudio",
    "audioOutputAaudioSubtitle"
)

internal fun audioOutputLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, overlayKeys)

internal fun audioOutputLocalizationCodes(): Set<String> = supportedLocalizationCodes()
