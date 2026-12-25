package com.zenoscripter.vyora.social

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.zenoscripter.vyora.domain.ListeningPulse
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object SocialExtras {
    private val db get() = FirebaseFirestore.getInstance()

    suspend fun publishStats(uid: String, pulse: ListeningPulse) {
        db.collection("stats").document(uid).set(
            mapOf(
                "streak" to pulse.streakDays,
                "minutes" to pulse.last30Days.totalListenMs / 60_000L,
                "plays" to pulse.last30Days.plays,
                "songs" to pulse.last30Days.topTracks.take(5).map { "${it.title.take(80)} · ${it.artist.take(60)}" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun block(me: String, other: String) =
        db.collection("blocks").document(me).collection("list").document(other)

    suspend fun isBlocked(me: String, other: String): Boolean = block(me, other).get().await().exists()

    suspend fun setBlocked(me: String, other: String, blocked: Boolean) {
        if (blocked) {
            block(me, other).set(mapOf("since" to FieldValue.serverTimestamp())).await()
            runCatching { FriendsRepository.remove(me, other) }
        } else {
            block(me, other).delete().await()
        }
    }

    suspend fun stats(uid: String): Map<String, Any>? = db.collection("stats").document(uid).get().await().data
}

@Composable
fun ConfirmDialog(title: String, text: String, onYes: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = { onDismiss(); onYes() }) { Text("Ya", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tidak") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(uid: String, onDismiss: () -> Unit) {
    val me = AccountService.currentUid
    val scope = rememberCoroutineScope()
    val profile by produceState<Profile?>(null, uid) { value = runCatching { ProfileRepository.get(uid) }.getOrNull() }
    val stats by produceState<Map<String, Any>?>(null, uid) { value = runCatching { SocialExtras.stats(uid) }.getOrNull() }
    var blocked by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(uid) { if (me != null) blocked = runCatching { SocialExtras.isBlocked(me, uid) }.getOrDefault(false) }
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val p = profile
            if (p == null) {
                CircularProgressIndicator(Modifier.padding(32.dp))
                return@Column
            }
            ProfileAvatar(p.displayName.ifBlank { p.username }, p.photo, size = 96.dp)
            Text(p.displayName.ifBlank { p.username }, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text("@${p.username}", color = colors.onSurfaceVariant)
            Column(Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceContainerHigh).padding(horizontal = 16.dp, vertical = 6.dp)) {
                val s = stats
                if (s == null) Text("Belum ada statistik.", Modifier.padding(vertical = 10.dp))
                else listOf("Streak" to "${s["streak"]} hari", "30 hari terakhir" to "${s["minutes"]} menit", "Diputar" to "${s["plays"]} kali").forEach { (label, value) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Text(label, Modifier.weight(1f))
                        Text(value, fontWeight = FontWeight.Bold)
                    }
                }
            }
            val songs = (stats?.get("songs") as? List<*>).orEmpty()
            if (songs.isNotEmpty()) {
                Text("Lagu andalan", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 6.dp))
                songs.forEachIndexed { i, song -> Text("${i + 1}.  $song", maxLines = 1, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) }
            }
            error?.let { Text(it, color = colors.error) }
            if (me != null && me != uid) {
                TextButton(
                    onClick = {
                        if (blocked) scope.launch { runCatching { SocialExtras.setBlocked(me, uid, false) }.onSuccess { blocked = false } }
                        else confirm = true
                    },
                    modifier = Modifier.padding(vertical = 8.dp)
                ) { Text(if (blocked) "Buka blokir" else "Blokir @${p.username}", color = colors.error) }
            }
        }
    }
    if (confirm && me != null) {
        ConfirmDialog("Blokir pengguna?", "Pertemanan dan obrolan kalian akan dihapus.", onYes = {
            scope.launch {
                runCatching { SocialExtras.setBlocked(me, uid, true) }
                    .onSuccess { blocked = true }
                    .onFailure { error = "Gagal memblokir: ${it.message}" }
            }
        }, onDismiss = { confirm = false })
    }
}
