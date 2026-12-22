package com.zenoscripter.vyora.ui.tv

import android.content.pm.PackageManager
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tv
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraTvMode
import com.zenoscripter.vyora.ui.SettingsChoiceRow
import com.zenoscripter.vyora.ui.i18n.VyoraL10n
import com.zenoscripter.vyora.ui.i18n.VyoraStrings

@Composable
internal fun tvModeSettingAvailable(interfaceSettings: VyoraInterfaceSettings): Boolean {
    val context = LocalContext.current
    val touchscreen = remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN) }
    return LocalVyoraTvMode.current || interfaceSettings.tvMode != VyoraTvMode.Auto || !touchscreen
}

internal fun LazyListScope.tvModeSettingItem(
    strings: VyoraStrings,
    interfaceSettings: VyoraInterfaceSettings,
    available: Boolean,
    onInterfaceSettings: (VyoraInterfaceSettings) -> Unit
) {
    if (!available) return
    item {
        val text = VyoraL10n.app(strings.code)
        SettingsChoiceRow(
            icon = Icons.Rounded.Tv,
            title = text["tv_mode_title"],
            subtitle = text["tv_mode_subtitle"],
            options = VyoraTvMode.entries.map { it.storageId to text["tv_mode_${it.storageId}"] },
            selected = interfaceSettings.tvMode.storageId,
            onSelect = { value -> onInterfaceSettings(interfaceSettings.copy(tvMode = VyoraTvMode.from(value))) }
        )
    }
}
