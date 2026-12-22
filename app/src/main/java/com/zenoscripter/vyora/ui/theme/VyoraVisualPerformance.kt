package com.zenoscripter.vyora.ui.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.zenoscripter.vyora.domain.VyoraVisualPerformance
import com.zenoscripter.vyora.isMemoryConstrainedDevice

@Immutable
data class VyoraVisualCapabilities(
    val decorativeMotion: Boolean,
    val depthTransitions: Boolean,
    val microMotion: Boolean,
    val heavyBlur: Boolean
) {
    companion object {
        val Full = VyoraVisualCapabilities(
            decorativeMotion = true,
            depthTransitions = true,
            microMotion = true,
            heavyBlur = true
        )
    }
}

val LocalVyoraVisualCapabilities = staticCompositionLocalOf { VyoraVisualCapabilities.Full }

fun resolveVisualPerformance(
    selected: VyoraVisualPerformance,
    lowRamDevice: Boolean,
    powerSaveMode: Boolean
): VyoraVisualPerformance = when (selected) {
    VyoraVisualPerformance.Full -> VyoraVisualPerformance.Full
    VyoraVisualPerformance.Smooth -> VyoraVisualPerformance.Smooth
    VyoraVisualPerformance.Auto -> if (lowRamDevice || powerSaveMode) {
        VyoraVisualPerformance.Smooth
    } else {
        VyoraVisualPerformance.Full
    }
}

fun resolveVisualCapabilities(
    selected: VyoraVisualPerformance,
    animationsEnabled: Boolean,
    lowRamDevice: Boolean,
    powerSaveMode: Boolean
): VyoraVisualCapabilities {
    val full = resolveVisualPerformance(selected, lowRamDevice, powerSaveMode) == VyoraVisualPerformance.Full
    val motion = animationsEnabled && full
    return VyoraVisualCapabilities(
        decorativeMotion = motion,
        depthTransitions = motion,
        microMotion = motion,
        heavyBlur = full
    )
}

@Composable
fun rememberVyoraVisualCapabilities(
    selected: VyoraVisualPerformance,
    animationsEnabled: Boolean
): VyoraVisualCapabilities {
    val context = LocalContext.current.applicationContext
    val lowRamDevice = remember(context) { context.isMemoryConstrainedDevice() }
    val powerSaveMode = rememberPowerSaveMode()
    return remember(selected, animationsEnabled, lowRamDevice, powerSaveMode) {
        resolveVisualCapabilities(selected, animationsEnabled, lowRamDevice, powerSaveMode)
    }
}

@Composable
fun rememberPowerSaveMode(): Boolean {
    val context = LocalContext.current.applicationContext
    val powerManager = remember(context) { context.getSystemService(PowerManager::class.java) }
    var powerSave by remember(powerManager) { mutableStateOf(powerManager?.isPowerSaveMode == true) }
    DisposableEffect(context, powerManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                powerSave = powerManager?.isPowerSaveMode == true
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        powerSave = powerManager?.isPowerSaveMode == true
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return powerSave
}
