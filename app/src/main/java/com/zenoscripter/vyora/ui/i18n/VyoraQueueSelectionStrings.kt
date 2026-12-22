package com.zenoscripter.vyora.ui.i18n

internal val queueSelectionKeys: Set<String> = linkedSetOf(
    "selectAll",
    "removeFromQueue",
    "selectTrack",
    "deselectTrack"
)

internal fun queueSelectionLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, queueSelectionKeys)

internal fun queueSelectionLocalizationCodes(): Set<String> = supportedLocalizationCodes()
