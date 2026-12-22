package com.zenoscripter.vyora.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zenoscripter.vyora.ui.GlassBackdropState
import com.zenoscripter.vyora.ui.ProgressiveTopBlur
import com.zenoscripter.vyora.ui.TopBlurBandHeight

@Composable
internal fun VyoraScrolledTopBar(glass: GlassBackdropState, listState: LazyListState) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    ProgressiveTopBlur(glass, listState, Modifier.fillMaxWidth().height(statusBarTop + TopBlurBandHeight))
}
