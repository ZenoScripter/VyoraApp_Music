package com.zenoscripter.vyora.ui.i18n

private val systemActionOverlayKeys: Set<String> = linkedSetOf(
    "sleepTimer",
    "sleepTimerEndOfTrack",
    "sleepTimerCancel",
    "sleepTimerCancelled",
    "sleepTimerRemaining",
    "recognitionListening",
    "recognitionProcessing",
    "recognitionTapToListen"
)

internal fun systemActionLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, systemActionOverlayKeys)
