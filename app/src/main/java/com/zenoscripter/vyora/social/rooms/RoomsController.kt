package com.zenoscripter.vyora.social.rooms

import android.os.SystemClock
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.zenoscripter.vyora.feature.jam.JamAction
import com.zenoscripter.vyora.feature.jam.JamGuestPermission
import com.zenoscripter.vyora.feature.jam.JamPlayerBridge
import com.zenoscripter.vyora.feature.jam.JamSessionState
import com.zenoscripter.vyora.feature.jam.JamTrack
import com.zenoscripter.vyora.social.AccountService
import com.zenoscripter.vyora.social.Profile
import com.zenoscripter.vyora.social.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * "Dengar Bersama": online listening rooms on Firestore.
 *
 * - rooms/{code}                 room settings + the host's playback snapshot
 * - rooms/{code}/members/{uid}   who is inside (heartbeat in lastSeen)
 * - rooms/{code}/messages/{id}   room chat
 * - rooms/{code}/requests/{id}   song requests waiting for the host
 * - rooms/{code}/commands/{id}   controls sent by guests when "everyone controls music" is on
 * - publicChat/{id}              "Obrolan umum"
 *
 * The host's player is the source of truth. Guests apply the snapshot through the same player bridge Unison uses.
 */
object RoomsController {
    private const val ACTIVE_WINDOW_MS = 90_000L
    private const val PUBLISH_TICK_MS = 2_000L
    private const val HEARTBEAT_MS = 8_000L
    private const val MEMBER_HEARTBEAT_MS = 25_000L
    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 8

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var bridge: JamPlayerBridge? = null

    private val _activeRooms = MutableStateFlow<List<RoomSummary>>(emptyList())
    val activeRooms: StateFlow<List<RoomSummary>> = _activeRooms.asStateFlow()
    private val _room = MutableStateFlow<RoomInfo?>(null)
    val room: StateFlow<RoomInfo?> = _room.asStateFlow()
    private val _members = MutableStateFlow<List<RoomMember>>(emptyList())
    val members: StateFlow<List<RoomMember>> = _members.asStateFlow()
    private val _messages = MutableStateFlow<List<RoomMessage>>(emptyList())
    val messages: StateFlow<List<RoomMessage>> = _messages.asStateFlow()
    private val _requests = MutableStateFlow<List<RoomRequest>>(emptyList())
    val requests: StateFlow<List<RoomRequest>> = _requests.asStateFlow()
    private val _publicMessages = MutableStateFlow<List<RoomMessage>>(emptyList())
    val publicMessages: StateFlow<List<RoomMessage>> = _publicMessages.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private var activeListener: ListenerRegistration? = null
    private var publicChatListener: ListenerRegistration? = null
    private val roomListeners = mutableListOf<ListenerRegistration>()
    private var publishJob: Job? = null
    private var memberJob: Job? = null
    private var currentRoomId: String? = null
    private var isHost = false
    private var lastPublishedQueue: List<String> = emptyList()
    private var lastPublishedAtMs = 0L
    private var lastPublishedPositionMs = 0L
    private var clockOffsetMs: Long? = null
    private var revision = 0L
    private val profileCache = HashMap<String, Profile?>()

    val currentUid: String? get() = AccountService.currentUid
    fun isHostNow(): Boolean = isHost
    fun clearError() { _error.value = null }

    fun attach(playerBridge: JamPlayerBridge) {
        bridge = playerBridge
    }

    suspend fun profileOf(uid: String): Profile? {
        if (profileCache.containsKey(uid)) return profileCache[uid]
        val profile = runCatching { ProfileRepository.get(uid) }.getOrNull()
        profileCache[uid] = profile
        return profile
    }

    // ---------------------------------------------------------------- active rooms + public chat

    fun startBrowsing() {
        if (activeListener == null) {
            activeListener = db.collection("rooms")
                .orderBy("lastActiveAt", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snap, failure ->
                    if (failure != null || snap == null) return@addSnapshotListener
                    val now = System.currentTimeMillis()
                    _activeRooms.value = snap.documents.mapNotNull { doc ->
                        val lastActive = doc.getTimestamp("lastActiveAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
                        val visible = doc.getBoolean("public") == true && doc.getBoolean("closed") != true
                        if (!visible || now - lastActive > ACTIVE_WINDOW_MS) return@mapNotNull null
                        RoomSummary(
                            id = doc.id,
                            name = doc.getString("name").orEmpty(),
                            hostUid = doc.getString("hostUid").orEmpty(),
                            hostName = doc.getString("hostName").orEmpty(),
                            listeners = (doc.getLong("listenerCount") ?: 1L).toInt().coerceAtLeast(1),
                            trackTitle = doc.getString("nowTitle").orEmpty(),
                            trackArtist = doc.getString("nowArtist").orEmpty(),
                            thumbnailUrl = doc.getString("nowThumb").orEmpty()
                        )
                    }
                }
        }
        if (publicChatListener == null) {
            publicChatListener = db.collection("publicChat")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .addSnapshotListener { snap, failure ->
                    if (failure != null || snap == null) return@addSnapshotListener
                    _publicMessages.value = snap.documents.mapNotNull(::toMessage).reversed()
                }
        }
    }

    fun stopBrowsing() {
        activeListener?.remove()
        activeListener = null
        publicChatListener?.remove()
        publicChatListener = null
    }

    suspend fun sendPublicMessage(text: String, replyTo: RoomMessage? = null) {
        val uid = currentUid ?: return
        val name = displayNameOf(uid)
        val clean = text.trim().take(400)
        if (clean.isEmpty()) return
        db.collection("publicChat").add(messageMap(uid, name, clean, replyTo, RoomMessage.KIND_TEXT, "", "")).await()
    }

    // ---------------------------------------------------------------- create / join / leave

    fun createRoom(name: String, isPublic: Boolean, everyoneControls: Boolean, allowRequests: Boolean, onDone: (Boolean) -> Unit = {}) {
        val uid = currentUid
        if (uid == null) {
            _error.value = "Masuk dulu untuk membuka ruang."
            onDone(false)
            return
        }
        scope.launch {
            _busy.value = true
            try {
                leaveInternal(notifyServer = true)
                val hostName = displayNameOf(uid)
                val id = generateFreeCode()
                val snap = bridge?.snapshot()
                val current = snap?.queue?.getOrNull(snap.currentIndex)
                val data = hashMapOf<String, Any?>(
                    "name" to name.trim().ifBlank { "Ruang $hostName" }.take(48),
                    "hostUid" to uid,
                    "hostName" to hostName,
                    "public" to isPublic,
                    "everyoneControls" to everyoneControls,
                    "allowRequests" to allowRequests,
                    "closed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "listenerCount" to 1,
                    "queue" to (snap?.queue.orEmpty().take(JamSessionState.MAX_QUEUE_SIZE).map { it.toMap() }),
                    "currentIndex" to (snap?.currentIndex ?: -1),
                    "currentMediaId" to (snap?.currentMediaId ?: ""),
                    "positionMs" to (snap?.positionMs ?: 0L),
                    "playWhenReady" to (snap?.playWhenReady ?: false),
                    "shuffle" to (snap?.shuffle ?: false),
                    "repeatMode" to (snap?.repeatMode ?: 0),
                    "nowTitle" to (current?.title ?: ""),
                    "nowArtist" to (current?.artist ?: ""),
                    "nowThumb" to (current?.thumbnailUrl ?: "")
                )
                db.collection("rooms").document(id).set(data).await()
                enter(id, host = true)
                onDone(true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _error.value = "Gagal membuka ruang: ${failure.message ?: "coba lagi"}"
                onDone(false)
            } finally {
                _busy.value = false
            }
        }
    }

    fun joinRoom(rawCode: String, onDone: (Boolean) -> Unit = {}) {
        val uid = currentUid
        if (uid == null) {
            _error.value = "Masuk dulu untuk bergabung."
            onDone(false)
            return
        }
        val code = normalizeRoomCode(rawCode)
        if (code.length != CODE_LENGTH) {
            _error.value = "Kode ruang harus $CODE_LENGTH karakter."
            onDone(false)
            return
        }
        scope.launch {
            _busy.value = true
            try {
                val doc = db.collection("rooms").document(code).get().await()
                if (!doc.exists() || doc.getBoolean("closed") == true) {
                    _error.value = "Ruang tidak ditemukan atau sudah ditutup."
                    onDone(false)
                    return@launch
                }
                if (currentRoomId != code) leaveInternal(notifyServer = true)
                enter(code, host = doc.getString("hostUid") == uid)
                onDone(true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _error.value = "Gagal bergabung: ${failure.message ?: "coba lagi"}"
                onDone(false)
            } finally {
                _busy.value = false
            }
        }
    }

    fun leaveRoom() {
        scope.launch { leaveInternal(notifyServer = true) }
    }

    private suspend fun generateFreeCode(): String {
        repeat(8) {
            val code = buildString { repeat(CODE_LENGTH) { append(CODE_ALPHABET.random()) } }
            val exists = db.collection("rooms").document(code).get().await().exists()
            if (!exists) return code
        }
        return buildString { repeat(CODE_LENGTH) { append(CODE_ALPHABET.random()) } }
    }

    private suspend fun enter(id: String, host: Boolean) {
        val uid = currentUid ?: return
        currentRoomId = id
        isHost = host
        revision = 0L
        lastPublishedQueue = emptyList()
        lastPublishedAtMs = 0L
        clockOffsetMs = null
        val roomRef = db.collection("rooms").document(id)
        val myName = displayNameOf(uid)
        roomRef.collection("members").document(uid).set(
            mapOf("name" to myName, "isHost" to host, "joinedAt" to FieldValue.serverTimestamp(), "lastSeen" to FieldValue.serverTimestamp())
        ).await()

        roomListeners += roomRef.addSnapshotListener { snap, failure ->
            if (failure != null || snap == null) return@addSnapshotListener
            if (!snap.exists()) {
                if (currentRoomId == id) {
                    _error.value = "Ruang sudah ditutup."
                    scope.launch { leaveInternal(notifyServer = false) }
                }
                return@addSnapshotListener
            }
            val info = toRoom(snap)
            _room.value = info
            if (info.closed && !isHost) {
                _error.value = "Host menutup ruang ini."
                scope.launch { leaveInternal(notifyServer = false) }
                return@addSnapshotListener
            }
            if (!isHost) applyToPlayer(info)
        }
        roomListeners += roomRef.collection("members").addSnapshotListener { snap, failure ->
            if (failure != null || snap == null) return@addSnapshotListener
            val now = System.currentTimeMillis()
            _members.value = snap.documents.mapNotNull { doc ->
                val lastSeen = doc.getTimestamp("lastSeen", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: now
                if (now - lastSeen > ACTIVE_WINDOW_MS) return@mapNotNull null
                RoomMember(doc.id, doc.getString("name").orEmpty(), doc.getBoolean("isHost") == true, lastSeen)
            }.sortedWith(compareByDescending<RoomMember> { it.isHost }.thenBy { it.name.lowercase() })
        }
        roomListeners += roomRef.collection("messages")
            .orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
            .addSnapshotListener { snap, failure ->
                if (failure != null || snap == null) return@addSnapshotListener
                _messages.value = snap.documents.mapNotNull(::toMessage).reversed()
            }
        roomListeners += roomRef.collection("requests")
            .orderBy("createdAt", Query.Direction.ASCENDING).limit(50)
            .addSnapshotListener { snap, failure ->
                if (failure != null || snap == null) return@addSnapshotListener
                _requests.value = snap.documents.mapNotNull { doc ->
                    val track = (doc.get("track") as? Map<*, *>)?.let(::mapToJamTrack) ?: return@mapNotNull null
                    RoomRequest(
                        id = doc.id,
                        uid = doc.getString("uid").orEmpty(),
                        name = doc.getString("name").orEmpty(),
                        track = track,
                        createdAtMs = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L
                    )
                }
            }
        if (host) {
            roomListeners += roomRef.collection("commands")
                .orderBy("createdAt", Query.Direction.ASCENDING).limit(30)
                .addSnapshotListener { snap, failure ->
                    if (failure != null || snap == null) return@addSnapshotListener
                    snap.documentChanges
                        .filter { it.type == com.google.firebase.firestore.DocumentChange.Type.ADDED }
                        .forEach { change -> handleCommand(roomRef, change.document) }
                }
            publishJob = scope.launch {
                while (isActive) {
                    publishPlayback(force = false)
                    delay(PUBLISH_TICK_MS)
                }
            }
        }
        memberJob = scope.launch {
            while (isActive) {
                delay(MEMBER_HEARTBEAT_MS)
                runCatching {
                    roomRef.collection("members").document(uid).update("lastSeen", FieldValue.serverTimestamp()).await()
                }
            }
        }
    }

    private suspend fun leaveInternal(notifyServer: Boolean) {
        val id = currentRoomId
        val uid = currentUid
        val wasHost = isHost
        publishJob?.cancel()
        publishJob = null
        memberJob?.cancel()
        memberJob = null
        roomListeners.forEach { it.remove() }
        roomListeners.clear()
        currentRoomId = null
        isHost = false
        _room.value = null
        _members.value = emptyList()
        _messages.value = emptyList()
        _requests.value = emptyList()
        if (notifyServer && id != null && uid != null) {
            runCatching {
                val roomRef = db.collection("rooms").document(id)
                roomRef.collection("members").document(uid).delete().await()
                if (wasHost) roomRef.update(mapOf("closed" to true, "public" to false, "lastActiveAt" to FieldValue.serverTimestamp())).await()
            }
        }
    }

    // ---------------------------------------------------------------- host: publish + commands

    fun publishNow() {
        if (isHost) scope.launch { publishPlayback(force = true) }
    }

    private suspend fun publishPlayback(force: Boolean) {
        val id = currentRoomId ?: return
        val snap = bridge?.snapshot() ?: return
        val now = SystemClock.elapsedRealtime()
        val queueIds = snap.queue.map { "${it.id}:${it.durationMs}" }
        val info = _room.value
        val queueChanged = queueIds != lastPublishedQueue
        val trackChanged = info == null || info.currentMediaId != snap.currentMediaId || info.currentIndex != snap.currentIndex
        val stateChanged = info == null || info.playWhenReady != snap.playWhenReady ||
            info.shuffle != snap.shuffle || info.repeatMode != snap.repeatMode
        val drifted = info != null && snap.playWhenReady && kotlin.math.abs(
            (lastPublishedPositionMs + (now - lastPublishedAtMs)) - snap.positionMs
        ) > 2_000L
        val heartbeatDue = now - lastPublishedAtMs >= HEARTBEAT_MS
        if (!force && !queueChanged && !trackChanged && !stateChanged && !drifted && !heartbeatDue) return
        val current = snap.queue.getOrNull(snap.currentIndex)
        val update = hashMapOf<String, Any?>(
            "currentIndex" to snap.currentIndex,
            "currentMediaId" to snap.currentMediaId,
            "positionMs" to snap.positionMs,
            "playWhenReady" to snap.playWhenReady,
            "shuffle" to snap.shuffle,
            "repeatMode" to snap.repeatMode,
            "updatedAt" to FieldValue.serverTimestamp(),
            "lastActiveAt" to FieldValue.serverTimestamp(),
            "listenerCount" to _members.value.size.coerceAtLeast(1),
            "nowTitle" to (current?.title ?: ""),
            "nowArtist" to (current?.artist ?: ""),
            "nowThumb" to (current?.thumbnailUrl ?: "")
        )
        if (queueChanged) update["queue"] = snap.queue.take(JamSessionState.MAX_QUEUE_SIZE).map { it.toMap() }
        try {
            db.collection("rooms").document(id).update(update).await()
            lastPublishedQueue = queueIds
            lastPublishedAtMs = now
            lastPublishedPositionMs = snap.positionMs
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Offline for a moment; the next tick retries.
        }
    }

    private fun handleCommand(roomRef: com.google.firebase.firestore.DocumentReference, doc: DocumentSnapshot) {
        val room = _room.value
        scope.launch {
            try {
                if (room?.everyoneControls == true) {
                    val action: JamAction? = when (doc.getString("type")) {
                        "play" -> JamAction.SetPlayWhenReady(true)
                        "pause" -> JamAction.SetPlayWhenReady(false)
                        "next" -> JamAction.Next
                        "previous" -> JamAction.Previous
                        "seek" -> JamAction.Seek(doc.getLong("positionMs") ?: 0L)
                        "select" -> JamAction.SelectIndex((doc.getLong("index") ?: 0L).toInt())
                        "remove" -> JamAction.RemoveTrack(doc.getString("trackId").orEmpty())
                        "add" -> (doc.get("track") as? Map<*, *>)?.let(::mapToJamTrack)?.let { JamAction.AddTrack(it) }
                        else -> null
                    }
                    if (action != null) bridge?.applyAction(action)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
            runCatching { roomRef.collection("commands").document(doc.id).delete().await() }
            publishPlayback(force = true)
        }
    }

    // ---------------------------------------------------------------- controls (host or guests when allowed)

    fun canControl(): Boolean {
        val info = _room.value ?: return false
        return isHost || info.everyoneControls
    }

    fun control(type: String, positionMs: Long = 0L, index: Int = 0, trackId: String = "") {
        val id = currentRoomId ?: return
        val uid = currentUid ?: return
        if (isHost) {
            scope.launch {
                val action: JamAction = when (type) {
                    "play" -> JamAction.SetPlayWhenReady(true)
                    "pause" -> JamAction.SetPlayWhenReady(false)
                    "next" -> JamAction.Next
                    "previous" -> JamAction.Previous
                    "seek" -> JamAction.Seek(positionMs)
                    "select" -> JamAction.SelectIndex(index)
                    "remove" -> JamAction.RemoveTrack(trackId)
                    else -> return@launch
                }
                bridge?.applyAction(action)
                publishPlayback(force = true)
            }
        } else if (canControl()) {
            scope.launch {
                runCatching {
                    db.collection("rooms").document(id).collection("commands").add(
                        mapOf("type" to type, "positionMs" to positionMs, "index" to index, "trackId" to trackId, "by" to uid, "createdAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
        }
    }

    /** Host adds straight to the queue; a guest with control sends a command; otherwise it becomes a request. */
    fun addOrRequestTrack(track: JamTrack, playNowIfEmpty: (JamTrack) -> Unit = {}) {
        val id = currentRoomId ?: return
        val uid = currentUid ?: return
        val info = _room.value ?: return
        scope.launch {
            val name = displayNameOf(uid)
            val tagged = track.copy(addedBy = name)
            try {
                when {
                    isHost -> {
                        val snap = bridge?.snapshot()
                        if (snap == null || snap.queue.isEmpty()) playNowIfEmpty(tagged) else bridge?.applyAction(JamAction.AddTrack(tagged))
                        publishPlayback(force = true)
                    }
                    info.everyoneControls -> db.collection("rooms").document(id).collection("commands").add(
                        mapOf("type" to "add", "track" to tagged.toMap(), "by" to uid, "createdAt" to FieldValue.serverTimestamp())
                    ).await()
                    info.allowRequests -> db.collection("rooms").document(id).collection("requests").add(
                        mapOf("uid" to uid, "name" to name, "track" to tagged.toMap(), "createdAt" to FieldValue.serverTimestamp())
                    ).await()
                    else -> _error.value = "Host belum mengizinkan permintaan lagu."
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _error.value = "Gagal menambah lagu: ${failure.message ?: "coba lagi"}"
            }
        }
    }

    fun acceptRequest(request: RoomRequest, playNowIfEmpty: (JamTrack) -> Unit = {}) {
        val id = currentRoomId ?: return
        if (!isHost) return
        scope.launch {
            val snap = bridge?.snapshot()
            if (snap == null || snap.queue.isEmpty()) playNowIfEmpty(request.track) else bridge?.applyAction(JamAction.AddTrack(request.track))
            runCatching { db.collection("rooms").document(id).collection("requests").document(request.id).delete().await() }
            publishPlayback(force = true)
        }
    }

    fun declineRequest(request: RoomRequest) {
        val id = currentRoomId ?: return
        if (!isHost) return
        scope.launch { runCatching { db.collection("rooms").document(id).collection("requests").document(request.id).delete().await() } }
    }

    // ---------------------------------------------------------------- chat

    fun sendMessage(text: String, replyTo: RoomMessage? = null) {
        val id = currentRoomId ?: return
        val uid = currentUid ?: return
        val clean = text.trim().take(400)
        if (clean.isEmpty()) return
        scope.launch {
            runCatching {
                db.collection("rooms").document(id).collection("messages")
                    .add(messageMap(uid, displayNameOf(uid), clean, replyTo, RoomMessage.KIND_TEXT, "", "")).await()
            }.onFailure {
                if (it is CancellationException) throw it
                _error.value = "Pesan gagal terkirim."
            }
        }
    }

    fun pinMessage(message: RoomMessage?) {
        val id = currentRoomId ?: return
        if (!isHost) return
        scope.launch {
            runCatching {
                db.collection("rooms").document(id).update(
                    mapOf("pinnedName" to (message?.name ?: ""), "pinnedText" to (message?.text ?: ""))
                ).await()
            }
        }
    }

    /** Posts an invitation card for the current room into "Obrolan umum". */
    fun shareInviteToPublicChat(onDone: (Boolean) -> Unit) {
        val info = _room.value
        val uid = currentUid
        if (info == null || uid == null) {
            onDone(false)
            return
        }
        scope.launch {
            val ok = runCatching {
                db.collection("publicChat").add(
                    messageMap(uid, displayNameOf(uid), "Ayo dengar bareng!", null, RoomMessage.KIND_INVITE, info.id, info.name)
                ).await()
            }.isSuccess
            onDone(ok)
        }
    }

    // ---------------------------------------------------------------- helpers

    private fun applyToPlayer(info: RoomInfo) {
        val playerBridge = bridge ?: return
        // Selisih jam antar HP dibuang: pakai selisih terkecil yang pernah teramati.
        val rawAge = System.currentTimeMillis() - info.updatedAtMs
        val offset = minOf(clockOffsetMs ?: rawAge, rawAge).also { clockOffsetMs = it }
        val hostPosition = info.positionMs + if (info.playWhenReady) (rawAge - offset).coerceIn(0L, 10_000L) else 0L
        revision += 1
        val state = JamSessionState(
            sessionId = info.id,
            hostId = info.hostUid,
            revision = revision,
            createdAt = 0L,
            participants = emptyList(),
            queue = info.queue,
            currentIndex = info.currentIndex,
            currentMediaId = info.currentMediaId,
            positionMs = hostPosition,
            playWhenReady = info.playWhenReady,
            shuffle = info.shuffle,
            repeatMode = info.repeatMode,
            permission = JamGuestPermission.HostOnly,
            updatedAtElapsedMs = SystemClock.elapsedRealtime()
        )
        scope.launch {
            try {
                playerBridge.applyRemoteState(state)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun displayNameOf(uid: String): String =
        profileOf(uid)?.displayName?.takeIf { it.isNotBlank() } ?: "Pendengar"

    private fun messageMap(uid: String, name: String, text: String, replyTo: RoomMessage?, kind: String, roomId: String, roomName: String): Map<String, Any> =
        mapOf(
            "uid" to uid,
            "name" to name,
            "text" to text,
            "createdAt" to FieldValue.serverTimestamp(),
            "replyToName" to (replyTo?.name ?: ""),
            "replyToText" to (replyTo?.text?.take(120) ?: ""),
            "kind" to kind,
            "inviteRoomId" to roomId,
            "inviteRoomName" to roomName
        )

    private fun toRoom(doc: DocumentSnapshot): RoomInfo {
        val queue = (doc.get("queue") as? List<*>)?.mapNotNull { (it as? Map<*, *>)?.let(::mapToJamTrack) }.orEmpty()
        return RoomInfo(
            id = doc.id,
            name = doc.getString("name").orEmpty(),
            hostUid = doc.getString("hostUid").orEmpty(),
            hostName = doc.getString("hostName").orEmpty(),
            isPublic = doc.getBoolean("public") == true,
            everyoneControls = doc.getBoolean("everyoneControls") == true,
            allowRequests = doc.getBoolean("allowRequests") != false,
            queue = queue,
            currentIndex = (doc.getLong("currentIndex") ?: -1L).toInt(),
            currentMediaId = doc.getString("currentMediaId").orEmpty(),
            positionMs = doc.getLong("positionMs") ?: 0L,
            playWhenReady = doc.getBoolean("playWhenReady") == true,
            shuffle = doc.getBoolean("shuffle") == true,
            repeatMode = (doc.getLong("repeatMode") ?: 0L).toInt(),
            updatedAtMs = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
                ?: System.currentTimeMillis(),
            closed = doc.getBoolean("closed") == true,
            pinnedName = doc.getString("pinnedName").orEmpty(),
            pinnedText = doc.getString("pinnedText").orEmpty()
        )
    }

    private fun toMessage(doc: DocumentSnapshot): RoomMessage? {
        val text = doc.getString("text") ?: return null
        return RoomMessage(
            id = doc.id,
            uid = doc.getString("uid").orEmpty(),
            name = doc.getString("name").orEmpty(),
            text = text,
            createdAtMs = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: 0L,
            replyToName = doc.getString("replyToName").orEmpty(),
            replyToText = doc.getString("replyToText").orEmpty(),
            kind = doc.getString("kind") ?: RoomMessage.KIND_TEXT,
            inviteRoomId = doc.getString("inviteRoomId").orEmpty(),
            inviteRoomName = doc.getString("inviteRoomName").orEmpty()
        )
    }
}
