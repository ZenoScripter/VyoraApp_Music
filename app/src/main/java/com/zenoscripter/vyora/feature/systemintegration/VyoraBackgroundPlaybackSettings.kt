package com.zenoscripter.vyora.feature.systemintegration

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

internal fun vyoraBackgroundSettingsComponents(family: VyoraDeviceFamily): List<ComponentName> = when (family) {
    VyoraDeviceFamily.XIAOMI -> listOf(
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
    )
    VyoraDeviceFamily.OPLUS -> listOf(
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
        ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity")
    )
    VyoraDeviceFamily.VIVO -> listOf(
        ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
        ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")
    )
    VyoraDeviceFamily.SAMSUNG -> listOf(
        ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")
    )
    VyoraDeviceFamily.HONOR -> listOf(
        ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
        ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")
    )
    VyoraDeviceFamily.GOOGLE,
    VyoraDeviceFamily.GENERIC -> emptyList()
}

internal fun openVyoraBackgroundPlaybackSettings(context: Context, family: VyoraDeviceFamily): Boolean {
    val candidates = vyoraBackgroundSettingsComponents(family).map { component ->
        Intent().setComponent(component)
    } + Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    return candidates.any { intent ->
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
