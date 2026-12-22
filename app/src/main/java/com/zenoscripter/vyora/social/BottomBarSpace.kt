package com.zenoscripter.vyora.social

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Ruang di atas tab bar melayang; dilepas saat keyboard terbuka. */
@Composable
fun Modifier.aboveBottomBar(): Modifier =
    if (WindowInsets.ime.getBottom(LocalDensity.current) > 0) this
    else navigationBarsPadding().padding(bottom = 84.dp)
