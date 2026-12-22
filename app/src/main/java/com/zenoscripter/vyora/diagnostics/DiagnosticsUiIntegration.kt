package com.zenoscripter.vyora.diagnostics

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.zenoscripter.vyora.ui.SettingsButton
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.supportCopy
import com.zenoscripter.vyora.viewmodel.VyoraUiState

@Composable
internal fun CrashReportsSettingsEntry() {
    val words = supportCopy(LocalVyoraStrings.current.code)
    val context = LocalContext.current
    SettingsButton(Icons.Rounded.Description, words.reports, words.reportsSubtitle) {
        context.startActivity(Intent(context, CrashReportsActivity::class.java)
            .putExtra(CrashReportsActivity.EXTRA_PRESENTATION, CrashReporting.presentation.encode()))
    }
}

@Composable
internal fun DiagnosticContextEffect(state: VyoraUiState) {
    val overlay = when {
        state.showSettings -> "Settings"
        state.showLyrics -> "Lyrics"
        state.showQueue -> "Queue"
        state.showArtist -> "Artist"
        state.showAlbum -> "Album"
        else -> null
    }
    val screen = overlay?.let { "$it over ${state.selectedTab.name}" } ?: state.selectedTab.name
    val skin = state.interfaceSettings.skin.name
    val palette = com.zenoscripter.vyora.ui.theme.VyoraActivePalette
    val presentation = remember(state.languageCode, state.interfaceSettings.fontPreset, state.animationsEnabled, palette) {
        CrashPresentation(state.languageCode, state.interfaceSettings.fontPreset.name, state.animationsEnabled, palette.isLight,
            listOf(palette.black, palette.ink, palette.panel, palette.panelSoft, palette.cyan, palette.blue, palette.violet,
                palette.pink, palette.orange, palette.text, palette.muted, palette.outline).map { it.toArgb() })
    }
    LaunchedEffect(screen, skin, presentation) { CrashReporting.updateContext(screen, skin, presentation) }
}
