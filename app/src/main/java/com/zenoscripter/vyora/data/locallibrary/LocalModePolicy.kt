package com.zenoscripter.vyora.data.locallibrary

import android.content.Context
import com.zenoscripter.vyora.data.VyoraPreferences
import com.zenoscripter.vyora.data.collections.isPersonalCollectionTrack
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.Playlist
import com.zenoscripter.vyora.domain.PlaylistAlbumEntry
import com.zenoscripter.vyora.domain.PlaylistItem
import com.zenoscripter.vyora.domain.items
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object LocalModePolicy {
    private val initialized = AtomicBoolean(false)
    private val _enabled = MutableStateFlow(false)

    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun isEnabled(): Boolean = _enabled.value

    fun initialize(context: Context): Boolean {
        val current = VyoraPreferences(context.applicationContext).localModeEnabled()
        if (initialized.compareAndSet(false, true)) {
            _enabled.value = current
        }
        return _enabled.value
    }

    fun syncFromPreferences(context: Context): Boolean {
        val current = VyoraPreferences(context.applicationContext).localModeEnabled()
        initialized.set(true)
        _enabled.value = current
        return current
    }

    fun setEnabled(context: Context, value: Boolean) {
        initialized.set(true)
        _enabled.value = value
        VyoraPreferences(context.applicationContext).setLocalModeEnabled(value)
    }

    internal fun publish(value: Boolean) {
        initialized.set(true)
        _enabled.value = value
    }

    internal fun resetForTest(value: Boolean = false) {
        initialized.set(true)
        _enabled.value = value
    }
}

private val LocalModeAllowedTabs = listOf(VyoraTab.Home, VyoraTab.Search, VyoraTab.Library)

private val LocalModeHiddenSettingsCategories = setOf(
    "home",
    "content",
    "downloads",
    "youtube_music",
    "integrations",
    "network"
)

internal fun isLocalModePlayableTrack(
    track: Track,
    downloadedTrackIds: Set<String> = emptySet(),
    localTrackIds: Set<String> = emptySet()
): Boolean {
    if (track.isLiveRadio()) return false
    if (track.isPersonalCollectionTrack()) return track.id.isNotBlank() && track.id in downloadedTrackIds
    val rawStream = track.withoutPreferredLocalStream().streamUrl.trim()
    if (isLocalPlaybackUri(rawStream)) return true
    if (track.source.equals(LOCAL_MEDIA_SOURCE, ignoreCase = true)) return true
    if (localMediaIdentityKey(track) != null) return true
    if (track.id.isNotBlank() && (track.id in downloadedTrackIds || track.id in localTrackIds)) return true
    return false
}

internal fun filterLocalModeTracks(
    tracks: List<Track>,
    downloadedTrackIds: Set<String> = emptySet(),
    localTrackIds: Set<String> = emptySet()
): List<Track> = tracks.filter { isLocalModePlayableTrack(it, downloadedTrackIds, localTrackIds) }

internal fun filterLocalModePlaylist(
    playlist: Playlist,
    downloadedTrackIds: Set<String> = emptySet(),
    localTrackIds: Set<String> = emptySet()
): Playlist? {
    val isPureEmpty = playlist.tracks.isEmpty() && playlist.albums.isEmpty()
    if (isPureEmpty) return playlist
    val items = localModePlaylistItems(playlist.items()) { isLocalModePlayableTrack(it, downloadedTrackIds, localTrackIds) }
    if (items.isEmpty()) return null
    val tracks = ArrayList<Track>()
    val albums = ArrayList<PlaylistAlbumEntry>()
    items.forEach { item ->
        when (item) {
            is PlaylistItem.Song -> tracks += item.track
            is PlaylistItem.Album -> albums += item.entry.copy(trackOffset = tracks.size)
        }
    }
    return playlist.copy(tracks = tracks, albums = albums)
}

internal fun localModePlaylistItems(items: List<PlaylistItem>, allowed: (Track) -> Boolean): List<PlaylistItem> =
    items.mapNotNull { item ->
        when (item) {
            is PlaylistItem.Song -> item.takeIf { allowed(it.track) }
            is PlaylistItem.Album -> item.entry.tracks.filter(allowed)
                .takeIf { it.isNotEmpty() }
                ?.let { PlaylistItem.Album(item.entry.copy(tracks = it)) }
        }
    }

internal fun filterLocalModePlaylists(
    playlists: List<Playlist>,
    downloadedTrackIds: Set<String> = emptySet(),
    localTrackIds: Set<String> = emptySet()
): List<Playlist> = playlists.mapNotNull { filterLocalModePlaylist(it, downloadedTrackIds, localTrackIds) }

internal fun localModeBarTabs(order: List<VyoraTab>): List<VyoraTab> {
    val preferred = order.filter { it in LocalModeAllowedTabs }.distinct()
    val missing = LocalModeAllowedTabs.filterNot { it in preferred }
    return preferred + missing
}

internal fun coerceTabForLocalMode(tab: VyoraTab, localMode: Boolean): VyoraTab =
    if (localMode && (tab == VyoraTab.Explore || tab == VyoraTab.Radio)) VyoraTab.Home else tab

internal fun isLocalModeSettingsCategoryAllowed(categoryId: String): Boolean =
    categoryId !in LocalModeHiddenSettingsCategories
