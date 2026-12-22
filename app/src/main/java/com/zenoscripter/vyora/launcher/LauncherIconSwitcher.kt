package com.zenoscripter.vyora.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.DrawableRes
import com.zenoscripter.vyora.R
import com.zenoscripter.vyora.domain.VyoraAppIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal object LauncherIconSwitcher {

    private const val NAMESPACE = "com.zenoscripter.vyora"
    private val lock = Mutex()
    private val selectionState = MutableStateFlow<VyoraAppIcon?>(null)

    val selection: StateFlow<VyoraAppIcon?> = selectionState.asStateFlow()

    fun aliasClassName(icon: VyoraAppIcon): String =
        if (icon.isDefault) "$NAMESPACE.diagnostics.VyoraLauncherActivity" else "$NAMESPACE.launcher.LauncherIcon${icon.name}"

    @DrawableRes
    fun iconRes(icon: VyoraAppIcon): Int = when (icon) {
        VyoraAppIcon.Aurora -> R.mipmap.ic_launcher
        VyoraAppIcon.Midnight -> R.mipmap.ic_launcher_midnight
        VyoraAppIcon.Daylight -> R.mipmap.ic_launcher_daylight
        VyoraAppIcon.Onyx -> R.mipmap.ic_launcher_onyx
        VyoraAppIcon.Porcelain -> R.mipmap.ic_launcher_porcelain
        VyoraAppIcon.Graphite -> R.mipmap.ic_launcher_graphite
        VyoraAppIcon.Ocean -> R.mipmap.ic_launcher_ocean
        VyoraAppIcon.Forest -> R.mipmap.ic_launcher_forest
        VyoraAppIcon.Ember -> R.mipmap.ic_launcher_ember
        VyoraAppIcon.Rose -> R.mipmap.ic_launcher_rose
        VyoraAppIcon.Violet -> R.mipmap.ic_launcher_violet
        VyoraAppIcon.Gold -> R.mipmap.ic_launcher_gold
    }

    fun applyTaskIcon(activity: Activity, icon: VyoraAppIcon) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityManager.TaskDescription.Builder().setIcon(iconRes(icon)).build()
        } else {
            @Suppress("DEPRECATION")
            ActivityManager.TaskDescription(null, iconRes(icon))
        }
        activity.setTaskDescription(description)
    }

    suspend fun current(context: Context): VyoraAppIcon = withContext(Dispatchers.IO) {
        lock.withLock { selectedIcon(readStates(context)).also { selectionState.value = it } }
    }

    suspend fun select(context: Context, icon: VyoraAppIcon): VyoraAppIcon = withContext(Dispatchers.IO + NonCancellable) {
        lock.withLock {
            if (!isApplied(readStates(context), icon)) apply(context, icon)
            selectionState.value = icon
            icon
        }
    }

    suspend fun reconcile(context: Context): VyoraAppIcon = withContext(Dispatchers.IO + NonCancellable) {
        lock.withLock {
            val states = readStates(context)
            val selected = selectedIcon(states)
            if (!isApplied(states, selected)) apply(context, selected)
            selectionState.value = selected
            selected
        }
    }

    internal fun selectedIcon(states: Map<VyoraAppIcon, Int>): VyoraAppIcon =
        VyoraAppIcon.entries.firstOrNull { icon ->
            !icon.isDefault && states[icon] == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } ?: VyoraAppIcon.Default

    internal fun isApplied(states: Map<VyoraAppIcon, Int>, target: VyoraAppIcon): Boolean =
        VyoraAppIcon.entries.all { icon -> isEffectivelyEnabled(icon, states[icon]) == (icon == target) }

    internal fun plan(target: VyoraAppIcon): List<Pair<VyoraAppIcon, Int>> =
        VyoraAppIcon.entries
            .map { icon ->
                icon to when {
                    icon == target && icon.isDefault -> PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                    icon == target -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    icon.isDefault -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else -> PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                }
            }
            .sortedBy { (icon, _) -> if (icon == target) 0 else 1 }

    private fun isEffectivelyEnabled(icon: VyoraAppIcon, state: Int?): Boolean = when (state) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, null -> icon.isDefault
        else -> false
    }

    private fun component(context: Context, icon: VyoraAppIcon) = ComponentName(context.packageName, aliasClassName(icon))

    private fun readStates(context: Context): Map<VyoraAppIcon, Int> {
        val packageManager = context.packageManager
        return VyoraAppIcon.entries.associateWith { icon ->
            packageManager.getComponentEnabledSetting(component(context, icon))
        }
    }

    private fun apply(context: Context, target: VyoraAppIcon) {
        val packageManager = context.packageManager
        val steps = plan(target)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.setComponentEnabledSettings(
                steps.map { (icon, state) ->
                    PackageManager.ComponentEnabledSetting(component(context, icon), state, PackageManager.DONT_KILL_APP)
                }
            )
        } else {
            steps.forEach { (icon, state) ->
                packageManager.setComponentEnabledSetting(component(context, icon), state, PackageManager.DONT_KILL_APP)
            }
        }
        check(isApplied(readStates(context), target)) { "Launcher icon ${target.id} was not applied" }
    }
}
