package com.zenoscripter.vyora.social

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Status navigasi bawah untuk halaman sosial. */
object SocialChrome {
    var subPageOpen by mutableStateOf(false)
    var miniVisible by mutableStateOf(false)
    var openRadio: (() -> Unit)? = null
}

/** Ruang untuk mini player; naik/turun beranimasi, dilepas saat keyboard terbuka. */
@Composable
fun Modifier.aboveBottomBar(): Modifier {
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val space by animateDpAsState(if (SocialChrome.miniVisible) 80.dp else 0.dp, tween(320), label = "mini-space")
    return if (keyboard) imePadding() else navigationBarsPadding().padding(bottom = space)
}
