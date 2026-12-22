package com.zenoscripter.vyora.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

enum class VyoraHapticAction {
    Favorite,
    SeekSnap,
    TrackSwipe,
    Reorder,
    Confirm,
    Transport
}

@Immutable
class VyoraHaptics(
    private val feedback: HapticFeedback?,
    private val enabled: Boolean
) {
    fun perform(action: VyoraHapticAction) {
        if (!enabled) return
        val target = feedback ?: return
        target.performHapticFeedback(typeFor(action))
    }

    private fun typeFor(action: VyoraHapticAction): HapticFeedbackType = when (action) {
        VyoraHapticAction.SeekSnap, VyoraHapticAction.Reorder -> HapticFeedbackType.TextHandleMove
        VyoraHapticAction.Favorite, VyoraHapticAction.TrackSwipe, VyoraHapticAction.Confirm ->
            HapticFeedbackType.LongPress
        VyoraHapticAction.Transport -> HapticFeedbackType.ContextClick
    }

    companion object {
        val Disabled = VyoraHaptics(feedback = null, enabled = false)
    }
}

val LocalVyoraHaptics = staticCompositionLocalOf { VyoraHaptics.Disabled }

@Composable
fun rememberVyoraHaptics(enabled: Boolean): VyoraHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback, enabled) { VyoraHaptics(feedback, enabled) }
}
