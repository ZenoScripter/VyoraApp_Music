package com.zenoscripter.vyora.ui.library

import com.zenoscripter.vyora.ui.theme.*
import androidx.compose.material3.HorizontalDivider
import com.zenoscripter.vyora.ui.theme.Nocturne78Icons

import androidx.compose.foundation.shape.RoundedCornerShape
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.Nocturne78Design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.graphics.shapes.RoundedPolygon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.domain.Playlist
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.components.VyoraGroupedInnerCorner
import com.zenoscripter.vyora.ui.components.VyoraGroupedOuterCorner
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.vyoraGroupedGridShape
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraType

@Immutable
internal data class LibrarySectionEntry(val category: LibraryCategory, val summary: String)

@Immutable
private data class LibrarySectionTone(val container: Color, val content: Color)

private val LibrarySectionGap = 3.dp
private val LibrarySectionBadge = 44.dp
private val LibraryFanCoverSize = 66.dp
private val LibraryFanStep = 16.dp
private val LibraryIvoryTileHeight = 132.dp

@Composable
internal fun LibrarySectionGrid(
    entries: List<LibrarySectionEntry>,
    onOpen: (LibraryCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    if (VyoraIsSpotify) {
        Column(modifier) {
            entries.forEach { entry -> SpotifyLibraryRow(entry, onOpen) }
        }
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic) {
        val strings = LocalVyoraStrings.current
        Column(modifier) {
            entries.forEach { entry ->
                val label = entry.category.libraryLabel(strings)
                Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).then(Modifier.vyoraPressable(onClick = { onOpen(entry.category) }, onClickLabel = label, role = Role.Button, pressedScale = VyoraPressScale.Control))) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            label, color = com.zenoscripter.vyora.ui.theme.AppleMusicDesign.accent, style = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Normal),
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                        )
                        Icon(
                            androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowForwardIos, null,
                            tint = com.zenoscripter.vyora.ui.theme.AppleMusicDesign.tertiaryLabel, modifier = Modifier.padding(start = 4.dp).size(16.dp)
                        )
                    }
                    HorizontalDivider(
                        Modifier.align(Alignment.BottomEnd),
                        thickness = 0.5.dp, color = com.zenoscripter.vyora.ui.theme.AppleMusicDesign.separator
                    )
                }
            }
        }
        return
    }
    if (VyoraIsIvory) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            entries.chunked(2).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEachIndexed { columnIndex, entry ->
                        IvoryLibraryTile(entry, rowIndex == 0 && columnIndex == 0, onOpen, Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }
    if (VyoraIsPrism) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(if (VyoraIsTorque) 2.dp else 8.dp)) {
            entries.forEach { entry ->
                LibrarySectionTile(entry, LibrarySectionTone(colors.surfaceContainer, colors.primary), RoundedCornerShape(PrismDesign.controlCorner), onOpen, Modifier.fillMaxWidth())
            }
        }
        return
    }
    if (VyoraIsNocturne) {
        Column(modifier) {
            entries.forEach { entry ->
                LibrarySectionTile(entry, LibrarySectionTone(colors.surfaceContainerHigh, colors.onSurfaceVariant), RoundedCornerShape(0.dp), onOpen)
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            }
        }
        return
    }
    val rows = entries.chunked(2)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LibrarySectionGap)) {
        rows.forEachIndexed { rowIndex, row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LibrarySectionGap)) {
                row.forEachIndexed { columnIndex, entry ->
                    LibrarySectionTile(
                        entry = entry,
                        tone = librarySectionTone(colors, rowIndex, columnIndex),
                        shape = vyoraGroupedGridShape(rowIndex, columnIndex, rows.size, row.size),
                        onOpen = onOpen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun IvoryLibraryTile(entry: LibrarySectionEntry, featured: Boolean, onOpen: (LibraryCategory) -> Unit, modifier: Modifier) {
    val strings = LocalVyoraStrings.current
    val label = entry.category.libraryLabel(strings)
    val surface = if (featured) IvoryDesign.ink else VyoraActivePalette.panel
    val content = if (featured) IvoryDesign.onInk else VyoraText
    val button = if (featured) IvoryDesign.onInk else IvoryDesign.ink
    val glyph = if (featured) IvoryDesign.ink else IvoryDesign.onInk
    val inset = LibraryIvoryTileHeight * IvoryPocketInset
    val badge = LibraryIvoryTileHeight * 0.21f
    Box(modifier.height(LibraryIvoryTileHeight)) {
        Column(
            Modifier.fillMaxSize().clip(IvoryPocketShape).background(surface)
                .vyoraPressable(onClick = { onOpen(entry.category) }, onClickLabel = label, role = Role.Button, pressedScale = VyoraPressScale.Tile)
                .padding(start = 18.dp, end = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(label, color = content, style = MaterialTheme.typography.titleMedium, fontSize = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (entry.summary.isNotBlank()) Text(entry.summary, color = content.copy(alpha = 0.62f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = inset - badge, end = inset - badge).size(badge * 2).clip(CircleShape).background(button),
            contentAlignment = Alignment.Center
        ) {
            Icon(entry.category.sectionIcon(), null, tint = glyph, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun SpotifyLibraryRow(entry: LibrarySectionEntry, onOpen: (LibraryCategory) -> Unit) {
    val strings = LocalVyoraStrings.current
    val label = entry.category.libraryLabel(strings)
    val round = entry.category == LibraryCategory.Artists
    val shape = if (round) CircleShape else RoundedCornerShape(SpotifyDesign.cornerSmall)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp)
            .vyoraPressable(onClick = { onOpen(entry.category) }, onClickLabel = label, role = Role.Button, pressedScale = VyoraPressScale.Row)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(SpotifyDesign.libraryCover).clip(shape).background(entry.category.spotifyTileBrush()), contentAlignment = Alignment.Center) {
            Icon(
                if (entry.category == LibraryCategory.Songs) Icons.Rounded.Favorite else entry.category.sectionIcon(), null,
                tint = if (entry.category.spotifyTileBrush() == SpotifyNeutralTile) SpotifyDesign.subdued else Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = SpotifyDesign.text, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (entry.summary.isNotBlank()) Text(entry.summary, color = SpotifyDesign.subdued, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private val SpotifyNeutralTile = SolidColor(SpotifyDesign.highlight)
private val SpotifyLikedTile = Brush.linearGradient(listOf(Color(0xFF450AF5), Color(0xFF5B4FC8), Color(0xFF3E7F6E)))
private val SpotifyOfflineTile = SolidColor(Color(0xFF006450))
private val SpotifyCollectionsTile = Brush.linearGradient(listOf(Color(0xFF5038A0), Color(0xFF1E3264)))

private fun LibraryCategory.spotifyTileBrush(): Brush = when (this) {
    LibraryCategory.Songs -> SpotifyLikedTile
    LibraryCategory.Offline -> SpotifyOfflineTile
    LibraryCategory.Collections -> SpotifyCollectionsTile
    else -> SpotifyNeutralTile
}

private fun librarySectionTone(colors: ColorScheme, row: Int, column: Int): LibrarySectionTone =
    if ((row + column) % 2 == 0) {
        LibrarySectionTone(colors.primaryContainer, colors.onPrimaryContainer)
    } else {
        LibrarySectionTone(colors.secondaryContainer, colors.onSecondaryContainer)
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun LibraryCategory.sectionBadgePolygon(): RoundedPolygon = when (this) {
    LibraryCategory.Playlists -> MaterialShapes.Circle
    LibraryCategory.Songs -> MaterialShapes.Circle
    LibraryCategory.Albums -> MaterialShapes.Circle
    LibraryCategory.Artists -> MaterialShapes.Square
    LibraryCategory.Offline -> MaterialShapes.Square
    LibraryCategory.Device -> MaterialShapes.Square
    LibraryCategory.Collections, LibraryCategory.Overview -> MaterialShapes.Circle
}

internal fun LibraryCategory.sectionIcon(): ImageVector = when (this) {
    LibraryCategory.Playlists -> Icons.AutoMirrored.Rounded.QueueMusic
    LibraryCategory.Songs -> Icons.Rounded.MusicNote
    LibraryCategory.Albums -> Icons.Rounded.Album
    LibraryCategory.Artists -> Icons.Rounded.Mic
    LibraryCategory.Offline -> Icons.Rounded.DownloadDone
    LibraryCategory.Device -> Icons.Rounded.PhoneAndroid
    LibraryCategory.Collections, LibraryCategory.Overview -> Icons.Rounded.CollectionsBookmark
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LibrarySectionTile(
    entry: LibrarySectionEntry,
    tone: LibrarySectionTone,
    shape: Shape,
    onOpen: (LibraryCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalVyoraStrings.current
    val label = entry.category.libraryLabel(strings)
    val appearance = librarySectionAppearance(entry, tone, shape)
    if (VyoraIsPrism) {
        Row(
            modifier.heightIn(min = PrismDesign.rowHeight + 8.dp).clip(shape).background(VyoraPanel)
                .vyoraPressable(onClick = { onOpen(entry.category) }, onClickLabel = label, role = Role.Button)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(Modifier.size(PrismDesign.iconTile).clip(PrismDesign.cut(PrismDesign.controlCorner)).background(if (VyoraIsTorque) Color.Transparent else PrismAccent.Tint), contentAlignment = Alignment.Center) {
                Icon(appearance.icon, null, tint = if (VyoraIsTorque) VyoraText else VyoraCyan, modifier = Modifier.size(if (VyoraIsTorque) 26.dp else 22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, color = VyoraText, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (entry.summary.isNotBlank()) Text(entry.summary, color = VyoraMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        return
    }
    Row(
        modifier = modifier
            .heightIn(min = appearance.height)
            .clip(appearance.shape)
            .background(appearance.background)
            .semantics(mergeDescendants = true) {}
            .vyoraPressable(
                onClick = { onOpen(entry.category) },
                role = Role.Button,
                onClickLabel = label,
                pressedScale = VyoraPressScale.Tile
            )
            .padding(horizontal = 12.dp, vertical = appearance.padding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(LibrarySectionBadge).clip(appearance.badgeShape).background(appearance.badgeBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(appearance.icon, contentDescription = null, tint = appearance.content, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                color = colors.onSurface,
                style = VyoraType.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (entry.summary.isNotBlank()) {
                Text(
                    text = entry.summary,
                    color = colors.onSurfaceVariant,
                    style = VyoraType.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun LibraryFavoritesSpotlight(
    tracks: List<Track>,
    shape: Shape,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalVyoraStrings.current
    val covers = remember(tracks) {
        tracks.asSequence()
            .map { track -> track.largeThumbnailUrl.ifBlank { track.thumbnailUrl } }
            .filter(String::isNotBlank)
            .distinct()
            .take(3)
            .toList()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(colors.primary.copy(alpha = 0.16f), colors.surfaceContainerHigh.copy(alpha = 0.62f))
                )
            )
            .semantics(mergeDescendants = true) {}
            .vyoraPressable(
                onClick = onOpen,
                role = Role.Button,
                onClickLabel = strings.favoritesPlain,
                pressedScale = VyoraPressScale.Surface
            )
            .padding(start = 18.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = strings.favoritesPlain,
                color = colors.onSurface,
                style = VyoraType.sectionTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = strings.formatTrackCount(tracks.size),
                color = colors.onSurfaceVariant,
                style = VyoraType.caption,
                maxLines = 1
            )
        }
        LibraryCoverFan(covers = covers)
        Spacer(Modifier.width(10.dp))
        FilledIconButton(
            onClick = onPlay,
            enabled = tracks.isNotEmpty(),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ),
            modifier = Modifier.size(52.dp)
        ) {
            Icon(
                Icons.Rounded.PlayArrow,
                contentDescription = "${strings.play}, ${strings.favoritesPlain}",
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LibraryCoverFan(
    covers: List<String>,
    accent: Color = MaterialTheme.colorScheme.primaryContainer,
    onAccent: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.width(LibraryFanCoverSize + LibraryFanStep * 2).height(96.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (covers.isEmpty()) {
            val heartShape = MaterialShapes.Circle.toShape()
            Box(
                modifier = Modifier
                    .offset(x = LibraryFanStep)
                    .size(LibraryFanCoverSize)
                    .clip(heartShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = onAccent, modifier = Modifier.size(30.dp))
            }
        } else {
            val shape = VyoraCardDesign.ArtworkShape
            covers.forEachIndexed { index, url ->
                val tilt = (index - (covers.size - 1) / 2f) * 9f
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(x = LibraryFanStep * (index + (3 - covers.size) / 2f))
                        .graphicsLayer { rotationZ = tilt }
                        .size(LibraryFanCoverSize)
                        .clip(shape)
                        .background(colors.surfaceContainerHighest)
                        .border(2.dp, colors.surface, shape)
                )
            }
        }
    }
}

internal val LibrarySpotlightShape: Shape = RoundedCornerShape(
    topStart = VyoraGroupedOuterCorner,
    topEnd = VyoraGroupedOuterCorner,
    bottomStart = VyoraGroupedInnerCorner,
    bottomEnd = VyoraGroupedInnerCorner
)

internal fun libraryShortcutShape(column: Int): Shape = vyoraGroupedGridShape(1, column, 2, 2)

internal class LibraryOverviewSearchActions(
    val onShowAll: (LibraryCategory) -> Unit,
    val onOpenPlaylist: (Playlist) -> Unit,
    val onPlayPlaylist: (Playlist) -> Unit,
    val onOpenAlbum: (LibraryAlbum) -> Unit,
    val onPlayAlbum: (LibraryAlbum) -> Unit,
    val onOpenArtist: (LibraryArtist) -> Unit,
    val onPlayArtist: (LibraryArtist) -> Unit,
    val trackRow: @Composable (Track, Modifier) -> Unit
)

private const val OverviewSearchTrackLimit = 5
private const val OverviewSearchCollectionLimit = 3

internal class LibrarySavedPlaylistActions(
    val section: String,
    val remove: String,
    val onOpen: (com.zenoscripter.vyora.domain.SavedPlaylist) -> Unit,
    val onRemove: (com.zenoscripter.vyora.domain.SavedPlaylist) -> Unit
)

internal fun LazyListScope.libraryOverviewSearch(
    tracks: List<Track>,
    playlists: List<Playlist>,
    albums: List<LibraryAlbum>,
    artists: List<LibraryArtist>,
    strings: VyoraStrings,
    actions: LibraryOverviewSearchActions,
    savedPlaylists: List<com.zenoscripter.vyora.domain.SavedPlaylist> = emptyList(),
    saved: LibrarySavedPlaylistActions = LibrarySavedPlaylistActions("", "", {}, {})
) {
    if (tracks.isEmpty() && playlists.isEmpty() && savedPlaylists.isEmpty() && albums.isEmpty() && artists.isEmpty()) {
        item(key = "overview-search-empty") { LibraryEmpty(Icons.Rounded.Search, strings.emptySearchPrompt) }
        return
    }
    if (tracks.isNotEmpty()) {
        item(key = "overview-search-songs-title") {
            LibrarySearchSectionTitle(strings.songsPlain, tracks.size, LibraryCategory.Songs, OverviewSearchTrackLimit, actions)
        }
        items(tracks.take(OverviewSearchTrackLimit), key = { "overview-search-song-${libraryTrackKey(it)}" }, contentType = { "LibraryBrowse-take" }) { track ->
            actions.trackRow(track, Modifier.animateItem())
        }
    }
    if (playlists.isNotEmpty()) {
        item(key = "overview-search-playlists-title") {
            LibrarySearchSectionTitle(strings.playlists, playlists.size, LibraryCategory.Playlists, OverviewSearchCollectionLimit, actions)
        }
        items(playlists.take(OverviewSearchCollectionLimit), key = { "overview-search-playlist-${it.id}" }, contentType = { "LibraryBrowse-take" }) { playlist ->
            LibraryPlaylistRow(
                playlist = playlist,
                selected = false,
                selectionActive = false,
                onClick = { actions.onOpenPlaylist(playlist) },
                onLongClick = { actions.onOpenPlaylist(playlist) },
                onPlay = { actions.onPlayPlaylist(playlist) }
            )
        }
    }
    if (savedPlaylists.isNotEmpty()) {
        item(key = "overview-search-saved-playlists-title") {
            LibrarySearchSectionTitle(saved.section, savedPlaylists.size, LibraryCategory.Playlists, OverviewSearchCollectionLimit, actions)
        }
        items(savedPlaylists.take(OverviewSearchCollectionLimit), key = { "overview-search-saved-${it.key}" }, contentType = { "LibraryBrowse-take" }) { playlist ->
            LibrarySavedPlaylistRow(playlist, saved.remove, onOpen = { saved.onOpen(playlist) }, onRemove = { saved.onRemove(playlist) })
        }
    }
    if (albums.isNotEmpty()) {
        item(key = "overview-search-albums-title") {
            LibrarySearchSectionTitle(strings.albumsPlain, albums.size, LibraryCategory.Albums, OverviewSearchCollectionLimit, actions)
        }
        items(albums.take(OverviewSearchCollectionLimit), key = { "overview-search-album-${it.key}" }, contentType = { "LibraryBrowse-take" }) { album ->
            LibraryAlbumRow(
                album = album,
                selected = false,
                selectionActive = false,
                onClick = { actions.onOpenAlbum(album) },
                onLongClick = { actions.onOpenAlbum(album) },
                onPlay = { actions.onPlayAlbum(album) }
            )
        }
    }
    if (artists.isNotEmpty()) {
        item(key = "overview-search-artists-title") {
            LibrarySearchSectionTitle(strings.artists, artists.size, LibraryCategory.Artists, OverviewSearchCollectionLimit, actions)
        }
        items(artists.take(OverviewSearchCollectionLimit), key = { "overview-search-artist-${it.key}" }, contentType = { "LibraryBrowse-take" }) { artist ->
            LibraryArtistRow(
                artist = artist,
                selected = false,
                selectionActive = false,
                onClick = { actions.onOpenArtist(artist) },
                onLongClick = { actions.onOpenArtist(artist) },
                onPlay = { actions.onPlayArtist(artist) }
            )
        }
    }
}

@Composable
private fun LibrarySearchSectionTitle(
    title: String,
    count: Int,
    category: LibraryCategory,
    limit: Int,
    actions: LibraryOverviewSearchActions
) {
    val strings = LocalVyoraStrings.current
    val canExpand = count > limit
    LibrarySectionTitle(
        title = title,
        detail = count.toString(),
        action = if (canExpand) strings.showAll else null,
        onAction = { actions.onShowAll(category) }.takeIf { canExpand }
    )
}

private data class LibrarySectionAppearance(
    val height: androidx.compose.ui.unit.Dp,
    val padding: androidx.compose.ui.unit.Dp,
    val shape: Shape,
    val badgeShape: Shape,
    val background: Color,
    val badgeBackground: Color,
    val content: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun librarySectionAppearance(entry: LibrarySectionEntry, tone: LibrarySectionTone, shape: Shape): LibrarySectionAppearance {
    val colors = MaterialTheme.colorScheme
    val icon = entry.category.sectionIcon()
    return if (VyoraIsPrism) LibrarySectionAppearance(
        104.dp, 14.dp, shape, RoundedCornerShape(14.dp),
        colors.surfaceContainer, colors.primaryContainer, colors.onPrimaryContainer, icon
    ) else if (VyoraIsNocturne) LibrarySectionAppearance(
        64.dp, 10.dp, RoundedCornerShape(0.dp), RoundedCornerShape(Nocturne78Design.artworkCorner),
        Color.Transparent, colors.surfaceContainerHigh, colors.onSurfaceVariant, Nocturne78Icons.resolve(icon)
    ) else LibrarySectionAppearance(
        72.dp, 14.dp, shape, entry.category.sectionBadgePolygon().toShape(),
        colors.surfaceContainerHigh.copy(alpha = 0.62f), tone.container, tone.content, icon
    )
}
