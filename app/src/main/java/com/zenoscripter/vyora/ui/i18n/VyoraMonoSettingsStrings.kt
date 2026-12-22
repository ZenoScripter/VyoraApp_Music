package com.zenoscripter.vyora.ui.i18n

internal data class MonoSettingsCopy(
    val jamHeadline: String,
    val jamLiveSession: String,
    val jamInvite: String,
    val jamInviteHint: String,
    val jamRadar: String
)

internal object VyoraMonoSettingsStrings {
    fun forCode(code: String): MonoSettingsCopy =
        VyoraL10n.app(code).memo("mono_settings") { p ->
            MonoSettingsCopy(
                jamHeadline = p["mono_settings_jam_headline"],
                jamLiveSession = p["mono_settings_jam_live_session"],
                jamInvite = p["mono_settings_jam_invite"],
                jamInviteHint = p["mono_settings_jam_invite_hint"],
                jamRadar = p["mono_settings_jam_radar"]
            )
        }
}
