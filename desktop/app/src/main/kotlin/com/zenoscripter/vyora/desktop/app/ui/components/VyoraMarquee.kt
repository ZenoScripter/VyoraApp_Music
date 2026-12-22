package com.zenoscripter.vyora.desktop.app.ui.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val MarqueeDelayMillis = 2_000
private val MarqueeVelocity = 25.dp

fun Modifier.vyoraMarquee(iterations: Int = 3): Modifier =
    basicMarquee(
        iterations = iterations,
        repeatDelayMillis = MarqueeDelayMillis,
        initialDelayMillis = MarqueeDelayMillis,
        velocity = MarqueeVelocity
    )
