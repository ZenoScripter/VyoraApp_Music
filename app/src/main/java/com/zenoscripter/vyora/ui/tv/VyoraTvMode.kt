package com.zenoscripter.vyora.ui.tv

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.RippleDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.zenoscripter.vyora.domain.VyoraTvMode
import com.zenoscripter.vyora.isTelevision
import com.zenoscripter.vyora.ui.components.VyoraTouchAndFocusIndication
import com.zenoscripter.vyora.ui.theme.VyoraBlack
import com.zenoscripter.vyora.ui.theme.VyoraText

internal val LocalVyoraTvMode = staticCompositionLocalOf { false }

@Composable
internal fun VyoraTvModeProvider(mode: VyoraTvMode, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val active = remember(mode, context) { mode.activeOn(context.isTelevision()) }
    val focus = remember(active, view) { if (active) VyoraTvFocusStack(view) else null }
    CompositionLocalProvider(
        LocalVyoraTvMode provides active,
        LocalVyoraTvFocusStack provides focus,
        LocalIndication provides if (active) VyoraTouchAndFocusIndication else LocalIndication.current,
        LocalRippleThemeConfiguration provides
            if (active) RippleDefaults.InsetFocusRingThemeConfiguration else LocalRippleThemeConfiguration.current,
        LocalRippleConfiguration provides if (active) rememberFocusRingRipple() else LocalRippleConfiguration.current,
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun rememberFocusRingRipple(): RippleConfiguration {
    val outer = VyoraText
    val inner = VyoraBlack
    return remember(outer, inner) {
        RippleConfiguration(focus = RippleConfiguration.Focus.InsetRing(outerStrokeColor = outer, innerStrokeColor = inner))
    }
}
