package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraAudioPresets

data class PlaylistImportCopy(
    val title: String,
    val subtitle: String,
    val action: String,
    val body: String,
    val placeholder: String,
    val note: String,
    val cancel: String
)

fun VyoraStrings.playlistImportCopy(): PlaylistImportCopy =
    VyoraL10n.app(code).memo("playlist_import_copy") { p ->
        PlaylistImportCopy(
            title = p["playlist_import_copy_title"],
            subtitle = p["playlist_import_copy_subtitle"],
            action = p["playlist_import_copy_action"],
            body = p["playlist_import_copy_body"],
            placeholder = p["playlist_import_copy_placeholder"],
            note = p["playlist_import_copy_note"],
            cancel = p["playlist_import_copy_cancel"]
        )
    }

fun VyoraStrings.localizedAudioPresetLabel(presetId: String, fallback: String): String {
    val labels = VyoraL10n.app(code)
    val deviceTune = { labels["audio_preset_device_tune"] }
    return when (presetId) {
        VyoraAudioPresets.ROCK -> labels["audio_preset_rock"]
        VyoraAudioPresets.POP -> labels["audio_preset_pop"]
        VyoraAudioPresets.ELECTRONIC -> labels["audio_preset_electronic"]
        VyoraAudioPresets.JAZZ -> labels["audio_preset_jazz"]
        VyoraAudioPresets.ACOUSTIC -> labels["audio_preset_acoustic"]
        VyoraAudioPresets.CLASSICAL -> labels["audio_preset_classical"]
        VyoraAudioPresets.AIRPODS_PRO -> "AirPods Pro · ${deviceTune()}"
        VyoraAudioPresets.SONY_XM4 -> "Sony WH-1000XM4 · ${deviceTune()}"
        VyoraAudioPresets.SONY_XM5 -> "Sony WH-1000XM5 · ${deviceTune()}"
        VyoraAudioPresets.SENNHEISER_HD600 -> "Sennheiser HD600 · ${deviceTune()}"
        else -> fallback
    }
}
