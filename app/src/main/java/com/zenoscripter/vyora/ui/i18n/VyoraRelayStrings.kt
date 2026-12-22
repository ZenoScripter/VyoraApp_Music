package com.zenoscripter.vyora.ui.i18n

internal val relayKeyOrder = listOf(
    "relayTitle",
    "relaySubtitle",
    "relayThisDevice",
    "relayPlayingHere",
    "relayPlayingOn",
    "relayNearby",
    "relaySearching",
    "relayNoDevices",
    "relayOffline",
    "relayConnecting",
    "relayReconnecting",
    "relayConnected",
    "relayControl",
    "relayTransfer",
    "relayTakeHere",
    "relayDisconnect",
    "relayPairingTitle",
    "relayPairingBody",
    "relayPairingCode",
    "relayAllow",
    "relayDeny",
    "relayPairingWaiting",
    "relayPairingWaitingBody",
    "relayVisible",
    "relayVisibleBody",
    "relayDeviceName",
    "relayTrusted",
    "relayRevoke",
    "relayNoTrusted",
    "relayControllers",
    "relayLibrary",
    "relayLibrarySearch",
    "relayLibraryEmpty",
    "relayQueue",
    "relayVolume",
    "relayNothingPlaying",
    "relayNoticeTransferFailed",
    "relayNoticeSkipped",
    "relayNoticeNothing",
    "relayNoticeDenied",
    "relayNoticeBusy",
    "relayNoticeIdentity",
    "relayNoticeRevoked",
    "relayNoticeLost",
    "relayLoadMore",
    "relayPermissionBody",
    "relayPermissionAction"
)

internal val relayKeys: Set<String> = relayKeyOrder.toSet()

internal fun relayLocalizationEntries(code: String): Map<String, String> =
    coreOverlayEntries(code, relayKeyOrder)

internal fun relayText(template: String, device: String = "", count: Int = 0): String =
    template.replace("{device}", device).replace("{count}", count.toString())

internal val VyoraStrings.relayTitle: String get() = value("relayTitle")
internal val VyoraStrings.relaySubtitle: String get() = value("relaySubtitle")
internal val VyoraStrings.relayThisDevice: String get() = value("relayThisDevice")
internal val VyoraStrings.relayPlayingHere: String get() = value("relayPlayingHere")
internal val VyoraStrings.relayPlayingOn: String get() = value("relayPlayingOn")
internal val VyoraStrings.relayNearby: String get() = value("relayNearby")
internal val VyoraStrings.relaySearching: String get() = value("relaySearching")
internal val VyoraStrings.relayNoDevices: String get() = value("relayNoDevices")
internal val VyoraStrings.relayOffline: String get() = value("relayOffline")
internal val VyoraStrings.relayConnecting: String get() = value("relayConnecting")
internal val VyoraStrings.relayReconnecting: String get() = value("relayReconnecting")
internal val VyoraStrings.relayConnected: String get() = value("relayConnected")
internal val VyoraStrings.relayControl: String get() = value("relayControl")
internal val VyoraStrings.relayTransfer: String get() = value("relayTransfer")
internal val VyoraStrings.relayTakeHere: String get() = value("relayTakeHere")
internal val VyoraStrings.relayDisconnect: String get() = value("relayDisconnect")
internal val VyoraStrings.relayPairingTitle: String get() = value("relayPairingTitle")
internal val VyoraStrings.relayPairingBody: String get() = value("relayPairingBody")
internal val VyoraStrings.relayPairingCode: String get() = value("relayPairingCode")
internal val VyoraStrings.relayAllow: String get() = value("relayAllow")
internal val VyoraStrings.relayDeny: String get() = value("relayDeny")
internal val VyoraStrings.relayPairingWaiting: String get() = value("relayPairingWaiting")
internal val VyoraStrings.relayPairingWaitingBody: String get() = value("relayPairingWaitingBody")
internal val VyoraStrings.relayVisible: String get() = value("relayVisible")
internal val VyoraStrings.relayVisibleBody: String get() = value("relayVisibleBody")
internal val VyoraStrings.relayDeviceName: String get() = value("relayDeviceName")
internal val VyoraStrings.relayTrusted: String get() = value("relayTrusted")
internal val VyoraStrings.relayRevoke: String get() = value("relayRevoke")
internal val VyoraStrings.relayNoTrusted: String get() = value("relayNoTrusted")
internal val VyoraStrings.relayControllers: String get() = value("relayControllers")
internal val VyoraStrings.relayLibrary: String get() = value("relayLibrary")
internal val VyoraStrings.relayLibrarySearch: String get() = value("relayLibrarySearch")
internal val VyoraStrings.relayLibraryEmpty: String get() = value("relayLibraryEmpty")
internal val VyoraStrings.relayQueue: String get() = value("relayQueue")
internal val VyoraStrings.relayVolume: String get() = value("relayVolume")
internal val VyoraStrings.relayNothingPlaying: String get() = value("relayNothingPlaying")
internal val VyoraStrings.relayNoticeTransferFailed: String get() = value("relayNoticeTransferFailed")
internal val VyoraStrings.relayNoticeSkipped: String get() = value("relayNoticeSkipped")
internal val VyoraStrings.relayNoticeNothing: String get() = value("relayNoticeNothing")
internal val VyoraStrings.relayNoticeDenied: String get() = value("relayNoticeDenied")
internal val VyoraStrings.relayNoticeBusy: String get() = value("relayNoticeBusy")
internal val VyoraStrings.relayNoticeIdentity: String get() = value("relayNoticeIdentity")
internal val VyoraStrings.relayNoticeRevoked: String get() = value("relayNoticeRevoked")
internal val VyoraStrings.relayNoticeLost: String get() = value("relayNoticeLost")
internal val VyoraStrings.relayLoadMore: String get() = value("relayLoadMore")
internal val VyoraStrings.relayPermissionBody: String get() = value("relayPermissionBody")
internal val VyoraStrings.relayPermissionAction: String get() = value("relayPermissionAction")
