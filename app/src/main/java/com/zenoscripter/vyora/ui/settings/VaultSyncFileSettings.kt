package com.zenoscripter.vyora.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import com.zenoscripter.vyora.domain.VyoraVaultStatus
import com.zenoscripter.vyora.domain.VaultSyncFileAction
import com.zenoscripter.vyora.domain.VaultSyncFileState
import com.zenoscripter.vyora.ui.SettingsButton
import com.zenoscripter.vyora.ui.SettingsGroupCollector
import com.zenoscripter.vyora.ui.SettingsInfoCard
import com.zenoscripter.vyora.ui.SettingsSectionLabel
import com.zenoscripter.vyora.ui.formatVaultTimestamp
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.vaultSyncFileCopy

internal fun SettingsGroupCollector.vaultSyncFileItems(
    strings: VyoraStrings,
    state: VaultSyncFileState,
    vaultStatus: VyoraVaultStatus,
    onAction: (VaultSyncFileAction) -> Unit
) {
    val copy = strings.vaultSyncFileCopy()
    standaloneItem { SettingsSectionLabel(copy.section) }
    item {
        SettingsInfoCard(icon = Icons.Rounded.CloudSync, title = copy.title, subtitle = copy.steps)
    }
    if (state.uri == null) {
        item {
            SettingsButton(
                icon = Icons.Rounded.CloudSync,
                title = copy.create,
                subtitle = copy.createSubtitle,
                onClick = { onAction(VaultSyncFileAction.Create) }
            )
        }
        item {
            SettingsButton(
                icon = Icons.Rounded.Link,
                title = copy.useExisting,
                subtitle = copy.useExistingSubtitle,
                onClick = { onAction(VaultSyncFileAction.UseExisting) }
            )
        }
        return
    }
    item {
        SettingsInfoCard(
            icon = if (state.accessLost) Icons.Rounded.CloudOff else Icons.Rounded.CloudSync,
            title = state.displayName.ifBlank { copy.title },
            subtitle = when {
                state.accessLost -> copy.accessLost
                !state.writesEnabled -> copy.paused
                state.lastWriteAtMs > 0L -> copy.updated(formatVaultTimestamp(state.lastWriteAtMs, strings.code))
                else -> copy.neverUpdated
            }
        )
    }
    if (state.accessLost) {
        item {
            SettingsButton(
                icon = Icons.Rounded.Link,
                title = copy.useExisting,
                subtitle = copy.useExistingSubtitle,
                onClick = { onAction(VaultSyncFileAction.UseExisting) }
            )
        }
    } else {
        item {
            SettingsButton(
                icon = Icons.Rounded.Refresh,
                title = if (vaultStatus == VyoraVaultStatus.Running) strings.vaultBusy else copy.updateNow,
                subtitle = copy.updateNowSubtitle,
                enabled = vaultStatus != VyoraVaultStatus.Running,
                onClick = { onAction(VaultSyncFileAction.UpdateNow) }
            )
        }
        item {
            SettingsButton(
                icon = Icons.Rounded.History,
                title = copy.restore,
                subtitle = copy.restoreSubtitle,
                onClick = { onAction(VaultSyncFileAction.Restore) }
            )
        }
    }
    item {
        SettingsButton(
            icon = Icons.Rounded.LinkOff,
            title = copy.unlink,
            subtitle = copy.unlinkSubtitle,
            onClick = { onAction(VaultSyncFileAction.Unlink) }
        )
    }
}
