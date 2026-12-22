package com.zenoscripter.vyora.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.zenoscripter.vyora.data.VyoraPreferences
import com.zenoscripter.vyora.ui.SettingsToggle
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.liveRadioSongArtworkCopy

@Composable
internal fun LiveRadioSongArtworkSettingsPanel() {
    val context = LocalContext.current
    val strings = LocalVyoraStrings.current
    val copy = remember(strings.code) { liveRadioSongArtworkCopy(strings.code) }
    val preferences = remember(context) { VyoraPreferences(context.applicationContext) }
    var enabled by remember { mutableStateOf(preferences.liveRadioSongArtwork()) }
    SettingsToggle(
        icon = Icons.Rounded.Radio,
        title = copy.title,
        subtitle = copy.subtitle,
        checked = enabled,
        onCheckedChange = { checked ->
            preferences.setLiveRadioSongArtwork(checked)
            com.zenoscripter.vyora.player.PlaybackService.setLiveRadioSongArtworkEnabled(checked)
            enabled = checked
        }
    )
}
