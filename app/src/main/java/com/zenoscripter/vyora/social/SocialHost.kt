package com.zenoscripter.vyora.social

import com.zenoscripter.vyora.ui.SetupAccountStage
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.animation.animateColorAsState
import androidx.activity.compose.BackHandler
import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Area sosial di tab Kamu. Saat dibuka: loading, lalu login (kalau belum),
 * setup profil (kalau belum punya), atau tab Teman / Obrolan / Profil.
 */
@Composable
fun SocialHost(activity: Activity, onClose: () -> Unit, onOpenJam: () -> Unit = {}) {
    val uid by AccountService.uid.collectAsState()
    var profile by remember { mutableStateOf<Profile?>(null) }
    var needsProfile by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var chatWith by remember { mutableStateOf<FriendEntry?>(null) }
    var section by remember { mutableStateOf(0) } // 0 teman, 1 obrolan, 2 profil

    LaunchedEffect(uid) {
        profile = null; needsProfile = false; checked = false; chatWith = null
        val u = uid
        if (u != null) {
            val p = ProfileRepository.get(u)
            profile = p
            needsProfile = p == null
        }
        checked = true
    }

    var askSignOut by remember { mutableStateOf(false) }
    if (askSignOut) ConfirmDialog("Keluar akun?", "Kamu harus masuk lagi untuk memakai fitur teman.", onYes = { AccountService.signOut() }, onDismiss = { askSignOut = false })

    BackHandler(enabled = chatWith != null) { chatWith = null }

    Column(Modifier.fillMaxSize()) {
        val u = uid
        val me = profile

        // Header ringkas supaya daftar di bawahnya punya ruang.
        if (u != null && me != null && chatWith == null) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), MaterialTheme.colorScheme.surface)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") }
                    ProfileAvatar(me.displayName.ifBlank { me.username }, me.photo, size = 52.dp)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(me.displayName.ifBlank { me.username }, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("@${me.username}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { askSignOut = true }) { Text("Keluar", color = MaterialTheme.colorScheme.error) }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(4.dp)) {
                    listOf("Teman", "Obrolan", "Profil").forEachIndexed { i, label ->
                        val selected = section == i
                        val fill by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, tween(260), label = "tab")
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(50)).background(fill)
                                .clickable { section = i }.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        when {
            !checked -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            u == null -> Box(Modifier.fillMaxSize().statusBarsPadding().aboveBottomBar()) {
                SetupAccountStage(onDone = {}, onSkip = onClose)
            }
            needsProfile -> Box(Modifier.statusBarsPadding().aboveBottomBar()) {
                ProfileEditScreen(uid = u, onDone = { needsProfile = false; section = 0 })
            }
            chatWith != null -> {
                val m = profile
                if (m != null) {
                    Column(Modifier.fillMaxSize().statusBarsPadding()) {
                        TextButton(onClick = { chatWith = null }) { Text("< Kembali") }
                        ChatScreen(me = u, friend = chatWith!!, myName = m.displayName,
                        myUsername = m.username, myPhoto = m.photo)
                    }
                }
            }
            else -> AnimatedContent(
                modifier = Modifier.weight(1f).aboveBottomBar(),
                targetState = section,
                transitionSpec = {
                    (slideInHorizontally(tween(260)) { it / 6 } + fadeIn(tween(260)))
                        .togetherWith(slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(200)))
                },
                label = "social-section"
            ) { s ->
                when (s) {
                    1 -> ChatThreadsList(me = u, onOpen = { chatWith = it })
                    2 -> ProfileEditScreen(uid = u, onDone = { section = 0 })
                    else -> FriendsScreen(me = u, onOpenChat = { chatWith = it })
                }
            }
        }
    }
}

/** Tab Obrolan: semua percakapan dengan foto teman, terbaru di atas. */
@Composable
private fun ChatThreadsList(me: String, onOpen: (FriendEntry) -> Unit) {
    val threads by ChatRepository.threads(me).collectAsState(initial = emptyList())
    if (threads.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(40.dp))
            Text("Belum ada obrolan", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Text("Buka tab Teman lalu pilih Chat dari temanmu.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        items(threads, key = { it.uid }) { t ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.surfaceContainerLow)))
                    .clickable { onOpen(FriendEntry(t.uid, t.username, t.displayName, t.photo)) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(t.displayName.ifBlank { t.username }, t.photo)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(t.displayName.ifBlank { "@${t.username}" }, fontWeight = FontWeight.SemiBold)
                    Text(t.lastText, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (t.unread > 0) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primary).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("${t.unread}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
