package com.zenoscripter.vyora.social

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Photos and chat for a Jam (Dengar bareng) session. Jam's own participant list
 * has no photo, so each signed-in guest also writes its profile under the session
 * code. Jam itself is not changed.
 */
object JamSocial {
    private val db = FirebaseFirestore.getInstance()

    data class MemberProfile(val guestId: String, val uid: String, val name: String, val photo: String)

    /** Called by a signed-in guest after joining. Uses the guest id Jam already assigned. */
    suspend fun publishMyProfile(sessionCode: String, guestId: String) {
        val uid = AccountService.currentUid ?: return
        val profile = ProfileRepository.get(uid) ?: return
        db.collection("jamMembers").document(sessionCode).collection("items").document(guestId).set(
            mapOf("uid" to uid, "name" to profile.displayName, "photo" to profile.photo,
                "updatedAt" to FieldValue.serverTimestamp()),
            SetOptions.merge(),
        ).await()
    }

    fun members(sessionCode: String): Flow<Map<String, MemberProfile>> = callbackFlow {
        val reg = db.collection("jamMembers").document(sessionCode).collection("items")
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.associate {
                    it.id to MemberProfile(
                        guestId = it.id,
                        uid = it.getString("uid").orEmpty(),
                        name = it.getString("name").orEmpty(),
                        photo = it.getString("photo").orEmpty(),
                    )
                }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    fun chat(sessionCode: String): Flow<List<ChatMessage>> = callbackFlow {
        val reg = db.collection("roomChat").document(sessionCode).collection("items")
            .orderBy("createdAt").limitToLast(100)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.map {
                    ChatMessage(
                        id = it.id,
                        fromUid = it.getString("fromUid").orEmpty(),
                        text = it.getString("text").orEmpty(),
                        createdAtMs = it.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis(),
                    )
                }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    suspend fun sendChat(sessionCode: String, text: String) {
        val uid = AccountService.currentUid ?: error("Masuk dulu untuk chat")
        val body = text.trim()
        require(body.isNotEmpty()) { "Pesan kosong" }
        require(body.length <= 300) { "Pesan terlalu panjang" }
        db.collection("roomChat").document(sessionCode).collection("items").add(
            mapOf("fromUid" to uid, "text" to body, "createdAt" to FieldValue.serverTimestamp())
        ).await()
    }
}

/** Round photo for a Jam participant, from the Firestore profile written on join. */
@Composable
fun JamMemberAvatar(name: String, photo: String, size: androidx.compose.ui.unit.Dp = 40.dp) {
    ProfileAvatar(name = name, photo = photo, size = size)
}

/** Chat panel to show under the Jam controls. Only members can read and write. */
@Composable
fun JamChatPanel(sessionCode: String, meUid: String?, members: Map<String, JamSocial.MemberProfile>) {
    val scope = rememberCoroutineScope()
    val messages by JamSocial.chat(sessionCode).collectAsState(initial = emptyList())
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val byUid = members.values.associateBy { it.uid }

    Column(Modifier.fillMaxWidth().padding(12.dp)) {
        Text("Obrolan ruang", color = MaterialTheme.colorScheme.onSurface)
        LazyColumn(Modifier.fillMaxWidth().height(220.dp)) {
            items(messages, key = { it.id }) { m ->
                val sender = byUid[m.fromUid]
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar(name = sender?.name ?: "?", photo = sender?.photo.orEmpty(), size = 28.dp)
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(sender?.name ?: "Anggota", color = MaterialTheme.colorScheme.primary)
                        Text(m.text)
                    }
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(text, { text = it.take(300) }, placeholder = { Text("Tulis pesan") },
                modifier = Modifier.weight(1f), maxLines = 3)
            Button(onClick = {
                scope.launch {
                    error = null
                    runCatching { JamSocial.sendChat(sessionCode, text) }
                        .onSuccess { text = "" }
                        .onFailure { error = it.message ?: "Gagal mengirim" }
                }
            }, modifier = Modifier.padding(start = 8.dp)) { Text("Kirim") }
        }
    }
}
