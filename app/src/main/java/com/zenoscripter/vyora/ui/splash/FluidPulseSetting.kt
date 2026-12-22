package com.zenoscripter.vyora.ui.splash

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.ui.SettingsToggle
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.VisualCraftText
import com.zenoscripter.vyora.ui.i18n.visualCraftCopy

internal fun LazyListScope.startupAnimationSettingItem(
    strings: VyoraStrings,
    interfaceSettings: VyoraInterfaceSettings,
    onInterfaceSettings: (VyoraInterfaceSettings) -> Unit
) {
    item {
        val craft = strings.visualCraftCopy
        SettingsToggle(
            icon = Icons.Rounded.AutoAwesome,
            title = craft[VisualCraftText.StartupAnimation],
            subtitle = craft[VisualCraftText.StartupAnimationSubtitle],
            checked = interfaceSettings.startupAnimation,
            onCheckedChange = { onInterfaceSettings(interfaceSettings.copy(startupAnimation = it)) }
        )
    }
}
