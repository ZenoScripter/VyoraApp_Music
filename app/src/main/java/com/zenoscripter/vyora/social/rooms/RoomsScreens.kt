@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.zenoscripter.vyora.social.rooms

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.heightIn
import com.zenoscripter.vyora.social.aboveBottomBar
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.zenoscripter.vyora.feature.jam.JamTrack
import com.zenoscripter.vyora.social.AccountService
import com.zenoscripter.vyora.social.Profile
import com.zenoscripter.vyora.social.ProfileAvatar
import com.zenoscripter.vyora.ui.StableRemoteArtwork
import com.zenoscripter.vyora.ui.jam.JamQrImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What the room screens need from the app: search, the user's playlists, and "play this now". */
class RoomsHooks(
    val searchTracks: suspend (String) -> List<JamTrack>,
    val playlists: List<Pair<String, List<JamTrack>>>,
    val playNow: (JamTrack) -> Unit
)

private enum class RoomSheet { Queue, Add, Requests, Invite }

@Composable
fun RoomsHost(activity: Activity, hooks: RoomsHooks, onBack: () -> Unit) {
    val uid by AccountService.uid.collectAsState()
    val room by RoomsController.room.collectAsState()
    val rooms by RoomsController.activeRooms.collectAsState()
    val error by RoomsController.error.collectAsState()
    var showRoom by remember { mutableStateOf(room != null) }
    var showNew by remember { mutableStateOf(false) }
    var showJoin by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        RoomsController.startBrowsing()
        onDispose { RoomsController.stopBrowsing() }
    }
    LaunchedEffect(room == null) { if (room == null) showRoom = false }
    BackHandler(enabled = showRoom) { showRoom = false }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = showRoom && room != null,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(240)) + slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it / 10 }) togetherWith
                        (fadeOut(tween(160)) + slideOutHorizontally(tween(260)) { -it / 8 })
                } else {
                    (fadeIn(tween(240)) + slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 8 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(260)) { it / 10 })
                }
            },
            label = "rooms-pages"
        ) { inside ->
            if (inside) {
                RoomScreen(
                    hooks = hooks,
                    onBack = { showRoom = false },
                    onLeave = {
                        RoomsController.leaveRoom()
                        showRoom = false
                    }
                )
            } else {
                RoomsHome(
                    activity = activity,
                    uid = uid,
                    rooms = rooms,
                    myRoom = room,
                    onBack = onBack,
                    onOpenRoom = { showRoom = true },
                    onNew = { showNew = true },
                    onJoinCode = { showJoin = true },
                    onJoinRoom = { code -> RoomsController.joinRoom(code) { ok -> if (ok) showRoom = true } }
                )
            }
        }
    }

    if (showNew) {
        NewRoomSheet(
            uid = uid,
            onDismiss = { showNew = false },
            onCreate = { name, isPublic, everyone, requests ->
                showNew = false
                RoomsController.createRoom(name, isPublic, everyone, requests) { ok -> if (ok) showRoom = true }
            }
        )
    }
    if (showJoin) {
        JoinCodeDialog(
            onDismiss = { showJoin = false },
            onJoin = { code ->
                showJoin = false
                RoomsController.joinRoom(code) { ok -> if (ok) showRoom = true }
            }
        )
    }
    error?.let { message ->
        AlertDialog(
            onDismissRequest = { RoomsController.clearError() },
            confirmButton = { TextButton(onClick = { RoomsController.clearError() }) { Text("OK") } },
            text = { Text(message) }
        )
    }
}

// ------------------------------------------------------------------------------------------------ home

@Composable
private fun RoomsHome(
    activity: Activity,
    uid: String?,
    rooms: List<RoomSummary>,
    myRoom: RoomInfo?,
    onBack: () -> Unit,
    onOpenRoom: () -> Unit,
    onNew: () -> Unit,
    onJoinCode: () -> Unit,
    onJoinRoom: (String) -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
            Text(
                "Dengar Bersama", fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(56.dp))
        }
        SegmentedTabs(selected = tab, labels = listOf("Ruang", "Obrolan umum"), onSelect = { tab = it })
        Spacer(Modifier.height(12.dp))
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "rooms-tabs"
        ) { current ->
            if (current == 0) {
                RoomList(activity, uid, rooms, myRoom, onOpenRoom, onNew, onJoinCode, onJoinRoom)
            } else {
                PublicChat(uid = uid, onJoinRoom = onJoinRoom)
            }
        }
    }
}

@Composable
private fun RoomList(
    activity: Activity,
    uid: String?,
    rooms: List<RoomSummary>,
    myRoom: RoomInfo?,
    onOpenRoom: () -> Unit,
    onNew: () -> Unit,
    onJoinCode: () -> Unit,
    onJoinRoom: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uid == null) {
            item { SignInCard(activity) }
        } else {
            if (myRoom != null) {
                item {
                    Surface(onClick = onOpenRoom, shape = RoundedCornerShape(24.dp), color = colors.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = colors.onPrimaryContainer)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Kamu ada di ruang", color = colors.onPrimaryContainer.copy(alpha = 0.8f), fontSize = 14.sp)
                                Text(myRoom.name, color = colors.onPrimaryContainer, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text("Buka", color = colors.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = onNew,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.onSurface, contentColor = colors.surface)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Buka ruang", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            item {
                OutlinedButton(onClick = onJoinCode, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Gabung dengan kode", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Text("Ruang aktif", color = colors.onSurfaceVariant, fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp))
        }
        if (rooms.isEmpty()) {
            item {
                Text(
                    "Belum ada ruang yang terbuka. Jadilah yang pertama!",
                    color = colors.onSurfaceVariant, fontSize = 17.sp, modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }
        items(rooms, key = { it.id }) { summary ->
            Surface(
                onClick = { onJoinRoom(summary.id) },
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    TrackArt(summary.thumbnailUrl, 68.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(summary.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${summary.hostName} · ${summary.listeners} pendengar",
                            color = colors.onSurfaceVariant, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if (summary.trackTitle.isNotBlank()) {
                            Text(
                                "${summary.trackTitle} · ${summary.trackArtist}",
                                color = colors.onSurfaceVariant, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignInCard(activity: Activity) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    Surface(shape = RoundedCornerShape(28.dp), color = colors.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Masuk dulu", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Masuk dengan Google untuk membuka atau bergabung ke ruang dengar bersama.", color = colors.onSurfaceVariant, fontSize = 17.sp)
            failure?.let { Text(it, color = colors.error, fontSize = 14.sp) }
            Button(
                onClick = {
                    if (busy) return@Button
                    scope.launch {
                        busy = true
                        failure = null
                        try {
                            AccountService.signInWithGoogle(activity)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            failure = error.message?.takeIf { it.isNotBlank() } ?: "Gagal masuk dengan Google"
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(if (busy) "Menghubungkan…" else "Masuk dengan Google", fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

// ------------------------------------------------------------------------------------------------ sheets: new room / join

@Composable
private fun NewRoomSheet(uid: String?, onDismiss: () -> Unit, onCreate: (String, Boolean, Boolean, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(false) }
    var everyone by remember { mutableStateOf(false) }
    var requests by remember { mutableStateOf(true) }
    LaunchedEffect(uid) {
        if (uid != null && name.isBlank()) {
            name = "Ruang " + (RoomsController.profileOf(uid)?.displayName.orEmpty())
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Ruang baru", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name, onValueChange = { name = it.take(48) },
                label = { Text("Nama ruang") }, singleLine = true,
                shape = CircleShape, modifier = Modifier.fillMaxWidth()
            )
            ToggleRow("Tampilkan di Ruang aktif", isPublic) { isPublic = it }
            ToggleRow("Semua boleh mengatur musik", everyone) { everyone = it }
            ToggleRow("Anggota boleh minta lagu", requests) { requests = it }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { onCreate(name, isPublic, everyone, requests) },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface, contentColor = MaterialTheme.colorScheme.surface)
            ) { Text("Buat", fontSize = 19.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun JoinCodeDialog(onDismiss: () -> Unit, onJoin: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gabung dengan kode") },
        text = {
            OutlinedTextField(
                value = code, onValueChange = { code = it.uppercase().take(9) },
                label = { Text("Kode ruang") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onJoin(code) }, enabled = normalizeRoomCode(code).length == 8) { Text("Gabung") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// ------------------------------------------------------------------------------------------------ room

@Composable
private fun RoomScreen(hooks: RoomsHooks, onBack: () -> Unit, onLeave: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val info by RoomsController.room.collectAsState()
    val members by RoomsController.members.collectAsState()
    val messages by RoomsController.messages.collectAsState()
    val requests by RoomsController.requests.collectAsState()
    val room = info ?: return
    val isHost = RoomsController.currentUid == room.hostUid
    val canControl = isHost || room.everyoneControls
    var sheet by remember { mutableStateOf<RoomSheet?>(null) }
    var chatOpen by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var replyTo by remember { mutableStateOf<RoomMessage?>(null) }

    if (chatOpen) {
        androidx.activity.compose.BackHandler { chatOpen = false }
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { chatOpen = false }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
                Text("Obrolan ruang", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (room.pinnedText.isNotBlank()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${room.pinnedName}: ${room.pinnedText}", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (isHost) IconButton(onClick = { RoomsController.pinMessage(null) }) { Icon(Icons.Rounded.Close, contentDescription = "Lepas sematan") }
                }
            }
            ChatList(messages = messages, canPin = isHost, onReply = { replyTo = it }, onPin = { RoomsController.pinMessage(it) }, onJoinRoom = {}, modifier = Modifier.weight(1f))
            ChatInput(replyTo = replyTo, onClearReply = { replyTo = null }, onSend = { text ->
                RoomsController.sendMessage(text, replyTo)
                replyTo = null
            })
        }
        return
    }

    val track = room.currentTrack
    val position by produceState(room.positionMs, room) {
        val start = android.os.SystemClock.elapsedRealtime()
        while (true) {
            value = room.positionMs + if (room.playWhenReady) (android.os.SystemClock.elapsedRealtime() - start).coerceAtMost(12_000L) else 0L
            delay(400)
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali") }
            Text(
                room.name, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp), textAlign = TextAlign.Center
            )
            Box {
                RoundButton(onClick = { menuOpen = true }) { Icon(Icons.Rounded.MoreVert, contentDescription = "Menu") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(if (isHost) "Tutup ruang" else "Keluar dari ruang") },
                        onClick = {
                            menuOpen = false
                            onLeave()
                        }
                    )
                }
            }
        }

        // Now playing
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            TrackArt(track?.thumbnailUrl.orEmpty(), 84.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(track?.title ?: "Belum ada lagu", fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track?.artist ?: if (isHost) "Tambah lagu untuk memulai" else "Menunggu host memutar lagu", color = colors.onSurfaceVariant, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(10.dp))
                val duration = (track?.durationMs ?: 0L).coerceAtLeast(1L)
                LinearProgressIndicator(
                    progress = { (position.toFloat() / duration).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                    color = colors.onSurface, trackColor = colors.onSurface.copy(alpha = 0.12f)
                )
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Text(formatClock(position), color = colors.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(formatClock(track?.durationMs ?: 0L), color = colors.onSurfaceVariant, fontSize = 14.sp)
                }
            }
        }
        if (canControl && track != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { RoomsController.control("previous") }) { Icon(Icons.Rounded.SkipPrevious, contentDescription = "Sebelumnya", modifier = Modifier.size(32.dp)) }
                Surface(onClick = { RoomsController.control(if (room.playWhenReady) "pause" else "play") }, shape = CircleShape, color = colors.onSurface, modifier = Modifier.size(46.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (room.playWhenReady) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.surface, modifier = Modifier.size(26.dp))
                    }
                }
                IconButton(onClick = { RoomsController.control("next") }) { Icon(Icons.Rounded.SkipNext, contentDescription = "Berikutnya", modifier = Modifier.size(32.dp)) }
            }
        }

        // Who controls + participants
        Text(
            when {
                isHost -> "Kamu yang mengatur musik"
                room.everyoneControls -> "Semua boleh mengatur musik"
                else -> "${room.hostName} yang mengatur musik"
            },
            color = colors.onSurfaceVariant, fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(members.take(6), key = { it.uid }) { member -> MemberChip(member) }
            if (members.size > 6) {
                item { Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(56.dp).clip(CircleShape).background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        Text("+${members.size - 6}", fontWeight = FontWeight.Bold)
                    }
                    Text("lainnya", fontSize = 13.sp, color = colors.onSurfaceVariant)
                } }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Actions
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            ActionButton(Icons.AutoMirrored.Rounded.QueueMusic, "Berikutnya", 0) { sheet = RoomSheet.Queue }
            if (canControl || room.allowRequests) {
                ActionButton(Icons.Rounded.Add, if (canControl) "Tambah lagu" else "Minta lagu", 0) { sheet = RoomSheet.Add }
            }
            if (isHost) ActionButton(Icons.Rounded.Notifications, "Permintaan", requests.size) { sheet = RoomSheet.Requests }
            ActionButton(Icons.Rounded.IosShare, "Undang", 0) { sheet = RoomSheet.Invite }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider()

        Button(onClick = { chatOpen = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp).height(52.dp)) {
            Text("Buka obrolan ruang", fontWeight = FontWeight.Bold)
        }
    }

    when (sheet) {
        RoomSheet.Queue -> QueueSheet(room, canControl, onDismiss = { sheet = null })
        RoomSheet.Add -> AddSongSheet(hooks, canControl, onDismiss = { sheet = null })
        RoomSheet.Requests -> RequestsSheet(requests, hooks, onDismiss = { sheet = null })
        RoomSheet.Invite -> InviteSheet(room, onDismiss = { sheet = null })
        null -> Unit
    }
}

@Composable
private fun MemberChip(member: RoomMember) {
    val profile by produceState<Profile?>(null, member.uid) { value = RoomsController.profileOf(member.uid) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(68.dp)) {
        Box {
            ProfileAvatar(name = member.name, photo = profile?.photo.orEmpty(), size = 40.dp)
            if (member.isHost) {
                CrownBadge(Modifier.align(Alignment.TopEnd))
            }
        }
        Text(
            if (member.uid == RoomsController.currentUid) "Kamu" else member.name,
            fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, badge: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(86.dp)) {
        Box {
            Surface(onClick = onClick, shape = CircleShape, color = colors.surface, shadowElevation = 1.dp, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label) }
            }
            if (badge > 0) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape).background(colors.error),
                    contentAlignment = Alignment.Center
                ) { Text("$badge", color = colors.onError, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ------------------------------------------------------------------------------------------------ chat

@Composable
private fun PublicChat(uid: String?, onJoinRoom: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val messages by RoomsController.publicMessages.collectAsState()
    val scope = rememberCoroutineScope()
    var replyTo by remember { mutableStateOf<RoomMessage?>(null) }
    Column(Modifier.fillMaxSize()) {
        ChatList(
            messages = messages, canPin = false, onReply = { replyTo = it }, onPin = {},
            onJoinRoom = onJoinRoom, modifier = Modifier.weight(1f)
        )
        if (uid == null) {
            Text("Masuk dulu untuk ikut mengobrol.", modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            ChatInput(
                replyTo = replyTo,
                onClearReply = { replyTo = null },
                onSend = { text ->
                    val reply = replyTo
                    replyTo = null
                    scope.launch {
                        runCatching { RoomsController.sendPublicMessage(text, reply) }
                            .onFailure { android.widget.Toast.makeText(context, "Pesan gagal terkirim: ${it.message}", android.widget.Toast.LENGTH_LONG).show() }
                    }
                }
            )
        }
    }
}

@Composable
private fun ChatList(
    messages: List<RoomMessage>,
    canPin: Boolean,
    onReply: (RoomMessage) -> Unit,
    onPin: (RoomMessage) -> Unit,
    onJoinRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val me = RoomsController.currentUid
    var viewing by remember { mutableStateOf<String?>(null) }
    viewing?.let { com.zenoscripter.vyora.social.ProfileSheet(it) { viewing = null } }
    val hidden by produceState(emptySet<String>(), me, viewing, messages.size) {
        if (me != null) value = messages.map { it.uid }.distinct()
            .filter { it != me && runCatching { com.zenoscripter.vyora.social.SocialExtras.isBlocked(me, it) }.getOrDefault(false) }
            .toSet()
    }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    if (messages.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Belum ada pesan.", color = colors.onSurfaceVariant, fontSize = 20.sp)
        }
        return
    }
    LazyColumn(
        state = listState, modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(messages.filterNot { it.uid in hidden }, key = { it.id }) { message ->
            val mine = message.uid == me
            var menu by remember { mutableStateOf(false) }
            val profile by produceState<Profile?>(null, message.uid) { value = RoomsController.profileOf(message.uid) }
            var drag by remember { mutableStateOf(0f) }
            val shift by androidx.compose.animation.core.animateFloatAsState(drag, label = "swipe-reply")
            Row(
                Modifier.fillMaxWidth()
                    .pointerInput(message.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = { if (drag > 90f) onReply(message); drag = 0f },
                            onDragCancel = { drag = 0f }
                        ) { _, amount -> drag = (drag + amount).coerceIn(0f, 140f) }
                    }
                    .graphicsLayer { translationX = shift },
                horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.Bottom
            ) {
                if (!mine) {
                    ProfileAvatar(name = message.name, photo = profile?.photo.orEmpty(), size = 32.dp, modifier = Modifier.clickable { viewing = message.uid })
                    Spacer(Modifier.width(8.dp))
                }
                Column(Modifier.widthIn(max = 260.dp), horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
                    if (!mine) Text(message.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(start = 8.dp, bottom = 2.dp))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (mine) colors.primaryContainer else colors.surfaceContainerLowest,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.combinedClickable(onClick = {}, onLongClick = { menu = true })
                        ) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                if (message.replyToText.isNotBlank()) {
                                    Column(
                                        Modifier.padding(bottom = 4.dp).clip(RoundedCornerShape(8.dp))
                                            .background(colors.onSurface.copy(alpha = 0.07f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(message.replyToName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(message.replyToText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                if (message.isInvite) {
                                    Text("Dengar Bersama", fontSize = 12.sp, color = colors.onSurfaceVariant)
                                    Text(message.inviteRoomName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(message.text, fontSize = 13.sp)
                                    TextButton(onClick = { onJoinRoom(message.inviteRoomId) }) { Text("Gabung", fontWeight = FontWeight.Bold) }
                                } else {
                                    Text(message.text, fontSize = 15.sp)
                                }
                            }
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Balas") }, onClick = { menu = false; onReply(message) })
                            if (canPin && !message.isInvite) DropdownMenuItem(text = { Text("Sematkan") }, onClick = { menu = false; onPin(message) })
                        }
                    }
                }
            }
        }
    }
}

/** Mahkota host digambar sendiri (bukan emoji). */
@Composable
private fun CrownBadge(modifier: Modifier = Modifier) {
    val fill = MaterialTheme.colorScheme.onSurface
    androidx.compose.foundation.Canvas(modifier.size(18.dp, 14.dp).graphicsLayer { rotationZ = 18f }) {
        val w = size.width
        val h = size.height
        val crown = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.12f, h * 0.78f); lineTo(0f, h * 0.18f); lineTo(w * 0.3f, h * 0.46f)
            lineTo(w * 0.5f, 0f); lineTo(w * 0.7f, h * 0.46f); lineTo(w, h * 0.18f)
            lineTo(w * 0.88f, h * 0.78f); close()
        }
        drawPath(crown, fill)
        drawRect(fill, androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.86f), androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.14f))
    }
}

@Composable
private fun ChatInput(replyTo: RoomMessage?, onClearReply: () -> Unit, onSend: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var text by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().aboveBottomBar().padding(horizontal = 16.dp, vertical = 4.dp)) {
        if (replyTo != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surfaceContainerHigh).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Membalas ${replyTo.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(replyTo.text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onClearReply) { Icon(Icons.Rounded.Close, contentDescription = "Batal") }
            }
            Spacer(Modifier.height(6.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, onValueChange = { text = it.take(400) },
                placeholder = { Text("Tulis pesan", fontSize = 14.sp) }, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = colors.onSurface), singleLine = true, shape = CircleShape,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val value = text
                    text = ""
                    onSend(value)
                },
                enabled = text.isNotBlank()
            ) { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim") }
        }
    }
}

// ------------------------------------------------------------------------------------------------ sheets: queue / add / requests / invite

@Composable
private fun QueueSheet(room: RoomInfo, canControl: Boolean, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.surfaceContainerLow) {
        val upcoming = room.queue.withIndex().filter { it.index > room.currentIndex }
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Berikutnya", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${room.queue.size} lagu", color = colors.onSurfaceVariant, fontSize = 18.sp)
            }
            Spacer(Modifier.height(12.dp))
            room.currentTrack?.let { current ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrackArt(current.thumbnailUrl, 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Lagu sekarang", color = colors.onSurfaceVariant, fontSize = 14.sp)
                        Text(current.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(current.artist, color = colors.onSurfaceVariant, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (canControl) {
                        OutlinedButton(onClick = { RoomsController.control("next") }, shape = CircleShape) { Text("Lewati") }
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
            }
            LazyColumn(Modifier.height(420.dp)) {
                if (upcoming.isEmpty()) item { Text("Antrean kosong.", color = colors.onSurfaceVariant, modifier = Modifier.padding(vertical = 20.dp)) }
                items(upcoming, key = { "${it.index}-${it.value.id}" }) { entry ->
                    Row(
                        Modifier.fillMaxWidth().clickable(enabled = canControl) { RoomsController.control("select", index = entry.index) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrackArt(entry.value.thumbnailUrl, 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(entry.value.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                entry.value.artist + if (entry.value.addedBy.isNotBlank()) " · ${entry.value.addedBy}" else "",
                                color = colors.onSurfaceVariant, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (canControl) {
                            IconButton(onClick = { RoomsController.control("remove", trackId = entry.value.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSongSheet(hooks: RoomsHooks, canControl: Boolean, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<JamTrack>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var playlistIndex by remember { mutableStateOf(-1) }
    var showPlaylists by remember { mutableStateOf(false) }
    var added by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(query) {
        val clean = query.trim()
        if (clean.length < 2) {
            results = emptyList()
            searching = false
            return@LaunchedEffect
        }
        delay(450)
        searching = true
        results = try {
            hooks.searchTracks(clean)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyList()
        }
        searching = false
    }

    val visible = when {
        showPlaylists && playlistIndex >= 0 -> hooks.playlists.getOrNull(playlistIndex)?.second.orEmpty().take(80)
        else -> results
    }.distinctBy { it.id }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.surfaceContainerLow) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding().imePadding()) {
            Text(if (canControl) "Tambah lagu" else "Minta lagu", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(12.dp))
            if (!showPlaylists) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text("Cari lagu") }, singleLine = true, shape = CircleShape,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    onClick = { showPlaylists = true; playlistIndex = -1 },
                    shape = RoundedCornerShape(18.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                ) {
                    Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null)
                        }
                        Spacer(Modifier.width(14.dp))
                        Text("Pilih dari playlist", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (playlistIndex >= 0) playlistIndex = -1 else showPlaylists = false }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        if (playlistIndex >= 0) hooks.playlists.getOrNull(playlistIndex)?.first.orEmpty() else "Playlist-mu",
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.height(380.dp)) {
                if (showPlaylists && playlistIndex < 0) {
                    if (hooks.playlists.isEmpty()) item { Text("Belum ada playlist.", color = colors.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
                    itemsIndexed(hooks.playlists) { index, playlist ->
                        Row(Modifier.fillMaxWidth().clickable { playlistIndex = index }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(playlist.first, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("${playlist.second.size} lagu", color = colors.onSurfaceVariant)
                        }
                    }
                } else {
                    if (searching) item { Text("Mencari…", color = colors.onSurfaceVariant, modifier = Modifier.padding(16.dp)) }
                    items(visible, key = { it.id }) { item ->
                        val done = item.id in added
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            TrackArt(item.thumbnailUrl, 52.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.artist, color = colors.onSurfaceVariant, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    if (!done) {
                                        RoomsController.addOrRequestTrack(item, hooks.playNow)
                                        added = added + item.id
                                    }
                                }
                            ) { Icon(if (done) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = "Tambah") }
                        }
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Selesai", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun RequestsSheet(requests: List<RoomRequest>, hooks: RoomsHooks, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.surfaceContainerLow) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
            Text("Permintaan lagu", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LazyColumn(Modifier.height(420.dp)) {
                if (requests.isEmpty()) item { Text("Belum ada permintaan.", color = colors.onSurfaceVariant, modifier = Modifier.padding(vertical = 20.dp)) }
                items(requests, key = { it.id }) { request ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TrackArt(request.track.thumbnailUrl, 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(request.track.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${request.track.artist} · dari ${request.name}", color = colors.onSurfaceVariant, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { RoomsController.declineRequest(request) }) { Icon(Icons.Rounded.Close, contentDescription = "Tolak") }
                        IconButton(onClick = { RoomsController.acceptRequest(request, hooks.playNow) }) { Icon(Icons.Rounded.Check, contentDescription = "Terima") }
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteSheet(room: RoomInfo, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var shared by remember { mutableStateOf(false) }
    val matrix = remember(room.id) {
        runCatching {
            QRCodeWriter().encode(
                room.id, BarcodeFormat.QR_CODE, 0, 0,
                mapOf(EncodeHintType.MARGIN to 4, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M)
            )
        }.getOrNull()
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.surfaceContainerLow) {
        Column(
            Modifier.padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Undang ke ruang", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(formatRoomCode(room.id), fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            if (matrix != null) {
                Box(Modifier.size(240.dp).clip(RoundedCornerShape(24.dp)).background(Color.White)) { JamQrImage(matrix, "QR ruang ${room.id}") }
            }
            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Gabung ruang dengar \"${room.name}\" di Vyora. Kode: ${formatRoomCode(room.id)}")
                    }
                    context.startActivity(Intent.createChooser(send, "Bagikan undangan").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.onSurface, contentColor = colors.surface)
            ) {
                Icon(Icons.Rounded.IosShare, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Bagikan undangan", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Kode ruang", room.id))
                },
                modifier = Modifier.fillMaxWidth().height(58.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Salin kode", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = { RoomsController.shareInviteToPublicChat { ok -> shared = ok } },
                enabled = !shared,
                modifier = Modifier.fillMaxWidth().height(58.dp)
            ) {
                Icon(if (shared) Icons.Rounded.Check else Icons.Rounded.Headphones, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(if (shared) "Terkirim ke Obrolan umum" else "Kirim ke Obrolan umum", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ small pieces

@Composable
private fun TrackArt(url: String, size: Dp) {
    val shape = RoundedCornerShape(size * 0.2f)
    if (url.isBlank()) {
        Box(Modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        StableRemoteArtwork(url = url, contentDescription = null, modifier = Modifier.size(size).clip(shape), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun RoundButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick, shape = CircleShape, color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp, modifier = Modifier.size(56.dp)
    ) { Box(contentAlignment = Alignment.Center) { content() } }
}

@Composable
private fun SegmentedTabs(selected: Int, labels: List<String>, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(CircleShape).background(colors.surfaceContainerHigh).padding(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val active = index == selected
            val alpha by animateFloatAsState(if (active) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium), label = "segment")
            Box(
                Modifier.weight(1f).height(46.dp).clip(CircleShape)
                    .background(colors.surface.copy(alpha = alpha))
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) { Text(label, fontSize = 18.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium) }
        }
    }
}

private fun formatClock(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(total / 60L, total % 60L)
}
