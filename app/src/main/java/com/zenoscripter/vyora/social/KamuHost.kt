package com.zenoscripter.vyora.social

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.domain.ListeningPulse
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.StableRemoteArtwork
import java.time.LocalDate

private enum class KamuPage { Home, Profile, Rooms }

private val MonthAbbr = listOf("JAN", "FEB", "MAR", "APR", "MEI", "JUN", "JUL", "AGU", "SEP", "OKT", "NOV", "DES")
private val DayNames = listOf("SENIN", "SELASA", "RABU", "KAMIS", "JUMAT", "SABTU", "MINGGU")
private val DayInitials = listOf("S", "S", "R", "K", "J", "S", "M")

/**
 * Tab Kamu: ringkasan dengar (menit hari ini, pekan ini, kilas balik, pola dengar), pintasan Unison dan
 * Dengar Bersama, plus halaman profil/teman/obrolan. Halaman berpindah dengan transisi geser + pudar.
 */
@Composable
fun KamuHost(
    activity: Activity,
    pulse: ListeningPulse,
    recent: List<Track>,
    onOpenJam: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenSound: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onClose: () -> Unit,
    rooms: @Composable (onBack: () -> Unit) -> Unit
) {
    var page by remember { mutableStateOf(KamuPage.Home) }
    BackHandler(enabled = page != KamuPage.Home) { page = KamuPage.Home }

    androidx.compose.runtime.LaunchedEffect(pulse, page) {
        val me = AccountService.currentUid
        if (me != null) runCatching { SocialExtras.publishStats(me, pulse) }
    }

    androidx.compose.runtime.DisposableEffect(page) {
        SocialChrome.subPageOpen = page != KamuPage.Home
        onDispose { SocialChrome.subPageOpen = false }
    }

    AnimatedContent(
        targetState = page,
        transitionSpec = {
            if (targetState == KamuPage.Home) {
                (fadeIn(tween(240)) + slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 6 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 4 })
            } else {
                (fadeIn(tween(260)) + slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { it / 4 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 6 })
            }
        },
        label = "kamu-pages"
    ) { target ->
        when (target) {
            KamuPage.Home -> KamuHome(
                pulse = pulse,
                recent = recent,
                onOpenProfile = { page = KamuPage.Profile },
                onOpenUnison = onOpenJam,
                onOpenRooms = { page = KamuPage.Rooms },
                onOpenSettings = onOpenSettings,
                onOpenInsights = onOpenInsights,
                onOpenRecap = onOpenRecap,
                onOpenSound = onOpenSound,
                onPlayTrack = onPlayTrack
            )
            KamuPage.Profile -> SocialHost(activity = activity, onClose = { page = KamuPage.Home }, onOpenJam = onOpenJam)
                KamuPage.Rooms -> rooms { page = KamuPage.Home }
        }
    }
}

@Composable
private fun KamuHome(
    pulse: ListeningPulse,
    recent: List<Track>,
    onOpenProfile: () -> Unit,
    onOpenUnison: () -> Unit,
    onOpenRooms: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenSound: () -> Unit,
    onPlayTrack: (Track) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val uid by AccountService.uid.collectAsState()
    var profile by remember { mutableStateOf<Profile?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    LaunchedEffect(uid) {
        val current = uid
        profile = if (current == null) null else runCatching { ProfileRepository.get(current) }.getOrNull()
    }

    val listState = rememberLazyListState()
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 240 } }
    val barAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(200), label = "kamu-bar")
    val revealProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { revealProgress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing)) }

    val today = remember { LocalDate.now() }
    val todayMs = pulse.week.lastOrNull { it.date == today }?.listenedMs ?: 0L
    val todayMinutes = (todayMs / 60_000L).toInt()
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: if (uid != null) "Kamu" else "Kamu"
    val subtitle = when {
        uid == null -> "Masuk"
        profile == null -> "Lengkapi profil"
        else -> "@" + profile!!.username
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 180.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column(Modifier.statusBarsPadding().padding(top = 56.dp).reveal({ revealProgress.value }, 0)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (profile != null) {
                            ProfileAvatar(name = profile!!.displayName, photo = profile!!.photo, size = 128.dp)
                        } else {
                            Box(
                                Modifier.size(128.dp).clip(CircleShape).background(colors.surfaceContainerHighest)
                                    .clickable { onOpenProfile() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(64.dp), tint = colors.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.width(18.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                color = colors.onSurface,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onOpenProfile() }.padding(vertical = 4.dp)
                            ) {
                                Text(subtitle, color = colors.onSurfaceVariant, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                                if (uid == null || profile == null) {
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            item(key = "pills") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.reveal({ revealProgress.value }, 1)
                ) {
                    ShortcutPill("Unison", Icons.Rounded.AllInclusive, onOpenUnison)
                    ShortcutPill("Dengar Bersama", Icons.Rounded.Sensors, onOpenRooms)
                }
            }
            item(key = "today") {
                TodayCard(
                    today = today,
                    minutes = todayMinutes,
                    streakDays = pulse.streakDays,
                    recent = recent,
                    onOpenInsights = onOpenInsights,
                    onPlayTrack = onPlayTrack,
                    modifier = Modifier.reveal({ revealProgress.value }, 2)
                )
            }
            item(key = "week") {
                WeekCard(pulse = pulse, today = today, onClick = onOpenInsights, modifier = Modifier.reveal({ revealProgress.value }, 3))
            }
            item(key = "recap") {
                RecapCard(pulse = pulse, today = today, onClick = onOpenRecap, modifier = Modifier.reveal({ revealProgress.value }, 4))
            }
            item(key = "patterns") {
                PatternsCard(pulse = pulse, onClick = onOpenInsights, modifier = Modifier.reveal({ revealProgress.value }, 5))
            }
            item(key = "sound") {
                SoundRow(onClick = onOpenSound, modifier = Modifier.reveal({ revealProgress.value }, 6))
            }
        }

        // Collapsing top bar: appears once the header scrolls away.
        Box(
            Modifier.fillMaxWidth().graphicsLayer { alpha = barAlpha }.background(colors.background.copy(alpha = 0.96f)).statusBarsPadding().height(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(displayName, color = colors.onSurface, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 128.dp))
        }
        Row(
            Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoundIconButton(onClick = { showHelp = true }) { Icon(Icons.Rounded.Info, contentDescription = "Bantuan") }
            RoundIconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = "Pengaturan") }
        }
        RoundIconButton(
            onClick = onOpenProfile,
            size = 46.dp,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 16.dp, top = 8.dp)
        ) {
            Icon(Icons.Rounded.Person, contentDescription = "Profil dan teman", modifier = Modifier.size(22.dp))
        }
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            confirmButton = { TextButton(onClick = { showHelp = false }) { Text("Mengerti") } },
            title = { Text("Tentang tab Kamu") },
            text = {
                Text(
                    "Di sini kamu melihat ringkasan dengarmu: menit hari ini, streak, pekan ini, kilas balik, dan pola dengar. " +
                        "Unison memutar lagu serempak lewat Wi-Fi yang sama. Dengar Bersama membuka ruang online bersama teman."
                )
            }
        )
    }
}

@Composable
private fun RoundIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(0.55f, Spring.StiffnessMedium), label = "round-button")
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        interactionSource = interaction,
        modifier = modifier.size(size).graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun ShortcutPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, spring(0.55f, Spring.StiffnessMedium), label = "pill")
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        interactionSource = interaction,
        modifier = Modifier.height(54.dp).graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(label, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(32.dp)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = container, modifier = modifier.fillMaxWidth(), content = content)
    } else {
        Surface(shape = shape, color = container, modifier = modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun TodayCard(
    today: LocalDate,
    minutes: Int,
    streakDays: Int,
    recent: List<Track>,
    onOpenInsights: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    CardSurface(modifier) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).clickable { onOpenInsights() }, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${DayNames[today.dayOfWeek.value - 1]}, ${today.dayOfMonth} ${MonthAbbr[today.monthValue - 1]}",
                        color = colors.onSurfaceVariant, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant)
                }
                StreakChip(streakDays)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$minutes", color = colors.onSurface, fontSize = 64.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(12.dp))
                Text("menit hari ini", color = colors.onSurfaceVariant, fontSize = 20.sp, modifier = Modifier.padding(bottom = 12.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                if (minutes > 0) "Lanjutkan, hari ini kamu sudah mendengar $minutes menit musik."
                else "Belum ada lagu hari ini. Putar satu untuk mulai.",
                color = colors.onSurfaceVariant, fontSize = 19.sp
            )
            if (recent.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("TERAKHIR DIPUTAR", color = colors.onSurfaceVariant, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recent.take(10), key = { it.id }) { track ->
                        StableRemoteArtwork(
                            url = track.thumbnailUrl,
                            contentDescription = track.title,
                            modifier = Modifier.size(112.dp).clip(RoundedCornerShape(18.dp)).clickable { onPlayTrack(track) },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakChip(days: Int) {
    val colors = MaterialTheme.colorScheme
    val active = days > 0
    Surface(shape = CircleShape, color = if (active) colors.tertiaryContainer else colors.surfaceContainerHigh) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (active) colors.onTertiaryContainer else colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                if (active) "$days hari" else "Nyalakan",
                color = if (active) colors.onTertiaryContainer else colors.onSurfaceVariant,
                fontSize = 18.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun WeekCard(pulse: ListeningPulse, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val peak = pulse.weekPeakMs.coerceAtLeast(1L)
    val total = pulse.week.sumOf { it.listenedMs }
    CardSurface(modifier, onClick = onClick) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pekan ini", color = colors.onSurface, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.onSurface)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (total > 0) "${total / 60_000L} menit dalam 7 hari" else "Belum ada musik pekan ini",
                color = colors.onSurfaceVariant, fontSize = 19.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                pulse.week.forEach { day ->
                    val fraction by animateFloatAsState(
                        targetValue = if (day.listenedMs > 0) (day.listenedMs.toFloat() / peak).coerceIn(0.12f, 1f) else 1f,
                        animationSpec = tween(700, easing = FastOutSlowInEasing),
                        label = "week-bar"
                    )
                    Box(
                        Modifier.weight(1f).fillMaxHeight(fraction).clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    day.listenedMs <= 0L -> colors.surfaceContainerHigh
                                    day.date == today -> colors.primary
                                    else -> colors.primary.copy(alpha = 0.55f)
                                }
                            )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pulse.week.forEach { day ->
                    Text(
                        DayInitials[day.date.dayOfWeek.value - 1],
                        color = if (day.date == today) colors.primary else colors.onSurface,
                        fontSize = 17.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapCard(pulse: ListeningPulse, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val startMonth = ((today.monthValue - 1) / 3) * 3
    val label = "KILAS BALIK · ${MonthAbbr[startMonth]}–${MonthAbbr[startMonth + 2]} ${today.year}"
    CardSurface(modifier, container = colors.secondaryContainer, onClick = onClick) {
        Column(Modifier.padding(24.dp)) {
            Text(label, color = colors.onSecondaryContainer.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                if (pulse.hasSignal) "${pulse.plays} putaran, ${pulse.distinctArtists} artis. Lihat rangkuman dengarmu."
                else "Momen muncul setelah kamu memutar beberapa lagu.",
                color = colors.onSecondaryContainer, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp
            )
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.onSecondaryContainer.copy(alpha = 0.18f)))
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tahun ${today.year}", color = colors.onSecondaryContainer, fontSize = 21.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Box(Modifier.size(56.dp).clip(CircleShape).background(colors.onSecondaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.secondaryContainer)
                }
            }
        }
    }
}

@Composable
private fun PatternsCard(pulse: ListeningPulse, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    CardSurface(modifier, onClick = onClick) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pola dengar", color = colors.onSurface, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.onSurface)
            }
            Spacer(Modifier.height(6.dp))
            val top = pulse.topTracks.firstOrNull()
            if (!pulse.hasSignal || top == null) {
                Text("Muncul setelah kamu memutar beberapa lagu", color = colors.onSurfaceVariant, fontSize = 19.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StableRemoteArtwork(
                        url = top.thumbnailUrl,
                        contentDescription = top.title,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Paling sering diputar", color = colors.onSurfaceVariant, fontSize = 16.sp)
                        Text(top.title, color = colors.onSurface, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${top.plays}× diputar", color = colors.onSurfaceVariant, fontSize = 17.sp)
                    }
                }
                if (pulse.peakHour in 0..23) {
                    Spacer(Modifier.height(18.dp))
                    Text("Jam dengar kamu", color = colors.onSurfaceVariant, fontSize = 16.sp)
                    val hour = pulse.peakHour
                    Text(
                        "%02d.00–%02d.00".format(hour, (hour + 1) % 24),
                        color = colors.onSurface, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(10.dp))
                    HourBars(pulse.hourBuckets)
                }
            }
        }
    }
}

@Composable
private fun HourBars(buckets: List<Long>) {
    val colors = MaterialTheme.colorScheme
    val peak = (buckets.maxOrNull() ?: 0L).coerceAtLeast(1L)
    Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
        buckets.forEach { value ->
            val fraction by animateFloatAsState((value.toFloat() / peak).coerceIn(0.06f, 1f), tween(700, easing = FastOutSlowInEasing), label = "hour-bar")
            Box(
                Modifier.weight(1f).fillMaxHeight(fraction).clip(RoundedCornerShape(3.dp))
                    .background(if (value == peak) colors.primary else colors.onSurface.copy(alpha = if (value > 0) 0.35f else 0.12f))
            )
        }
    }
}

@Composable
private fun SoundRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    CardSurface(modifier, onClick = onClick) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(colors.onSurfaceVariant), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = colors.surface)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text("Bentuk suara", color = colors.onSurface, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text("Equalizer, kualitas, dan profil suara", color = colors.onSurfaceVariant, fontSize = 18.sp)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.onSurface)
        }
    }
}

/** Fades and lifts a block in, in sequence, from one shared 0..1 progress value. */
private fun Modifier.reveal(progress: () -> Float, index: Int): Modifier = graphicsLayer {
    val local = ((progress() * 6f) - index * 0.55f).coerceIn(0f, 1f)
    alpha = local
    translationY = (1f - local) * 32.dp.toPx()
}
