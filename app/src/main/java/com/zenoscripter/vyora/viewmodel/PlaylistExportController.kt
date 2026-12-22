package com.zenoscripter.vyora.viewmodel

import android.content.Context
import android.net.Uri
import com.zenoscripter.vyora.data.playlistexport.PlaylistFileFormat
import com.zenoscripter.vyora.data.playlistexport.RemotePlaylistExportPlan
import com.zenoscripter.vyora.data.playlistexport.RemotePlaylistExportProgress
import com.zenoscripter.vyora.data.playlistexport.RemotePlaylistExporter
import com.zenoscripter.vyora.data.playlistexport.planRemotePlaylistExport
import com.zenoscripter.vyora.data.playlistexport.writePlaylistFile
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicAccountHttpException
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicEditRejected
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicPlaylistExporter
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicProtocolException
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicSession
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicSessionExpired
import com.zenoscripter.vyora.data.youtubemusic.YoutubeMusicSessionStore
import com.zenoscripter.vyora.domain.Playlist
import com.zenoscripter.vyora.feature.scrobbling.ListenBrainzLibrary
import com.zenoscripter.vyora.feature.scrobbling.ListenBrainzTrack
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.domain.items
import com.zenoscripter.vyora.domain.playableTracks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException

enum class PlaylistExportPhase { CHOOSE, SENDING, SAVING, SENT, PARTIAL, CANCELLED, FAILED, FILE_SAVED, FILE_FAILED }

enum class PlaylistExportError { NETWORK, SIGN_IN, SERVICE }

enum class PlaylistExportDestination { YOUTUBE_MUSIC, LISTENBRAINZ }

data class PlaylistExportUiState(
    val visible: Boolean = false,
    val playlistId: String = "",
    val title: String = "",
    val tracks: List<Track> = emptyList(),
    val plan: RemotePlaylistExportPlan = RemotePlaylistExportPlan(emptyList(), emptyList(), 0),
    val youtubeAccount: String? = null,
    val phase: PlaylistExportPhase = PlaylistExportPhase.CHOOSE,
    val added: Int = 0,
    val remoteUrl: String = "",
    val error: PlaylistExportError? = null,
    val savedFormat: PlaylistFileFormat? = null,
    val listenBrainzConnected: Boolean = false,
    val destination: PlaylistExportDestination = PlaylistExportDestination.YOUTUBE_MUSIC,
    val matchedTotal: Int = 0
) {
    val total: Int get() = plan.videoIds.size
}

class PlaylistExportController internal constructor(
    private val scope: CoroutineScope,
    private val context: Context,
    private val listenBrainz: ListenBrainzLibrary? = null
) {
    private val _state = MutableStateFlow(PlaylistExportUiState())
    val state: StateFlow<PlaylistExportUiState> = _state.asStateFlow()
    private var session: YoutubeMusicSession? = null
    private var job: Job? = null
    private var attempt = 0L

    fun open(playlist: Playlist) {
        job?.cancel()
        attempt++
        val tracks = playlist.items().flatMap { it.playableTracks() }
        _state.value = PlaylistExportUiState(
            visible = true,
            playlistId = playlist.id,
            title = playlist.name,
            tracks = tracks,
            plan = planRemotePlaylistExport(tracks),
            listenBrainzConnected = listenBrainz?.isConnected() == true
        )
        job = scope.launch {
            val active = withContext(Dispatchers.IO) {
                runCatching { YoutubeMusicSessionStore(context).load().active }
                    .onFailure { Timber.w(it, "youtube music session unavailable for export") }
                    .getOrNull()
            }
            session = active
            _state.update { it.copy(youtubeAccount = active?.account?.name?.ifBlank { active.account.handle }) }
        }
    }

    fun dismiss() {
        if (_state.value.phase == PlaylistExportPhase.SENDING) return
        job?.cancel()
        attempt++
        _state.value = PlaylistExportUiState()
    }

    fun back() {
        val phase = _state.value.phase
        if (phase == PlaylistExportPhase.SENDING || phase == PlaylistExportPhase.SAVING) return
        _state.update { it.copy(phase = PlaylistExportPhase.CHOOSE, error = null, added = 0, remoteUrl = "", savedFormat = null) }
    }

    fun exportToYoutubeMusic() {
        val current = _state.value
        val active = session ?: return
        if (current.phase != PlaylistExportPhase.CHOOSE || current.plan.videoIds.isEmpty()) return
        exportRemote(YoutubeMusicPlaylistExporter(active), current)
    }

    fun exportToListenBrainz() {
        val current = _state.value
        val library = listenBrainz ?: return
        if (current.phase != PlaylistExportPhase.CHOOSE || current.tracks.isEmpty() || !current.listenBrainzConnected) return
        _state.update {
            it.copy(
                phase = PlaylistExportPhase.SENDING,
                destination = PlaylistExportDestination.LISTENBRAINZ,
                added = 0,
                matchedTotal = current.tracks.size,
                remoteUrl = "",
                error = null
            )
        }
        job = scope.launch {
            try {
                val result = library.export(current.title, current.tracks.map { ListenBrainzTrack(it.title, it.artist) }) { url, saved ->
                    _state.update { it.copy(remoteUrl = url, added = saved) }
                }
                _state.update {
                    it.copy(phase = PlaylistExportPhase.SENT, added = result.matched, matchedTotal = result.total, remoteUrl = result.url)
                }
            } catch (error: CancellationException) {
                _state.update { if (it.visible) it.copy(phase = PlaylistExportPhase.CANCELLED) else it }
                throw error
            } catch (error: Exception) {
                Timber.w(error, "playlist export to listenbrainz failed")
                _state.update {
                    it.copy(
                        phase = if (it.remoteUrl.isBlank()) PlaylistExportPhase.FAILED else PlaylistExportPhase.PARTIAL,
                        error = PlaylistExportError.SERVICE
                    )
                }
            }
        }
    }

    private fun exportRemote(exporter: RemotePlaylistExporter, current: PlaylistExportUiState) {
        _state.update {
            it.copy(phase = PlaylistExportPhase.SENDING, destination = PlaylistExportDestination.YOUTUBE_MUSIC, added = 0, remoteUrl = "", error = null)
        }
        job = scope.launch {
            val progress = object : RemotePlaylistExportProgress {
                override fun onCreated(url: String) = _state.update { it.copy(remoteUrl = url) }
                override fun onAdded(added: Int) = _state.update { it.copy(added = added) }
            }
            try {
                withContext(Dispatchers.IO) { exporter.export(current.title, current.plan.videoIds, progress) }
                _state.update {
                    if (it.added < current.plan.videoIds.size) {
                        it.copy(phase = PlaylistExportPhase.PARTIAL, error = PlaylistExportError.SERVICE)
                    } else {
                        it.copy(phase = PlaylistExportPhase.SENT)
                    }
                }
            } catch (error: CancellationException) {
                _state.update { if (it.visible) it.copy(phase = PlaylistExportPhase.CANCELLED) else it }
                throw error
            } catch (error: Exception) {
                Timber.w(error, "playlist export to youtube music failed")
                _state.update {
                    it.copy(
                        phase = if (it.remoteUrl.isBlank()) PlaylistExportPhase.FAILED else PlaylistExportPhase.PARTIAL,
                        error = error.toExportError()
                    )
                }
            }
        }
    }

    fun cancel() {
        if (_state.value.phase == PlaylistExportPhase.SENDING) job?.cancel()
    }

    fun saveFile(uri: Uri, format: PlaylistFileFormat) {
        val current = _state.value
        if (current.phase != PlaylistExportPhase.CHOOSE && current.phase != PlaylistExportPhase.FILE_FAILED) return
        val saveAttempt = ++attempt
        _state.update { it.copy(phase = PlaylistExportPhase.SAVING, savedFormat = format) }
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val text = writePlaylistFile(current.title, current.tracks, format)
                    val output = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("No output stream")
                    output.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }.onFailure { Timber.w(it, "playlist file export failed") }.isSuccess
            }
            _state.update {
                if (saveAttempt != attempt || it.phase != PlaylistExportPhase.SAVING) it else it.copy(
                    phase = if (saved) PlaylistExportPhase.FILE_SAVED else PlaylistExportPhase.FILE_FAILED,
                    savedFormat = format
                )
            }
        }
    }

    private fun Exception.toExportError(): PlaylistExportError = when (this) {
        is YoutubeMusicSessionExpired -> PlaylistExportError.SIGN_IN
        is YoutubeMusicProtocolException, is YoutubeMusicAccountHttpException, is YoutubeMusicEditRejected -> PlaylistExportError.SERVICE
        is IOException -> PlaylistExportError.NETWORK
        else -> PlaylistExportError.SERVICE
    }
}
