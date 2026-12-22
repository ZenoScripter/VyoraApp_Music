package com.zenoscripter.vyora.ui.i18n

enum class SmartAudioText {
    SmartTitle, SmartSubtitle, SmartAutomatic, SmartAutomaticHint, SmartOff, SmartOn, SmartCount, SmartProfileActive,
    SmartPlayingHere, SmartConnected, SmartRemembered, SmartNoProfile, SmartDeviceType, SmartEqualizer, SmartPreamp,
    SmartReplayGainOverride, SmartReset, SmartSave,
    EqKeepGlobal, EqOff, EqPreset, EqAutoEq,
    CategorySpeaker, CategoryWired, CategoryBluetoothHeadphones, CategoryBluetoothSpeaker, CategoryUsb, CategoryCar, CategoryOther,
    ReplayGainTrack, ReplayGainAlbum, ReplayGainSmart,
    NightTitle, NightSubtitle, NightLight, NightBalanced, NightIntense, NightDeep, NightCurve, NightCompressionNow, NightIdle,
    NightAdvanced, NightThreshold, NightRatio, NightAttack, NightRelease, NightMakeup, NightTrim, NightCastNote,
    ChaptersTitle, ChaptersOpen, ChaptersCount, ChaptersLeft, ChaptersFollow, ChaptersFromVideo, ChaptersFromDescription,
    LyricsTitle, LyricsHint, LyricsIntro, LyricsTip, LyricsTooShort, LyricsSearching, LyricsNoMatch, LyricsNoMatchHint,
    LyricsUnavailable, LyricsRetry, LyricsExact, LyricsHigh, LyricsPossible, LyricsUnverified, LyricsUnverifiedBanner,
    LyricsRemix, LyricsCover, LyricsLive, LyricsKaraoke
}

class SmartAudioCopy internal constructor(private val values: List<String>) {
    operator fun get(key: SmartAudioText): String = values[key.ordinal]
}

internal fun smartAudioCopy(code: String): SmartAudioCopy =
    VyoraL10n.app(code).memo("smart_audio") { p ->
        SmartAudioCopy(SmartAudioText.entries.map { p[VyoraL10n.camelToXmlKey("smart_audio", it.name)] })
    }

internal fun smartAudioLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal fun smartAudioRawEntries(code: String): List<String> = smartAudioCopy(code).let { copy -> SmartAudioText.entries.map { copy[it] } }
