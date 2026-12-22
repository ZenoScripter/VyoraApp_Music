package com.zenoscripter.vyora.ui.iconstudio

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zenoscripter.vyora.ui.SettingsButton
import com.zenoscripter.vyora.ui.SettingsStudioEntry
import com.zenoscripter.vyora.ui.i18n.IconStudioText
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.iconStudioCopy
import com.zenoscripter.vyora.ui.theme.VyoraBlue

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun iconStudioEntry(context: Context, strings: VyoraStrings): SettingsStudioEntry =
    SettingsStudioEntry(
        id = "icon",
        title = strings.iconStudioCopy[IconStudioText.Title],
        icon = Icons.Rounded.Apps,
        accent = VyoraBlue,
        shape = MaterialShapes.Square
    ) {
        context.startActivity(IconStudioActivity.intent(context))
    }

@Composable
internal fun IconStudioSettingsButton() {
    val context = LocalContext.current
    val copy = LocalVyoraStrings.current.iconStudioCopy
    SettingsButton(icon = Icons.Rounded.Apps, title = copy[IconStudioText.Title], subtitle = copy[IconStudioText.Intro]) {
        context.startActivity(IconStudioActivity.intent(context))
    }
}
