package com.zenoscripter.vyora.ui.i18n

enum class MusicExperienceText {
    RewindSubtitle, Chapters, Coverage, Private, HealthTitle, HealthSubtitle,
    Scan, Issues, Repair, RepairBody, Missing, Empty, Unreadable, Incomplete,
    Permission, Unavailable, ScanHint, ActiveDays
}

fun VyoraStrings.musicExperience(key: MusicExperienceText): String =
    VyoraL10n.app(code)[VyoraL10n.camelToXmlKey("music_experience", key.name)]
