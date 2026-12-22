package com.zenoscripter.vyora.social

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class ChatMessage(val id: String, val fromUid: String, val text: String, val createdAtMs: Long)

data class ChatThread(
    val uid: String,
    val displayName: String,
    val username: String,
    val photo: String,
    val lastText: String,
    val unread: Int,
    val lastAtMs: Long,
)

/**
 * Private chat between two friends. Each message is stored in both copies of
 * the conversation, so each side only reads its own data.
 */
object ChatRepository {
    private val db = FirebaseFirestore.getInstance()
    const val MAX_LENGTH = 500

    fun threads(me: String): Flow<List<ChatThread>> = callbackFlow {
        val reg = db.collection("chats").document(me).collection("with")
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.map {
                    ChatThread(
                        uid = it.id,
                        displayName = it.getString("withName").orEmpty(),
                        username = it.getString("withUsername").orEmpty(),
                        photo = it.getString("withPhoto").orEmpty(),
                        lastText = it.getString("lastText").orEmpty(),
                        unread = (it.getLong("unread") ?: 0L).toInt(),
                        lastAtMs = it.getTimestamp("lastAt")?.toDate()?.time ?: 0L,
                    )
                }.orEmpty().sortedByDescending { it.lastAtMs })
            }
        awaitClose { reg.remove() }
    }

    fun messages(me: String, other: String): Flow<List<ChatMessage>> = callbackFlow {
        val reg = db.collection("chats").document(me).collection("with").document(other)
            .collection("messages").orderBy("createdAt")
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

    suspend fun send(me: String, mine: ProfileSummary, to: FriendEntry, text: String) {
        val body = text.trim()
        require(body.isNotEmpty()) { "Pesan kosong" }
        require(body.length <= MAX_LENGTH) { "Pesan terlalu panjang" }

        val msgId = db.collection("chats").document(me).collection("with").document(to.uid)
            .collection("messages").document().id
        val message = mapOf("fromUid" to me, "text" to body, "createdAt" to FieldValue.serverTimestamp())
        val batch = db.batch()
        batch.set(db.collection("chats").document(me).collection("with").document(to.uid)
            .collection("messages").document(msgId), message)
        batch.set(db.collection("chats").document(to.uid).collection("with").document(me)
            .collection("messages").document(msgId), message)
        batch.set(db.collection("chats").document(me).collection("with").document(to.uid), mapOf(
            "lastText" to body, "lastAt" to FieldValue.serverTimestamp(), "unread" to 0,
            "withName" to to.displayName, "withUsername" to to.username, "withPhoto" to to.photo,
        ), SetOptions.merge())
        batch.set(db.collection("chats").document(to.uid).collection("with").document(me), mapOf(
            "lastText" to body, "lastAt" to FieldValue.serverTimestamp(), "unread" to FieldValue.increment(1),
            "withName" to mine.displayName, "withUsername" to mine.username, "withPhoto" to mine.photo,
        ), SetOptions.merge())
        batch.commit().await()
    }

    suspend fun markRead(me: String, other: String) {
        db.collection("chats").document(me).collection("with").document(other)
            .set(mapOf("unread" to 0), SetOptions.merge()).await()
    }
}
