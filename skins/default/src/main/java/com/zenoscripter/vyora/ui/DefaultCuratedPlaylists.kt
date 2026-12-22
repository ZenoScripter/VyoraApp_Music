package com.zenoscripter.vyora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItem
import com.zenoscripter.vyora.domain.YoutubeMusicHomeShelf
import com.zenoscripter.vyora.ui.components.VyoraCardCaption
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.VyoraSectionShowAll
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.VyoraMonoHomeStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_CURATED_PLAYLISTS
import com.zenoscripter.vyora.ui.i18n.defaultHomeSubtitle
import com.zenoscripter.vyora.ui.theme.VyoraHomeDesign

private val CuratedArtCorner = 20.dp
private val CuratedArtShape = RoundedCornerShape(CuratedArtCorner)
private val CuratedCardWidth = com.zenoscripter.vyora.ui.theme.VyoraHomeDesign.ArtworkCardWidth

internal fun defaultHomeOwnsCuratedPlaylists(): Boolean = defaultHomeUsesNewReleases(true)

@Composable
internal fun rememberDefaultCuratedShelves(chartId: String): List<YoutubeMusicHomeShelf> {
    if (!defaultHomeOwnsCuratedPlaylists()) return emptyList()
    val code = LocalVyoraStrings.current.code
    val shelves = rememberCuratedPlaylistShelves(code)
    val youtube = remember(shelves) { shelves.filter { shelf -> shelf.items.any { it.playlist != null } } }
    val storefront = remember(chartId) { com.zenoscripter.vyora.domain.ChartsCatalog.region(chartId).country }
    val editorialViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.zenoscripter.vyora.viewmodel.AppleMusicEditorialViewModel>()
    val editorial by editorialViewModel.state.collectAsStateWithLifecycle()
    val needsFallback = youtube.isEmpty()
    androidx.compose.runtime.LaunchedEffect(needsFallback, storefront, code) {
        if (needsFallback) {
            kotlinx.coroutines.delay(APPLE_CURATED_FALLBACK_DELAY_MS)
            editorialViewModel.load(storefront, code)
        }
    }
    val apple = remember(editorial.newMusic) { appleCuratedShelves(editorial.newMusic) }
    return if (needsFallback) apple else youtube
}

private const val APPLE_CURATED_FALLBACK_DELAY_MS = 4_000L

internal fun appleCuratedShelves(page: com.zenoscripter.vyora.data.apple.AppleCatalogPage?): List<YoutubeMusicHomeShelf> {
    val items = page?.shelves.orEmpty().asSequence()
        .filter { it.kind == com.zenoscripter.vyora.data.apple.AppleCatalogShelfKind.Grid }
        .flatMap { it.items.asSequence() }
        .filter { it.kind == com.zenoscripter.vyora.data.apple.AppleCatalogItemKind.Playlist }
        .filter { com.zenoscripter.vyora.data.apple.AppleMusicHomeShelves.chartParts(it.title) == null }
        .mapNotNull { item ->
            val id = com.zenoscripter.vyora.data.apple.AppleCatalogIds.playlist(item.id)
                ?: com.zenoscripter.vyora.data.apple.AppleCatalogIds.playlistIdFromUrl(item.url)
                ?: return@mapNotNull null
            val artwork = item.coverUrl(600)
            YoutubeMusicHomeItem(
                key = "apple-$id",
                kind = com.zenoscripter.vyora.domain.YoutubeMusicHomeItemKind.Playlist,
                title = item.title,
                subtitle = item.subtitle,
                thumbnailUrl = artwork,
                playlist = PlaylistHit(title = item.title, author = item.subtitle, thumbnailUrl = artwork, playlistId = id)
            )
        }
        .distinctBy { it.key }
        .take(APPLE_CURATED_LIMIT)
        .toList()
    if (items.isEmpty()) return emptyList()
    return listOf(
        YoutubeMusicHomeShelf(
            key = "apple-curated",
            title = "",
            strapline = "",
            thumbnailUrl = items.first().thumbnailUrl,
            style = com.zenoscripter.vyora.domain.YoutubeMusicHomeShelfStyle.Cards,
            items = items
        )
    )
}

private const val APPLE_CURATED_LIMIT = 40

@Composable
internal fun DefaultCuratedPlaylistShelf(index: Int, shelf: YoutubeMusicHomeShelf, onOpen: (PlaylistHit) -> Unit) {
    val code = LocalVyoraStrings.current.code
    val copy = remember(code) { VyoraMonoHomeStrings.forCode(code) }
    val railMotion = defaultRailMotionEnabled()
    val items = remember(shelf.items) { shelf.items.filter { it.playlist != null }.distinctBy { it.key } }
    Column {
        VyoraSectionHeader(
            title = if (index == 0) copy.mixedForYou else shelf.title,
            subtitle = if (index == 0) copy.rotationOverline else shelf.strapline.ifBlank { null } ?: defaultHomeSubtitle(HOME_SUBTITLE_CURATED_PLAYLISTS, ""),
            modifier = Modifier.padding(horizontal = VyoraHomeDesign.HorizontalInset).padding(bottom = 12.dp),
            leadingIcon = homeSectionMedallion(HOME_SUBTITLE_CURATED_PLAYLISTS)?.icon,
            leadingSeed = homeSectionMedallion(HOME_SUBTITLE_CURATED_PLAYLISTS)?.seed ?: com.zenoscripter.vyora.ui.components.VyoraUtilitySeed,
            actions = { if (index == 0) LocalCuratedPlaylistsOpener.current?.let { open -> VyoraSectionShowAll(onClick = open) } }
        )
        val rowState = rememberLazyListState()
        LazyRow(
            state = rowState,
            contentPadding = PaddingValues(horizontal = VyoraHomeDesign.HorizontalInset),
            horizontalArrangement = Arrangement.spacedBy(VyoraHomeDesign.ShelfItemGap)
        ) {
            items(items, key = { it.key }, contentType = { "default-curated-playlist" }) { item ->
                Box(Modifier.defaultRailItemMotion(railMotion, rowState, item.key)) {
                    DefaultCuratedPlaylistCard(item, Modifier.defaultRailParallax(railMotion, rowState, item.key), Modifier.width(CuratedCardWidth)) {
                        item.playlist?.let(onOpen)
                    }
                }
            }
        }
    }
}

@Composable
internal fun DefaultCuratedPlaylistCard(item: YoutubeMusicHomeItem, artworkMotion: Modifier, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val subtitle = remember(item.subtitle) { monoWithoutYoutube(item.subtitle) }
    var failed by remember(item.thumbnailUrl) { mutableStateOf(false) }
    val transformSource = rememberCardTransformSource(item.thumbnailUrl, CuratedArtCorner)
    val quickActions = LocalCollectionQuickActions.current
    Column(
        modifier
            .cardTransformTrigger(transformSource)
            .vyoraPressable(
                onClick = onClick,
                pressedScale = VyoraPressScale.Tile,
                role = Role.Button,
                onLongClick = item.playlist?.let { playlist -> quickActions?.playlist(playlist) }
            )
            .semantics(mergeDescendants = true) { contentDescription = listOf(item.title, subtitle).filter(String::isNotBlank).joinToString(", ") }
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).cardTransformArtwork(transformSource).clip(CuratedArtShape).background(scheme.surfaceContainerHighest)) {
            if (item.thumbnailUrl.isNotBlank() && !failed) {
                AsyncImage(item.thumbnailUrl, null, contentScale = ContentScale.Crop, onError = { failed = true }, modifier = Modifier.fillMaxSize().then(artworkMotion))
            }
        }
        VyoraCardCaption(
            title = item.title,
            subtitle = subtitle,
            marqueeTitle = false,
            titleLines = 1,
            modifier = Modifier.padding(top = com.zenoscripter.vyora.ui.theme.VyoraCardDesign.CaptionTopGap).clearAndSetSemantics { }
        )
    }
}
