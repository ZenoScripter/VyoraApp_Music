package com.zenoscripter.vyora.ui.localmode

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalVyoraLocalMode = compositionLocalOf { false }

internal val LocalVyoraLocalModeToggle = staticCompositionLocalOf<(Boolean) -> Unit> { {} }
