package com.zenoscripter.vyora.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.zenoscripter.vyora.data.local.VyoraDatabase
import com.zenoscripter.vyora.domain.Track
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import timber.log.Timber

/** Cadangan riwayat dengar di akun: history/{uid}/months/{yyyy-MM}. */
object CloudHistory {
    private val lock = Mutex()

    suspend fun sync(context: Context) = withContext(Dispatchers.IO) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext
        lock.withLock {
            try {
                val prefs = context.getSharedPreferences("cloud_history", Context.MODE_PRIVATE)
                val owner = prefs.getString("owner", null)
                // Ganti akun di HP yang sama: riwayat akun lama tidak ikut terunggah.
                if (owner != uid) {
                    // Dikosongkan hanya kalau akun lama sudah pernah tercadang, supaya tidak ada yang hilang.
                    val backedUp = owner != null && prefs.getLong("up_$owner", 0L) > 0L
                    if (backedUp) ListeningPulseStore(context).clear()
                    prefs.edit().putString("owner", uid)
                        .putLong("floor", if (owner == null || backedUp) 0L else System.currentTimeMillis())
                        .remove("restored2_$uid").remove("up_$uid")
                        .apply()
                }
                val months = FirebaseFirestore.getInstance().collection("history").document(uid).collection("months")
                if (!prefs.getBoolean("restored2_$uid", false)) {
                    restore(context, months.get(Source.SERVER).await().documents.map { it.data.orEmpty() })
                    prefs.edit().putBoolean("restored2_$uid", true).apply()
                }
                val now = System.currentTimeMillis()
                // Mundur satu hari supaya sesi yang durasinya bertambah ikut diperbarui.
                val since = maxOf(prefs.getLong("floor", 0L), prefs.getLong("up_$uid", 0L) - 86_400_000L)
                val events = VyoraDatabase.get(context).listenEventsDao().since(since)
                events.groupBy { Instant.ofEpochMilli(it.startedAt).atZone(ZoneOffset.UTC).toString().take(7) }
                    .forEach { (month, list) ->
                        list.chunked(300).forEach { part ->
                            val entries = part.associate { e ->
                                "${e.startedAt}_${e.trackId.hashCode()}" to JSONObject()
                                    .put("i", e.trackId).put("t", e.title).put("a", e.artist).put("al", e.album)
                                    .put("d", e.durationMs).put("v", e.videoUrl).put("th", e.thumbnailUrl)
                                    .put("lt", e.largeThumbnailUrl).put("s", e.source).put("l", e.listenedMs)
                                    .put("c", e.completed).put("at", e.startedAt).toString()
                            }
                            months.document(month).set(entries, SetOptions.merge()).await()
                        }
                    }
                prefs.edit().putLong("up_$uid", now).apply()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Timber.w(error, "Cloud history sync failed")
            }
        }
    }

    /** Lewat record() supaya total seumur hidup ikut terhitung dan tidak dobel. */
    private suspend fun restore(context: Context, documents: List<Map<String, Any>>) {
        val store = ListeningPulseStore(context)
        documents.flatMap { it.values }.filterIsInstance<String>().map { JSONObject(it) }
            .sortedBy { it.optLong("at") }
            .forEach { o ->
                val track = Track(
                    id = o.optString("i"), title = o.optString("t"), artist = o.optString("a"),
                    album = o.optString("al"), durationMs = o.optLong("d"), streamUrl = "",
                    videoUrl = o.optString("v"), thumbnailUrl = o.optString("th"),
                    largeThumbnailUrl = o.optString("lt"), source = o.optString("s"),
                    moodTags = setOf("music"), energy = 50, vocal = 50, replayScore = 60,
                    cacheScore = 50, accentStart = 0, accentEnd = 0
                )
                store.record(track, o.optLong("l"), o.optBoolean("c"), o.optLong("at"))
            }
    }
}
