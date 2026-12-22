package com.zenoscripter.vyora.ui

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.social.AccountService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Onboarding step 5: sign in with Google. Animated Vyora mark, name, a short line and one Google button.
 * Optional: "Lewati" moves on to the YouTube Music step.
 */
@Composable
internal fun SetupAccountStage(onDone: () -> Unit, onSkip: () -> Unit) {
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current as Activity
    val animated = LocalAnimationsEnabled.current
    val colors = MaterialTheme.colorScheme
    var busy by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val enter = remember { Animatable(if (animated) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animated) enter.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    fun signIn() {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                AccountService.signInWithGoogle(activity)
                success = true
                if (animated) delay(700)
                onDone()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                error = failure.message?.takeIf { it.isNotBlank() } ?: "Gagal masuk dengan Google"
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        AccountLogo(animated = animated, busy = busy, success = success)
        Spacer(Modifier.height(30.dp))
        Text(
            text = "Vyora",
            color = colors.onSurface,
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            modifier = Modifier.staggerIn({ enter.value }, 1)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Musik, lirik, dan teman dengarmu dalam satu tempat.",
            color = colors.onSurfaceVariant,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp).staggerIn({ enter.value }, 2)
        )
        Spacer(Modifier.weight(1.3f))
        error?.let {
            Text(
                text = it,
                color = colors.error,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        GoogleSignInButton(
            busy = busy,
            success = success,
            onClick = { signIn() },
            modifier = Modifier.staggerIn({ enter.value }, 3)
        )
        TextButton(
            onClick = onSkip,
            enabled = !busy,
            modifier = Modifier.padding(top = 4.dp).staggerIn({ enter.value }, 4)
        ) {
            Text("Lewati", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Fades and lifts a block in, one after another, from a single 0..1 progress value. */
private fun Modifier.staggerIn(progress: () -> Float, index: Int): Modifier = graphicsLayer {
    val local = ((progress() * 5f) - index * 0.6f).coerceIn(0f, 1f)
    alpha = local
    translationY = (1f - local) * 28.dp.toPx()
}

@Composable
private fun AccountLogo(animated: Boolean, busy: Boolean, success: Boolean) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "account-logo")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing)),
        label = "account-logo-phase"
    )
    val breathe = transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "account-logo-breathe"
    )
    val pop = remember { Animatable(if (animated) 0.55f else 1f) }
    LaunchedEffect(Unit) {
        if (animated) pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
    }
    val successScale by animateFloatAsState(
        targetValue = if (success) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium),
        label = "account-logo-success"
    )
    val ring = colors.primary
    Box(
        modifier = Modifier
            .size(220.dp)
            .drawBehind {
                val radius = size.minDimension / 2f
                drawCircle(
                    brush = Brush.radialGradient(listOf(ring.copy(alpha = 0.20f), Color.Transparent)),
                    radius = radius
                )
                if (animated) {
                    repeat(3) { index ->
                        val t = (phase.value + index / 3f) % 1f
                        drawCircle(
                            color = ring.copy(alpha = 0.30f * (1f - t)),
                            radius = radius * (0.50f + 0.50f * t),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val scale = pop.value * (if (animated) breathe.value else 1f) * successScale
                scaleX = scale
                scaleY = scale
                alpha = pop.value.coerceIn(0f, 1f)
            },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(com.zenoscripter.vyora.R.drawable.vyora_app_icon),
                contentDescription = "Vyora",
                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(32.dp))
            )
            if (busy && !success) {
                CircularProgressIndicator(
                    modifier = Modifier.size(148.dp),
                    strokeWidth = 3.dp,
                    color = ring
                )
            }
            AnimatedVisibility(
                visible = success,
                enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(ring),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun GoogleSignInButton(busy: Boolean, success: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "google-button-press"
    )
    Surface(
        onClick = onClick,
        enabled = !busy,
        shape = CircleShape,
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outline),
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(targetState = busy, label = "google-button-content") { working ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (working) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(if (success) "Berhasil" else "Menghubungkan…", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Image(
                            painter = painterResource(com.zenoscripter.vyora.R.drawable.ic_google_g),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Text("Masuk dengan Google", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
