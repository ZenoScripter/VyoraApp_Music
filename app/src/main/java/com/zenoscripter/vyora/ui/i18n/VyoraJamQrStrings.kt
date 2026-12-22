package com.zenoscripter.vyora.ui.i18n

internal val jamQrKeys = setOf(
    "jamScanQr",
    "jamScanToJoin",
    "jamCopyInvite",
    "jamInviteCopied",
    "jamScannerUnavailable",
    "jamQrUnavailable"
)

internal val VyoraStrings.jamScanQr: String get() = value("jamScanQr")
internal val VyoraStrings.jamScanToJoin: String get() = value("jamScanToJoin")
internal val VyoraStrings.jamCopyInvite: String get() = value("jamCopyInvite")
internal val VyoraStrings.jamInviteCopied: String get() = value("jamInviteCopied")
internal val VyoraStrings.jamScannerUnavailable: String get() = value("jamScannerUnavailable")
internal val VyoraStrings.jamQrUnavailable: String get() = value("jamQrUnavailable")

internal fun jamQrLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, jamQrKeys)
