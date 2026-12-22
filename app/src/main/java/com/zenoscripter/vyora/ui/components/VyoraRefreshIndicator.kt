package com.zenoscripter.vyora.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.R

/**
 * Vyora's pull-to-refresh indicator: the crescent mark inside a ring that fills while pulling,
 * then spins with expanding sound waves while the feed refreshes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VyoraRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val transition = rememberInfiniteTransition(label = "vyora-refresh")
    val spin = transition.animateFloat(0f, 360f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "spin")
    val wave = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "wave")
    val breathe = transition.animateFloat(
        0.92f, 1.08f, infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse), label = "breathe"
    )
    val pull = state.distanceFraction.coerceIn(0f, 1f)
    val visible = if (isRefreshing) 1f else pull
    if (visible <= 0.01f) return
    Box(
        modifier = modifier
            .size(64.dp)
            .graphicsLayer {
                alpha = visible
                val s = 0.55f + 0.45f * visible
                scaleX = s
                scaleY = s
                translationY = (state.distanceFraction.coerceIn(0f, 1.4f) - 1f) * 36.dp.toPx() + 20.dp.toPx()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(64.dp)) {
            if (isRefreshing) {
                for (i in 0 until 2) {
                    val p = (wave.value + i * 0.5f) % 1f
                    drawCircle(color.copy(alpha = 0.35f * (1f - p)), radius = size.minDimension / 2f * (0.7f + 0.3f * p), style = Stroke(2.dp.toPx()))
                }
            }
        }
        Box(Modifier.size(48.dp).clip(CircleShape).background(containerColor), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.vyora_logo),
                contentDescription = null,
                colorFilter = ColorFilter.tint(color),
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        val b = if (isRefreshing) breathe.value else 0.8f + 0.2f * pull
                        scaleX = b
                        scaleY = b
                    }
            )
        }
        Canvas(Modifier.size(56.dp).rotate(if (isRefreshing) spin.value else pull * 180f)) {
            val stroke = 3.dp.toPx()
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = if (isRefreshing) 100f else 300f * pull,
                useCenter = false,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
    }
}
