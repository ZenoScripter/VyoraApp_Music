package com.zenoscripter.vyora.ui

import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.zenoscripter.vyora.domain.AlbumHit
import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.SpeedDial
import com.zenoscripter.vyora.domain.SpeedDialPin
import com.zenoscripter.vyora.ui.components.VyoraCollectionActionSheet
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings

internal sealed interface CollectionQuickTarget {
    data class Album(val album: AlbumHit) : CollectionQuickTarget
    data class Playlist(val playlist: PlaylistHit) : CollectionQuickTarget
}

internal class CollectionQuickActions(private val show: (CollectionQuickTarget) -> Unit) {
    fun album(album: AlbumHit): () -> Unit = { show(CollectionQuickTarget.Album(album)) }
    fun playlist(playlist: PlaylistHit): () -> Unit = { show(CollectionQuickTarget.Playlist(playlist)) }
}

internal val LocalCollectionQuickActions = staticCompositionLocalOf<CollectionQuickActions?> { null }

internal class CollectionQuickHandlers(
    val openAlbum: (AlbumHit) -> Unit,
    val downloadAlbum: (AlbumHit) -> Unit,
    val togglePinAlbum: (AlbumHit) -> Unit,
    val openPlaylist: (PlaylistHit) -> Unit,
    val playPlaylist: (PlaylistHit) -> Unit,
    val downloadPlaylist: (PlaylistHit) -> Unit
)

@Composable
internal fun CollectionQuickActionSheet(
    target: CollectionQuickTarget,
    handlers: CollectionQuickHandlers,
    speedDialPins: List<SpeedDialPin>,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalVyoraStrings.current
    when (target) {
        is CollectionQuickTarget.Album -> {
            val album = target.album
            val pinKey = SpeedDial.albumKey(album)
            VyoraCollectionActionSheet(
                title = album.title,
                subtitle = album.artist,
                artworkUrl = album.thumbnailUrl,
                explicit = album.explicit,
                animationsEnabled = animationsEnabled,
                onDismiss = onDismiss,
                onOpen = { handlers.openAlbum(album) },
                openLabel = strings.openAlbum,
                onShare = { shareAlbumHit(context, album, strings) },
                onDownload = { handlers.downloadAlbum(album) },
                isPinnedToHome = pinKey != null && speedDialPins.any { it.key == pinKey },
                onTogglePinToHome = pinKey?.let { { handlers.togglePinAlbum(album) } }
            )
        }
        is CollectionQuickTarget.Playlist -> {
            val playlist = target.playlist
            VyoraCollectionActionSheet(
                title = playlist.title,
                subtitle = playlist.author,
                artworkUrl = playlist.thumbnailUrl,
                explicit = false,
                animationsEnabled = animationsEnabled,
                onDismiss = onDismiss,
                onOpen = { handlers.openPlaylist(playlist) },
                openLabel = strings.open,
                openIcon = Icons.AutoMirrored.Rounded.QueueMusic,
                onPlay = { handlers.playPlaylist(playlist) },
                onShare = { sharePlaylistHit(context, playlist, strings) },
                onDownload = { handlers.downloadPlaylist(playlist) },
                downloadLabel = strings.downloadPlaylist
            )
        }
    }
}

internal fun shareAlbumHit(context: Context, album: AlbumHit, strings: VyoraStrings) {
    val text = buildString {
        append(album.title)
        if (album.artist.isNotBlank()) append(" - ").append(album.artist)
        if (album.browseId.isNotBlank()) append("\nhttps://music.youtube.com/browse/").append(album.browseId)
    }
    shareText(context, text, strings.share)
}

internal fun sharePlaylistHit(context: Context, playlist: PlaylistHit, strings: VyoraStrings) {
    val id = playlist.playlistId.ifBlank { playlist.browseId.removePrefix("VL") }
        .takeUnless {
            com.zenoscripter.vyora.data.apple.AppleCatalogIds.playlist(it) != null ||
                com.zenoscripter.vyora.data.editorial.EditorialPickSource.parse(it) != null
        }.orEmpty()
    val text = buildString {
        append(playlist.title)
        if (id.isNotBlank()) append("\nhttps://music.youtube.com/playlist?list=").append(id)
    }
    shareText(context, text, strings.share)
}

private fun shareText(context: Context, text: String, chooserTitle: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
