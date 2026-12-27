package com.zenoscripter.vyora.data

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber

/** Backup lengkap (playlist, favorit, koleksi, riwayat, pengaturan) per akun di Firestore. */
object CloudBackup {
    private const val CHUNK = 700 * 1024
    private const val MAX_BYTES = 8 * 1024 * 1024
    private const val INTERVAL_MS = 5 * 60_000L
    private val lock = Mutex()

    /** Pulihkan dulu untuk akun yang baru di HP ini; sesudah itu baru boleh mengunggah. */
    suspend fun sync(context: Context, restore: suspend (Uri) -> Unit) = withContext(Dispatchers.IO) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext
        lock.withLock {
            val file = File(context.cacheDir, "cloud-backup.zip")
            try {
                val prefs = context.getSharedPreferences("cloud_backup", Context.MODE_PRIVATE)
                val meta = FirebaseFirestore.getInstance().collection("backups").document(uid)
                val parts = meta.collection("parts")
                if (prefs.getString("owner", null) != uid) {
                    val saved = meta.get(Source.SERVER).await()
                    if (saved.exists()) {
                        val generation = saved.getString("generation") ?: throw IOException("Backup rusak")
                        val count = saved.getLong("count")?.toInt() ?: throw IOException("Backup rusak")
                        file.outputStream().use { out ->
                            repeat(count) { index ->
                                val part = parts.document("${generation}_$index").get(Source.SERVER).await()
                                out.write(part.getBlob("data")?.toBytes() ?: throw IOException("Bagian backup hilang"))
                            }
                        }
                        restore(Uri.fromFile(file))
                        // Riwayat bulanan digabungkan lagi di atas isi backup.
                        context.getSharedPreferences("cloud_history", Context.MODE_PRIVATE)
                            .edit().remove("restored2_$uid").apply()
                        prefs.edit().putLong("uploadedAt", System.currentTimeMillis()).apply()
                    } else {
                        prefs.edit().putLong("uploadedAt", 0L).apply()
                    }
                    prefs.edit().putString("owner", uid).apply()
                }
                val now = System.currentTimeMillis()
                if (now - prefs.getLong("uploadedAt", 0L) < INTERVAL_MS) return@withLock
                VyoraBackupManager(context).exportTo(Uri.fromFile(file))
                if (file.length() > MAX_BYTES) {
                    Timber.w("Cloud backup too large: %d bytes", file.length())
                    return@withLock
                }
                val old = meta.get(Source.SERVER).await()
                val generation = now.toString()
                var count = 0
                file.inputStream().use { input ->
                    val buffer = ByteArray(CHUNK)
                    while (true) {
                        var size = 0
                        while (size < CHUNK) {
                            val read = input.read(buffer, size, CHUNK - size)
                            if (read < 0) break
                            size += read
                        }
                        if (size == 0) break
                        parts.document("${generation}_$count")
                            .set(mapOf("data" to Blob.fromBytes(buffer.copyOf(size)))).await()
                        count++
                    }
                }
                // Penunjuk diganti paling akhir, jadi unggahan putus tidak merusak backup lama.
                meta.set(mapOf("generation" to generation, "count" to count, "updatedAt" to FieldValue.serverTimestamp())).await()
                prefs.edit().putLong("uploadedAt", now).apply()
                val oldGeneration = old.getString("generation")
                repeat(old.getLong("count")?.toInt() ?: 0) { parts.document("${oldGeneration}_$it").delete().await() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Timber.w(error, "Cloud backup failed")
            } finally {
                file.delete()
            }
        }
    }
}
