package com.zenoscripter.vyora.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zenoscripter.vyora.data.editorial.EditorialPick
import com.zenoscripter.vyora.data.editorial.EditorialPickCatalog
import com.zenoscripter.vyora.data.editorial.EditorialPickCovers
import com.zenoscripter.vyora.data.editorial.EditorialPickPlaylist
import com.zenoscripter.vyora.data.editorial.EditorialPickSource
import com.zenoscripter.vyora.data.editorial.EditorialPicksRepository
import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItem
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItemKind
import com.zenoscripter.vyora.ui.i18n.editorialPickLabel
import com.zenoscripter.vyora.ui.i18n.editorialPickTitle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

@Immutable
data class EditorialPicksState(val code: String = "", val cards: List<YoutubeMusicHomeItem> = emptyList())

class EditorialPicksViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EditorialPicksRepository.get(application)
    private val _state = MutableStateFlow(EditorialPicksState())
    val state: StateFlow<EditorialPicksState> = _state.asStateFlow()
    private var job: Job? = null
    private var loadedAtMs = 0L

    fun load(code: String) {
        val current = _state.value
        val fresh = System.currentTimeMillis() - loadedAtMs < REFRESH_MS
        if (current.code == code && (job?.isActive == true || (current.cards.size == EditorialPick.entries.size && fresh))) return
        job?.cancel()
        if (current.code != code) _state.value = EditorialPicksState(code)
        job = viewModelScope.launch {
            val sources = EditorialPickCatalog.sources(code)
            publish(code, cards(sources, code) { repository.cached(it) })
            val fetched = cards(sources, code) { repository.playlist(it) }
            if (fetched.isNotEmpty()) loadedAtMs = System.currentTimeMillis()
            publish(code, fetched)
        }
    }

    private suspend fun cards(
        sources: List<EditorialPickSource>,
        code: String,
        load: suspend (EditorialPickSource) -> EditorialPickPlaylist?
    ): List<YoutubeMusicHomeItem> = coroutineScope {
        sources.map { source ->
            async {
                try {
                    load(source)?.let { card(source, it, code) }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    Timber.w(error, "Editorial pick card failed")
                    null
                }
            }
        }.awaitAll().filterNotNull()
    }

    private fun card(source: EditorialPickSource, playlist: EditorialPickPlaylist, code: String): YoutubeMusicHomeItem? {
        val lead = playlist.tracks.firstOrNull() ?: return null
        val title = editorialPickTitle(source.pick, code)
        val cover = EditorialPickCovers.coverUrl(playlist.coverUrl, lead.artworkUrl)
        return YoutubeMusicHomeItem(
            key = source.playlistId,
            kind = YoutubeMusicHomeItemKind.Playlist,
            title = title,
            subtitle = editorialPickLabel(source.pick, code),
            thumbnailUrl = cover,
            playlist = PlaylistHit(title = title, author = playlist.leadArtists, thumbnailUrl = cover, playlistId = source.playlistId)
        )
    }

    private fun publish(code: String, cards: List<YoutubeMusicHomeItem>) {
        if (cards.isEmpty()) return
        _state.update { if (it.code == code) it.copy(cards = cards) else it }
    }

    private companion object {
        const val REFRESH_MS = 12L * 60L * 60L * 1000L
    }
}
