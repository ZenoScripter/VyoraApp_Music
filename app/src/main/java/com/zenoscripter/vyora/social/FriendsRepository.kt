package com.zenoscripter.vyora.social

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class FriendEntry(val uid: String, val username: String, val displayName: String, val photo: String)

/**
 * Friend requests live under the RECEIVER: friendRequests/{receiver}/from/{sender}.
 * Accepting writes both friend copies and removes the request in one batch.
 */
object FriendsRepository {
    private val db = FirebaseFirestore.getInstance()

    fun incomingRequests(me: String): Flow<List<FriendEntry>> = callbackFlow {
        val reg = db.collection("friendRequests").document(me).collection("from")
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.map {
                    FriendEntry(
                        uid = it.getString("fromUid") ?: it.id,
                        username = it.getString("fromUsername").orEmpty(),
                        displayName = it.getString("fromName").orEmpty(),
                        photo = it.getString("fromPhoto").orEmpty(),
                    )
                }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    fun friends(me: String): Flow<List<FriendEntry>> = callbackFlow {
        val reg = db.collection("friends").document(me).collection("list")
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.map {
                    FriendEntry(
                        uid = it.id,
                        username = it.getString("username").orEmpty(),
                        displayName = it.getString("displayName").orEmpty(),
                        photo = it.getString("photo").orEmpty(),
                    )
                }.orEmpty().sortedBy { it.displayName.lowercase() })
            }
        awaitClose { reg.remove() }
    }

    /** Sends a request. The rules refuse duplicates, self-requests and blocked users. */
    suspend fun sendRequest(me: String, mine: ProfileSummary, target: Profile) {
        require(target.uid != me) { "Kamu tidak bisa menambahkan dirimu sendiri" }
        db.collection("friendRequests").document(target.uid).collection("from").document(me).set(
            mapOf(
                "fromUid" to me,
                "toUid" to target.uid,
                "fromName" to mine.displayName,
                "fromUsername" to mine.username,
                "fromPhoto" to mine.photo,
                "toName" to target.displayName,
                "toUsername" to target.username,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun accept(me: String, mine: ProfileSummary, from: FriendEntry) {
        val batch = db.batch()
        batch.set(db.collection("friends").document(me).collection("list").document(from.uid), mapOf(
            "username" to from.username, "displayName" to from.displayName, "photo" to from.photo,
            "since" to FieldValue.serverTimestamp(),
        ))
        batch.set(db.collection("friends").document(from.uid).collection("list").document(me), mapOf(
            "username" to mine.username, "displayName" to mine.displayName, "photo" to mine.photo,
            "since" to FieldValue.serverTimestamp(),
        ))
        batch.delete(db.collection("friendRequests").document(me).collection("from").document(from.uid))
        batch.commit().await()
    }

    suspend fun decline(me: String, from: FriendEntry) {
        db.collection("friendRequests").document(me).collection("from").document(from.uid).delete().await()
    }

    suspend fun remove(me: String, friendUid: String) {
        val batch = db.batch()
        batch.delete(db.collection("friends").document(me).collection("list").document(friendUid))
        batch.delete(db.collection("friends").document(friendUid).collection("list").document(me))
        batch.commit().await()
        deleteChat(me, friendUid)
        deleteChat(friendUid, me)
    }

    private suspend fun deleteChat(owner: String, other: String) {
        val thread = db.collection("chats").document(owner).collection("with").document(other)
        thread.collection("messages").get().await().documents.chunked(400).forEach { part ->
            val wipe = db.batch()
            part.forEach { wipe.delete(it.reference) }
            wipe.commit().await()
        }
        thread.delete().await()
    }
}

data class ProfileSummary(val username: String, val displayName: String, val photo: String)
