package com.zenoscripter.vyora.ui.splash

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.R
import com.zenoscripter.vyora.domain.VyoraAppIcon
import com.zenoscripter.vyora.ui.components.drawTintedLogo
import com.zenoscripter.vyora.ui.components.vyoraLogoBrush
import com.zenoscripter.vyora.ui.components.logoColors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal object FluidPulseLaunch {
    private var claimed = false

    fun claim(savedInstanceState: Bundle?, intent: Intent?): Boolean {
        if (claimed) return false
        claimed = true
        return savedInstanceState == null &&
            intent?.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_LAUNCHER)
    }

    @Volatile
    private var animatedSplash: Boolean? = null

    fun syncSystemSplash(activity: Activity, enabled: Boolean, icon: VyoraAppIcon) {
        animatedSplash = enabled
        applySystemSplash(activity, enabled, icon)
    }

    fun syncSystemSplashIcon(activity: Activity, icon: VyoraAppIcon) {
        val enabled = animatedSplash ?: return
        applySystemSplash(activity, enabled, icon)
    }

    private fun applySystemSplash(activity: Activity, enabled: Boolean, icon: VyoraAppIcon) {
        if (Build.VERSION.SDK_INT < 33) return
        runCatching {
            activity.splashScreen.setSplashScreenTheme(if (enabled) R.style.Theme_Vyora else splashIconTheme(icon))
        }
    }

    internal fun splashIconTheme(icon: VyoraAppIcon): Int = when (icon) {
        VyoraAppIcon.Aurora -> R.style.Theme_Vyora_SplashIcon
        VyoraAppIcon.Midnight -> R.style.Theme_Vyora_SplashIcon_Midnight
        VyoraAppIcon.Daylight -> R.style.Theme_Vyora_SplashIcon_Daylight
        VyoraAppIcon.Onyx -> R.style.Theme_Vyora_SplashIcon_Onyx
        VyoraAppIcon.Porcelain -> R.style.Theme_Vyora_SplashIcon_Porcelain
        VyoraAppIcon.Graphite -> R.style.Theme_Vyora_SplashIcon_Graphite
        VyoraAppIcon.Ocean -> R.style.Theme_Vyora_SplashIcon_Ocean
        VyoraAppIcon.Forest -> R.style.Theme_Vyora_SplashIcon_Forest
        VyoraAppIcon.Ember -> R.style.Theme_Vyora_SplashIcon_Ember
        VyoraAppIcon.Rose -> R.style.Theme_Vyora_SplashIcon_Rose
        VyoraAppIcon.Violet -> R.style.Theme_Vyora_SplashIcon_Violet
        VyoraAppIcon.Gold -> R.style.Theme_Vyora_SplashIcon_Gold
    }
}

@Stable
internal class FluidPulseSplashState(active: Boolean) {
    var visible by mutableStateOf(active)
        private set
    var contentReady by mutableStateOf(!active)
        private set
    private var elapsedMs by mutableFloatStateOf(0f)

    val timeMs: Float get() = elapsedMs

    fun contentScale(): Float =
        ContentStartScale + (1f - ContentStartScale) * Reveal.transform(window(elapsedMs, RevealStart, TotalMs))

    suspend fun play(durationScale: Float) {
        try {
            withTimeoutOrNull(SafetyTimeoutMs) {
                val scale = durationScale.takeIf { it > 0f } ?: 1f
                var last = withFrameNanos { it }
                contentReady = true
                while (elapsedMs < TotalMs) {
                    val now = withFrameNanos { it }
                    val frameMs = ((now - last) / 1_000_000f).coerceAtMost(MaxFrameStepMs)
                    last = now
                    elapsedMs = (elapsedMs + frameMs / scale).coerceAtMost(TotalMs)
                }
            }
        } finally {
            contentReady = true
            visible = false
        }
    }

    fun skip() {
        contentReady = true
        visible = false
    }
}

@Composable
internal fun rememberFluidPulseSplashState(
    requested: Boolean,
    startupAnimation: Boolean,
    animationsEnabled: Boolean
): FluidPulseSplashState = remember {
    FluidPulseSplashState(requested && startupAnimation && animationsEnabled && ValueAnimator.areAnimatorsEnabled())
}

internal fun Modifier.fluidPulseContentEntrance(state: FluidPulseSplashState): Modifier =
    if (!state.visible) this else graphicsLayer {
        val scale = state.contentScale()
        scaleX = scale
        scaleY = scale
    }

@Composable
internal fun FluidPulseSplash(state: FluidPulseSplashState, background: Color, accent: Color, icon: VyoraAppIcon) {
    if (!state.visible) return
    val context = LocalContext.current
    val resources = context.resources
    val mark by produceState<ImageBitmap?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                BitmapFactory.decodeResource(resources, R.drawable.vyora_mark, BitmapFactory.Options().apply { inScaled = false })
                    ?.asImageBitmap()
            }.getOrNull()
        }
    }
    LaunchedEffect(state) {
        state.play(Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f))
    }
    val dark = background.luminance() < 0.5f
    val ink = if (dark) Color.White else Color(0xFF0B0B0D)
    val glow = lerp(accent, ink, 0.5f)
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(state) { detectTapGestures { state.skip() } }
            .drawWithCache {
                val side = min(MarkSide.toPx(), size.minDimension * 0.42f)
                val center = Offset(size.width / 2f, size.height / 2f - side * 0.12f)
                val farRadius = hypot(size.width, size.height) / 2f
                val feather = 72.dp.toPx()
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = ink.toArgb()
                    textSize = (side * 0.20f)
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    textAlign = android.graphics.Paint.Align.LEFT
                }
                val letters = WordMark.map { it.toString() }
                val spacing = side * 0.075f
                val widths = letters.map { paint.measureText(it) }
                val wordWidth = widths.sum() + spacing * (letters.size - 1)
                onDrawBehind {
                    drawVyoraSplash(
                        t = state.timeMs, background = background, ink = ink, glow = glow, mark = mark,
                        center = center, side = side, farRadius = farRadius, feather = feather,
                        letters = letters, widths = widths, wordWidth = wordWidth, spacing = spacing, paint = paint
                    )
                }
            }
    )
}

private fun DrawScope.drawVyoraSplash(
    t: Float, background: Color, ink: Color, glow: Color, mark: ImageBitmap?,
    center: Offset, side: Float, farRadius: Float, feather: Float,
    letters: List<String>, widths: List<Float>, wordWidth: Float, spacing: Float,
    paint: android.graphics.Paint
) {
    val hole = Reveal.transform(window(t, RevealStart, TotalMs)) * (farRadius + feather)
    if (hole <= 1f) {
        drawRect(lerp(SystemSplashBackground, background, Standard.transform(window(t, 0f, 260f))))
    } else {
        val inner = ((hole - feather) / hole).coerceIn(0f, 0.999f)
        drawRect(
            Brush.radialGradient(0f to Color.Transparent, inner to Color.Transparent, 1f to background, center = center, radius = hole)
        )
    }
    val fade = 1f - Standard.transform(window(t, RevealStart, RevealStart + 240f))
    if (fade <= 0f) return

    val arrive = Emphasized.transform(window(t, 0f, 520f))
    val halo = Standard.transform(window(t, 0f, 700f))
    drawCircle(
        Brush.radialGradient(
            0f to glow.copy(alpha = 0.34f * halo * fade),
            0.6f to glow.copy(alpha = 0.08f * halo * fade),
            1f to Color.Transparent,
            center = center, radius = side * 1.15f
        ),
        radius = side * 1.15f, center = center
    )

    for (i in 0 until WaveCount) {
        val p = window(t, 260f + i * 170f, 1000f + i * 170f)
        if (p <= 0f || p >= 1f) continue
        val radius = side * (0.52f + 1.05f * Decelerate.transform(p))
        drawCircle(
            color = glow.copy(alpha = 0.55f * (1f - p) * fade),
            radius = radius, center = center,
            style = Stroke(width = (3.5f - 2.2f * p).dp.toPx())
        )
    }

    val pop = window(t, 760f, 1060f)
    val bounce = if (pop <= 0f || pop >= 1f) 0f else 0.06f * exp(-4f * pop) * sin(2f * PI.toFloat() * 1.2f * pop)
    val markScale = (0.62f + 0.38f * arrive) * (1f + bounce)
    if (mark != null) {
        scale(markScale, pivot = center) {
            val dst = side.roundToInt()
            drawImage(
                mark,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(mark.width, mark.height),
                dstOffset = IntOffset((center.x - side / 2f).roundToInt(), (center.y - side / 2f).roundToInt()),
                dstSize = IntSize(dst, dst),
                alpha = arrive * fade,
                colorFilter = ColorFilter.tint(ink),
                filterQuality = FilterQuality.High
            )
        }
    }

    val baseline = center.y + side * 0.5f + side * 0.30f
    var x = center.x - wordWidth / 2f
    drawIntoCanvas { canvas ->
        letters.forEachIndexed { index, letter ->
            val p = Standard.transform(window(t, 560f + index * 70f, 560f + index * 70f + 360f))
            paint.alpha = (255 * p * fade).roundToInt().coerceIn(0, 255)
            canvas.nativeCanvas.drawText(letter, x, baseline + (1f - p) * side * 0.08f, paint)
            x += widths[index] + spacing
        }
    }
}

private const val TotalMs = 1600f
private const val RevealStart = 1150f
private const val WaveCount = 3
private const val MaxFrameStepMs = 48f
private const val SafetyTimeoutMs = 3_000L
private const val ContentStartScale = 0.965f
private const val WordMark = "VYORA"
private val MarkSide = 172.dp

private val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val Emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val Decelerate = CubicBezierEasing(0f, 0f, 0f, 1f)
private val Reveal = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val SystemSplashBackground = Color(0xFF0B0B0D)

private fun window(t: Float, start: Float, end: Float): Float = ((t - start) / (end - start)).coerceIn(0f, 1f)
