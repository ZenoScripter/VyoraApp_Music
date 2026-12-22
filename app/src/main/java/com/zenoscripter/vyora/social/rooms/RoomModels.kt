package com.zenoscripter.vyora.social.rooms

import com.zenoscripter.vyora.feature.jam.JamTrack

/** A public room as shown in "Ruang aktif". */
data class RoomSummary(
    val id: String,
    val name: String,
    val hostUid: String,
    val hostName: String,
    val listeners: Int,
    val trackTitle: String,
    val trackArtist: String,
    val thumbnailUrl: String
)

/** Full state of the room the user is in. Playback fields mirror what the host's player is doing. */
data class RoomInfo(
    val id: String,
    val name: String,
    val hostUid: String,
    val hostName: String,
    val isPublic: Boolean,
    val everyoneControls: Boolean,
    val allowRequests: Boolean,
    val queue: List<JamTrack>,
    val currentIndex: Int,
    val currentMediaId: String,
    val positionMs: Long,
    val playWhenReady: Boolean,
    val shuffle: Boolean,
    val repeatMode: Int,
    val updatedAtMs: Long,
    val closed: Boolean,
    val pinnedName: String,
    val pinnedText: String
) {
    val currentTrack: JamTrack?
        get() = queue.getOrNull(currentIndex) ?: queue.firstOrNull { it.id == currentMediaId }
}

data class RoomMember(val uid: String, val name: String, val isHost: Boolean, val lastSeenMs: Long)

data class RoomMessage(
    val id: String,
    val uid: String,
    val name: String,
    val text: String,
    val createdAtMs: Long,
    val replyToName: String,
    val replyToText: String,
    val kind: String,
    val inviteRoomId: String,
    val inviteRoomName: String
) {
    val isInvite: Boolean get() = kind == KIND_INVITE

    companion object {
        const val KIND_TEXT = "text"
        const val KIND_INVITE = "invite"
    }
}

data class RoomRequest(val id: String, val uid: String, val name: String, val track: JamTrack, val createdAtMs: Long)

internal fun JamTrack.toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "title" to title,
    "artist" to artist,
    "durationMs" to durationMs,
    "thumbnailUrl" to thumbnailUrl,
    "addedBy" to addedBy
)

internal fun mapToJamTrack(raw: Map<*, *>): JamTrack? {
    val id = raw["id"] as? String ?: return null
    if (id.isBlank()) return null
    return JamTrack(
        id = id,
        title = raw["title"] as? String ?: "",
        artist = raw["artist"] as? String ?: "",
        durationMs = (raw["durationMs"] as? Number)?.toLong() ?: 0L,
        thumbnailUrl = raw["thumbnailUrl"] as? String ?: "",
        addedBy = raw["addedBy"] as? String ?: ""
    )
}

/** Grouped "ABCD EFGH" display of a room code. */
fun formatRoomCode(code: String): String = code.chunked(4).joinToString(" ")

fun normalizeRoomCode(input: String): String = input.filter { it.isLetterOrDigit() }.uppercase()
