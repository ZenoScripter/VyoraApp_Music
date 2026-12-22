package com.zenoscripter.vyora.social

import android.graphics.Bitmap
import android.util.Base64
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

data class Profile(
    val uid: String,
    val username: String,
    val displayName: String,
    val bio: String,
    /** data:image/jpeg;base64,... or empty when there is no photo. */
    val photo: String,
)

/** Profiles (public) and username reservations. Every profile has a photo field. */
object ProfileRepository {
    private val db = FirebaseFirestore.getInstance()
    const val MAX_PHOTO_CHARS = 200_000
    private val usernameRegex = Regex("^[a-z0-9_]{3,20}$")

    fun observe(uid: String): Flow<Profile?> = callbackFlow {
        val reg = db.collection("profiles").document(uid).addSnapshotListener { snap, _ ->
            trySend(snap?.takeIf { it.exists() }?.let(::toProfile))
        }
        awaitClose { reg.remove() }
    }

    suspend fun get(uid: String): Profile? =
        db.collection("profiles").document(uid).get().await().takeIf { it.exists() }?.let(::toProfile)

    /** Creates the profile and reserves the username in one transaction. */
    suspend fun create(uid: String, username: String, displayName: String) {
        val name = username.trim().lowercase()
        require(usernameRegex.matches(name)) { "Username 3-20 karakter: huruf kecil, angka, garis bawah" }
        val nameRef = db.collection("usernames").document(name)
        val profileRef = db.collection("profiles").document(uid)
        db.runTransaction { tx ->
            if (tx.get(nameRef).exists()) throw IllegalStateException("Username sudah dipakai")
            tx.set(nameRef, mapOf("uid" to uid))
            tx.set(profileRef, mapOf(
                "username" to name,
                "displayName" to displayName.trim().ifEmpty { name },
                "bio" to "",
                "photo" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ))
        }.await()
    }

    /** Updates name, bio and photo. The username never changes. */
    suspend fun update(uid: String, displayName: String, bio: String, photo: String) {
        require(photo.length <= MAX_PHOTO_CHARS) { "Foto terlalu besar" }
        db.collection("profiles").document(uid).set(
            mapOf(
                "displayName" to displayName.trim().take(30),
                "bio" to bio.trim().take(160),
                "photo" to photo,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            SetOptions.merge(),
        ).await()
    }

    suspend fun findByUsername(input: String): Profile? {
        val name = input.trim().lowercase().removePrefix("@")
        if (!usernameRegex.matches(name)) return null
        val uid = db.collection("usernames").document(name).get().await().getString("uid") ?: return null
        return get(uid)
    }

    /** Scales a picked photo down and encodes it as a small JPEG data URL. */
    fun encodePhoto(bitmap: Bitmap): String {
        val side = 256
        val scaled = Bitmap.createScaledBitmap(bitmap, side, side, true)
        val out = ByteArrayOutputStream()
        var quality = 82
        do {
            out.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            quality -= 10
        } while (out.size() > MAX_PHOTO_CHARS * 3 / 4 && quality >= 40)
        return "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun toProfile(doc: com.google.firebase.firestore.DocumentSnapshot) = Profile(
        uid = doc.id,
        username = doc.getString("username").orEmpty(),
        displayName = doc.getString("displayName").orEmpty(),
        bio = doc.getString("bio").orEmpty(),
        photo = doc.getString("photo").orEmpty(),
    )
}
