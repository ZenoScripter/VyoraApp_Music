package com.zenoscripter.vyora.social

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.Icons
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import android.app.Activity
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val CardShape = RoundedCornerShape(22.dp)

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) { Column(Modifier.padding(16.dp)) { content() } }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
}

/** First-time setup: username, name and photo. Also used to edit the profile later. */
@Composable
fun ProfileEditScreen(uid: String, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var loaded by remember { mutableStateOf(false) }
    var isNew by remember { mutableStateOf(true) }
    var username by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(uid) {
        val existing = ProfileRepository.get(uid)
        if (existing != null) {
            isNew = false; username = existing.username; name = existing.displayName; bio = existing.bio; photo = existing.photo
        }
        loaded = true
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runCatching {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.let { photo = ProfileRepository.encodePhoto(it) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text(if (isNew) "Buat profilmu" else "Edit profil", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (!loaded) { CircularProgressIndicator(Modifier.padding(20.dp)); return@Column }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(name.ifBlank { username }, photo, size = 96.dp)
            Spacer(Modifier.height(0.dp))
            Column(Modifier.padding(start = 16.dp)) {
                OutlinedButton(onClick = { picker.launch("image/*") }) { Text(if (photo.isEmpty()) "Pilih foto" else "Ganti foto") }
                if (photo.isNotEmpty()) TextButton(onClick = { photo = "" }) { Text("Hapus foto") }
            }
        }
        SectionCard {
            OutlinedTextField(username, { if (isNew) username = it.lowercase() }, label = { Text("Username") },
                supportingText = { Text("Huruf kecil, angka, garis bawah. Tidak bisa diubah.") },
                enabled = isNew, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(name, { name = it.take(30) }, label = { Text("Nama tampilan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(bio, { bio = it.take(160) }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        }
        ErrorText(error)
        Button(
            onClick = {
                scope.launch {
                    busy = true; error = null
                    runCatching {
                        if (isNew) ProfileRepository.create(uid, username, name)
                        ProfileRepository.update(uid, name, bio, photo)
                    }.onSuccess { onDone() }.onFailure { error = it.message ?: "Gagal menyimpan" }
                    busy = false
                }
            },
            enabled = !busy && (!isNew || username.length >= 3),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) { Text("Simpan") }
    }
}

/** Friend requests, the friends list, and search by username. */
@Composable
fun FriendsScreen(me: String, onOpenChat: (FriendEntry) -> Unit) {
    val scope = rememberCoroutineScope()
    val incoming by FriendsRepository.incomingRequests(me).collectAsState(initial = emptyList())
    val friends by FriendsRepository.friends(me).collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<Profile?>(null) }
    var viewing by remember { mutableStateOf<String?>(null) }
    var removing by remember { mutableStateOf<FriendEntry?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(20.dp)) {
        item {
            Text("Teman", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(query, { query = it }, label = { Text("Cari username") }, singleLine = true, modifier = Modifier.weight(1f))
                Spacer(Modifier.height(0.dp))
                Button(onClick = {
                    scope.launch {
                        found = ProfileRepository.findByUsername(query)
                        message = if (found == null) "Username tidak ditemukan" else null
                    }
                }, modifier = Modifier.padding(start = 8.dp)) { Text("Cari") }
            }
            message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp)) }
            found?.let { p ->
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatar(p.displayName.ifBlank { p.username }, p.photo)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(p.displayName.ifBlank { p.username }, fontWeight = FontWeight.SemiBold)
                            Text("@${p.username}")
                        }
                        Button(onClick = {
                            scope.launch {
                                message = runCatching {
                                    val mine = ProfileRepository.get(me) ?: error("Profil belum dibuat")
                                    FriendsRepository.sendRequest(me, ProfileSummary(mine.username, mine.displayName, mine.photo), p)
                                    "Permintaan terkirim"
                                }.getOrElse { it.message }
                            }
                        }) { Text("Tambah") }
                    }
                }
            }
        }
        if (incoming.isNotEmpty()) item { Text("Permintaan masuk", Modifier.padding(top = 20.dp), fontWeight = FontWeight.SemiBold) }
        items(incoming, key = { "in-${it.uid}" }) { r ->
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar(r.displayName.ifBlank { r.username }, r.photo)
                    Text(r.displayName.ifBlank { "@${r.username}" }, Modifier.weight(1f).padding(start = 12.dp))
                    TextButton(onClick = { scope.launch {
                        val mine = ProfileRepository.get(me)
                        if (mine != null) FriendsRepository.accept(me, ProfileSummary(mine.username, mine.displayName, mine.photo), r)
                    } }) { Text("Terima") }
                    TextButton(onClick = { scope.launch { FriendsRepository.decline(me, r) } }) { Text("Tolak") }
                }
            }
        }
        item { Text("Daftar teman", Modifier.padding(top = 20.dp), fontWeight = FontWeight.SemiBold) }
        if (friends.isEmpty()) item { Text("Belum ada teman. Cari username temanmu di atas.", Modifier.padding(top = 6.dp)) }
        items(friends, key = { "f-${it.uid}" }) { f ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.surfaceContainerLow)))
                    .clickable { viewing = f.uid }
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(f.displayName.ifBlank { f.username }, f.photo, size = 50.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(f.displayName.ifBlank { "@${f.username}" }, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("@${f.username}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                FilledTonalIconButton(onClick = { onOpenChat(f) }) { Icon(Icons.AutoMirrored.Rounded.Chat, "Chat") }
                IconButton(onClick = { removing = f }) { Icon(Icons.Rounded.PersonRemove, "Hapus", tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
    viewing?.let { ProfileSheet(it) { viewing = null } }
    removing?.let { f ->
        ConfirmDialog("Hapus teman?", "${f.displayName.ifBlank { f.username }} dan obrolan kalian akan dihapus.", onYes = {
            scope.launch { runCatching { FriendsRepository.remove(me, f.uid) }.onFailure { message = "Gagal menghapus: ${it.message}" } }
        }, onDismiss = { removing = null })
    }
}

/** One private conversation. Every bubble row shows the sender's photo. */
@Composable
fun ChatScreen(me: String, friend: FriendEntry, myName: String, myUsername: String, myPhoto: String) {
    val scope = rememberCoroutineScope()
    val messages by ChatRepository.messages(me, friend.uid).collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(friend.uid, messages.size) { runCatching { ChatRepository.markRead(me, friend.uid) } }

    Column(Modifier.fillMaxSize().imePadding().aboveBottomBar().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            ProfileAvatar(friend.displayName.ifBlank { friend.username }, friend.photo, size = 40.dp)
            Text(friend.displayName.ifBlank { "@${friend.username}" }, Modifier.padding(start = 10.dp), fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(messages, key = { it.id }) { m ->
                val mine = m.fromUid == me
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom) {
                    if (!mine) ProfileAvatar(friend.displayName.ifBlank { friend.username }, friend.photo, size = 28.dp)
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(
                        containerColor = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer),
                        modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(m.text, Modifier.padding(12.dp),
                            color = if (mine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                    }
                    if (mine) ProfileAvatar(myName.ifBlank { myUsername }, myPhoto, size = 28.dp)
                }
            }
        }
        ErrorText(error)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(text, { text = it.take(ChatRepository.MAX_LENGTH) }, placeholder = { Text("Tulis pesan") },
                modifier = Modifier.weight(1f), maxLines = 4)
            Button(onClick = {
                scope.launch {
                    error = null
                    runCatching {
                        ChatRepository.send(me, ProfileSummary(myUsername, myName, myPhoto), friend, text)
                        text = ""
                    }.onFailure { error = it.message ?: "Gagal mengirim" }
                }
            }, modifier = Modifier.padding(start = 8.dp)) { Text("Kirim") }
        }
    }
}
