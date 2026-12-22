package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.VyoraMediaTitle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.material3.toShape
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.zenoscripter.vyora.domain.ExploreCatalog
import com.zenoscripter.vyora.domain.ExploreCategory
import com.zenoscripter.vyora.domain.ExploreZone
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.SearchBrowseCopy
import com.zenoscripter.vyora.ui.i18n.searchBrowseCopy
import com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.SearchViewModel
import java.util.Locale

private val SearchBrowseTileHeight = 100.dp
private val SearchBrowseDefaultTileHeight = 76.dp
private val SearchBrowseGap = 10.dp
private val SearchBrowseDefaultGap = 12.dp
private const val SearchBrowseMaxFontGrowth = 1.6f
private val SearchRecentPreferredWidth = 132.dp
private val SearchRecentCarouselHeight = 140.dp
private val SearchSampleWidth = 128.dp
private val SearchSampleHeight = 196.dp
private val SearchRecentGap = 12.dp
private const val SearchRecentTextFadeStart = 0.85f

internal sealed interface VyoraSearchBrowseTile {
    val key: String

    class Zone(val zone: ExploreZone) : VyoraSearchBrowseTile {
        override val key: String = "zone-${zone.id}"
    }

    data object Podcasts : VyoraSearchBrowseTile {
        override val key: String = "podcasts"
    }

    class Category(val category: ExploreCategory) : VyoraSearchBrowseTile {
        override val key: String = "category-${category.params}"
    }
}

internal enum class VyoraSearchBrowseSectionKind {
    Moods,
    Genres,
    Mixed,
    Picks
}

internal class VyoraSearchBrowseSection(
    val key: String,
    val kind: VyoraSearchBrowseSectionKind,
    val providerTitle: String,
    val tiles: List<VyoraSearchBrowseTile>
)

internal fun vyoraSearchBrowseSections(
    zones: List<ExploreZone>,
    categories: List<ExploreCategory>
): List<VyoraSearchBrowseSection> {
    val featuredIds = listOf(ExploreCatalog.NEW_RELEASES_ZONE_ID, ExploreCatalog.LOCAL_WAVE_ZONE_ID)
    val featured = featuredIds.mapNotNull { id -> zones.firstOrNull { zone -> zone.id == id } }
    val providerSections = buildExploreCategorySections(categories)
    val providerTitles = providerSections.asSequence()
        .flatMap { section -> section.categories.asSequence() }
        .mapTo(HashSet()) { category -> category.title.lowercase(Locale.ROOT) }
    val picks = zones.asSequence()
        .filter { zone -> zone.id !in featuredIds && zone.label.trim().lowercase(Locale.ROOT) !in providerTitles }
        .distinctBy { zone -> zone.id }
        .toList()
    val sections = buildList {
        providerSections.forEach { section ->
            val kind = when (section.presentation) {
                ExploreCategoryPresentation.Atmospheric -> VyoraSearchBrowseSectionKind.Moods
                ExploreCategoryPresentation.Structured -> VyoraSearchBrowseSectionKind.Genres
                ExploreCategoryPresentation.Mixed -> VyoraSearchBrowseSectionKind.Mixed
            }
            add(VyoraSearchBrowseSection(section.key, kind, section.providerTitle, section.categories.map(VyoraSearchBrowseTile::Category)))
        }
        if (picks.isNotEmpty()) {
            add(VyoraSearchBrowseSection("picks", VyoraSearchBrowseSectionKind.Picks, "", picks.map(VyoraSearchBrowseTile::Zone)))
        }
    }
    val leading = featured.map(VyoraSearchBrowseTile::Zone)
    val first = sections.firstOrNull()
        ?: return if (leading.isEmpty()) emptyList() else listOf(VyoraSearchBrowseSection("picks", VyoraSearchBrowseSectionKind.Picks, "", leading))
    return listOf(VyoraSearchBrowseSection(first.key, first.kind, first.providerTitle, leading + first.tiles)) + sections.drop(1)
}

internal fun searchBrowseZoneCovers(localFresh: List<Track>, worldFresh: List<Track>): Map<String, String> {
    fun covers(scope: ExploreFreshScope): List<String> = exploreFreshFeed(scope, localFresh, worldFresh).spotlight
        .map { track -> exploreCoverArtworkTrack(track).let { cover -> cover.largeThumbnailUrl.ifBlank { cover.thumbnailUrl }.trim() } }
        .filter(String::isNotBlank)
    val local = covers(ExploreFreshScope.Local)
    val world = if (worldFresh.isEmpty()) emptyList() else covers(ExploreFreshScope.World)
    val newReleases = world.firstOrNull() ?: local.firstOrNull().orEmpty()
    val localWave = local.firstOrNull { cover -> cover != newReleases }.orEmpty()
    return buildMap {
        if (newReleases.isNotBlank()) put(ExploreCatalog.NEW_RELEASES_ZONE_ID, newReleases)
        if (localWave.isNotBlank()) put(ExploreCatalog.LOCAL_WAVE_ZONE_ID, localWave)
    }
}

@Immutable
internal class VyoraSearchBrowse(
    val strings: VyoraStrings,
    val copy: SearchBrowseCopy,
    val sections: List<VyoraSearchBrowseSection>,
    val categoryArtwork: Map<String, String>,
    val zoneCovers: Map<String, String>,
    val requestCategoryArtwork: (String) -> Unit
)

@Composable
internal fun rememberVyoraSearchBrowse(state: VyoraUiState, viewModel: SearchViewModel): VyoraSearchBrowse {
    val strings = LocalVyoraStrings.current
    LaunchedEffect(strings) {
        viewModel.ensureExplore(strings)
        viewModel.ensureExploreSamples()
    }
    return rememberVyoraBrowse(state, viewModel::ensureExploreCategoryArtwork)
}

@Composable
internal fun rememberVyoraBrowse(state: VyoraUiState, requestCategoryArtwork: (String) -> Unit): VyoraSearchBrowse {
    val strings = LocalVyoraStrings.current
    val latestRequest by androidx.compose.runtime.rememberUpdatedState(requestCategoryArtwork)
    val zones = remember(strings) { ExploreCatalog.getZones(strings) }
    val categories = rememberCategoriesWithDecades(state.exploreCategories, strings.code)
    val sections = remember(zones, categories) { vyoraSearchBrowseSections(zones, categories) }
    val categoryArtwork = state.exploreCategoryArtwork
    val localFresh = state.exploreFreshTracks
    val worldFresh = state.exploreWorldFreshTracks
    val zoneCovers = remember(localFresh, worldFresh) { searchBrowseZoneCovers(localFresh, worldFresh) }
    return remember(strings, sections, categoryArtwork, zoneCovers) {
        VyoraSearchBrowse(
            strings = strings,
            copy = searchBrowseCopy(strings.code),
            sections = sections,
            categoryArtwork = categoryArtwork,
            zoneCovers = zoneCovers,
            requestCategoryArtwork = { params -> latestRequest(params) }
        )
    }
}

internal fun LazyListScope.vyoraSearchBrowseItems(
    browse: VyoraSearchBrowse,
    onOpenZone: (ExploreZone) -> Unit,
    onOpenCategory: (ExploreCategory) -> Unit,
    podcastsTitle: String,
    podcastsArtwork: String,
    onOpenPodcasts: () -> Unit
) {
    val tiles = vyoraSearchBrowseTiles(browse.sections).let { all ->
        val featured = all.takeWhile { it is VyoraSearchBrowseTile.Zone }
        featured + VyoraSearchBrowseTile.Podcasts + all.drop(featured.size)
    }
    if (tiles.isEmpty()) return
    item(key = "search-browse-header", contentType = "search-browse-header") {
        VyoraSectionHeader(
            title = browse.copy.browseTitle,
            modifier = Modifier.padding(top = 18.dp, bottom = 6.dp),
            leadingIcon = if (VyoraIsDefaultSkin) Icons.Rounded.GridView else null,
            leadingSeed = com.zenoscripter.vyora.ui.components.VyoraPastelAmber
        )
    }
    val palettes = searchBrowsePaletteIndices(tiles.map(::searchBrowseTileIdentity), ExploreCategoryPalettes.size)
        .let { indices -> tiles.indices.associate { tiles[it].key to ExploreCategoryPalettes[indices[it]] } }
    val rows = tiles.chunked(2)
    rows.forEach { row ->
        item(key = "search-browse-row-${row.first().key}", contentType = "search-browse-row") {
            val fontScale = LocalDensity.current.fontScale.coerceIn(1f, SearchBrowseMaxFontGrowth)
            val gap = if (VyoraIsDefaultSkin) SearchBrowseDefaultGap else SearchBrowseGap
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = gap - 3.dp),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                val tileHeight = if (VyoraIsDefaultSkin) SearchBrowseDefaultTileHeight else SearchBrowseTileHeight
                val tileModifier = Modifier.weight(1f).height(tileHeight * fontScale)
                row.forEach { tile ->
                    if (tile is VyoraSearchBrowseTile.Podcasts) {
                        SearchBrowseCard(title = podcastsTitle, identity = "podcasts", artworkUrl = podcastsArtwork, modifier = tileModifier, accent = palettes[tile.key], onClick = onOpenPodcasts)
                    } else {
                        SearchBrowseTileCard(tile, browse, tileModifier, palettes[tile.key], onOpenZone, onOpenCategory)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

internal fun vyoraSearchBrowseTiles(sections: List<VyoraSearchBrowseSection>): List<VyoraSearchBrowseTile> {
    val leading = sections.firstOrNull()?.tiles.orEmpty().takeWhile { it is VyoraSearchBrowseTile.Zone }
    val rest = sections.mapIndexed { index, section -> if (index == 0) section.copyTiles(section.tiles.drop(leading.size)) else section }
        .sortedBy { section -> searchBrowseKindOrder(section.kind) }
        .flatMap { section -> section.tiles }
    return (leading + rest).distinctBy { tile -> tile.key }
}

private fun VyoraSearchBrowseSection.copyTiles(tiles: List<VyoraSearchBrowseTile>): VyoraSearchBrowseSection =
    VyoraSearchBrowseSection(key, kind, providerTitle, tiles)

private fun searchBrowseKindOrder(kind: VyoraSearchBrowseSectionKind): Int = when (kind) {
    VyoraSearchBrowseSectionKind.Moods -> 0
    VyoraSearchBrowseSectionKind.Mixed -> 1
    VyoraSearchBrowseSectionKind.Genres -> 2
    VyoraSearchBrowseSectionKind.Picks -> 3
}

@Composable
private fun SearchBrowseTileCard(
    tile: VyoraSearchBrowseTile,
    browse: VyoraSearchBrowse,
    modifier: Modifier,
    accent: Pair<Color, Color>?,
    onOpenZone: (ExploreZone) -> Unit,
    onOpenCategory: (ExploreCategory) -> Unit
) {
    when (tile) {
        is VyoraSearchBrowseTile.Category -> {
            val category = tile.category
            LaunchedEffect(category.params) { browse.requestCategoryArtwork(category.params) }
            SearchBrowseCard(
                title = category.title,
                identity = category.params,
                artworkUrl = browse.categoryArtwork[category.params].orEmpty(),
                modifier = modifier,
                accent = accent,
                onClick = { onOpenCategory(category) }
            )
        }
        VyoraSearchBrowseTile.Podcasts -> Unit
        is VyoraSearchBrowseTile.Zone -> {
            val zone = tile.zone
            val cover = browse.zoneCovers[zone.id].orEmpty()
            SearchBrowseCard(
                title = zone.label,
                identity = if (zone.id == ExploreCatalog.NEW_RELEASES_ZONE_ID) "new-releases" else zone.id,
                artworkUrl = cover.ifBlank { rememberExploreMoodArtworkUrl(zone) },
                modifier = modifier,
                accent = accent,
                onClick = { onOpenZone(zone) }
            )
        }
    }
}

@Composable
private fun SearchBrowseCard(
    title: String,
    identity: String,
    artworkUrl: String,
    modifier: Modifier,
    accent: Pair<Color, Color>?,
    onClick: () -> Unit
) {
    if (com.zenoscripter.vyora.ui.theme.VyoraActivePalette.id == com.zenoscripter.vyora.ui.theme.PrismPaletteId) {
        PrismBrowseCard(title, artworkUrl, modifier, onClick)
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsTorque) {
        TorqueBrowseCard(title, artworkUrl, modifier, onClick)
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsIvory) {
        IvorySearchBrowseCard(title, artworkUrl, accent ?: exploreCategoryPalette(identity), modifier, onClick)
        return
    }
    if (!VyoraIsDefaultSkin) {
        ExploreDiscoveryCategoryCard(title = title, identity = identity, artworkUrl = artworkUrl, modifier = modifier, accentColors = accent, onClick = onClick)
        return
    }
    DefaultBrowseCard(title, artworkUrl, accent ?: exploreCategoryPalette(identity), modifier, onClick)
}

internal fun searchBrowseTileIdentity(tile: VyoraSearchBrowseTile): String = when (tile) {
    is VyoraSearchBrowseTile.Category -> tile.category.params
    VyoraSearchBrowseTile.Podcasts -> "podcasts"
    is VyoraSearchBrowseTile.Zone -> if (tile.zone.id == ExploreCatalog.NEW_RELEASES_ZONE_ID) "new-releases" else tile.zone.id
}

internal fun searchBrowsePaletteIndices(identities: List<String>, paletteSize: Int, columns: Int = 2): List<Int> {
    val chosen = ArrayList<Int>(identities.size)
    identities.forEachIndexed { index, identity ->
        val blocked = buildSet {
            if (index % columns != 0) add(chosen[index - 1])
            if (index >= columns) add(chosen[index - columns])
        }
        val preferred = (identity.hashCode() and Int.MAX_VALUE) % paletteSize
        chosen += (0 until paletteSize).map { (preferred + it) % paletteSize }.first { it !in blocked }
    }
    return chosen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VyoraRecentSearchesRail(
    title: String,
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    menu: @Composable (track: Track, expanded: Boolean, onDismiss: () -> Unit) -> Unit
) {
    if (com.zenoscripter.vyora.ui.theme.VyoraIsTorque) {
        TorqueRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsIvory) {
        IvoryRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    if (VyoraIsDefaultSkin) {
        DefaultRecentSearchesRail(title, tracks, onTrackClick, menu)
        return
    }
    val actionsLabel = LocalVyoraStrings.current.actions
    val carouselState = rememberCarouselState { tracks.size }
    Column {
        VyoraSectionHeader(title = title, modifier = Modifier.padding(bottom = 6.dp))
        HorizontalMultiBrowseCarousel(
            state = carouselState,
            preferredItemWidth = SearchRecentPreferredWidth,
            itemSpacing = SearchRecentGap,
            contentPadding = PaddingValues(horizontal = RecentSearchGutter),
            modifier = Modifier.recentSearchesBleed(RecentSearchGutter).fillMaxWidth().height(SearchRecentCarouselHeight)
        ) { index ->
            val track = tracks[index]
            var menuExpanded by remember(track.id) { mutableStateOf(false) }
            val reveal = carouselItemDrawInfo.let { info ->
                if (info.maxSize <= info.minSize) 1f else ((info.size - info.minSize) / (info.maxSize - info.minSize)).coerceIn(0f, 1f)
            }
            val textReveal = ((reveal - SearchRecentTextFadeStart) / (1f - SearchRecentTextFadeStart)).coerceIn(0f, 1f)
            Box(
                Modifier
                    .fillMaxSize()
                    .maskClip(MaterialTheme.shapes.extraLarge)
                    .vyoraPressable(
                        onClick = { onTrackClick(track) },
                        onLongClick = { menuExpanded = true },
                        onLongClickLabel = actionsLabel,
                        pressedScale = VyoraPressScale.Tile,
                        role = Role.Button
                    )
                    .semantics(mergeDescendants = true) { contentDescription = "${track.title}, ${track.artist}" }
            ) {
                CoverImage(
                    track = track,
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest)
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = reveal }
                        .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.72f)))
                )
                Column(
                    Modifier.align(Alignment.BottomStart).padding(10.dp).graphicsLayer { alpha = textReveal },
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    VyoraMediaTitle(track.title, explicit = track.explicit,  style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                menu(track, menuExpanded) { menuExpanded = false }
            }
        }
    }
}

@Composable
internal fun VyoraSearchSamplesRail(
    title: String,
    samples: List<Track>,
    previewEnabled: Boolean,
    onOpen: (Int) -> Unit
) {
    if (com.zenoscripter.vyora.ui.theme.VyoraIsTorque) {
        TorqueSearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsIvory) {
        IvorySearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    if (VyoraIsDefaultSkin) {
        DefaultSearchSamplesRail(title, samples, previewEnabled, onOpen)
        return
    }
    Column {
        VyoraSectionHeader(title = title, modifier = Modifier.padding(top = 18.dp, bottom = 6.dp))
        LazyRow(
            modifier = Modifier.recentSearchesBleed(RecentSearchGutter),
            horizontalArrangement = Arrangement.spacedBy(SearchRecentGap),
            contentPadding = PaddingValues(horizontal = RecentSearchGutter)
        ) {
            itemsIndexed(samples, key = { _, track -> "sample-${track.id}" }, contentType = { _, _ -> "search-sample" }) { index, track ->
                val shape = MaterialTheme.shapes.extraLarge
                Box(
                    Modifier
                        .size(width = SearchSampleWidth, height = SearchSampleHeight)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .vyoraPressable(onClick = { onOpen(index) }, pressedScale = VyoraPressScale.Tile, role = Role.Button)
                        .semantics(mergeDescendants = true) { contentDescription = "${track.title}, ${track.artist}" }
                ) {
                    CoverImage(track, Modifier.fillMaxSize(), highRes = true)
                    if (previewEnabled && index == 0) SpotifySamplePreview(track)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.62f))))
                    VyoraMediaTitle(
                        track.title, explicit = track.explicit,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun rememberSearchPodcastsArtwork(languageCode: String): String {
    val context = androidx.compose.ui.platform.LocalContext.current
    val factory = remember(context.applicationContext) { com.zenoscripter.vyora.feature.podcast.PodcastLibraryViewModel.factory(context.applicationContext) }
    val podcasts: com.zenoscripter.vyora.feature.podcast.PodcastLibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(key = "vyora-podcasts", factory = factory)
    LaunchedEffect(languageCode) { podcasts.activate(languageCode) }
    val state by podcasts.state.collectAsStateWithLifecycle()
    return remember(state.discover) {
        searchPodcastsArtwork(state.discover.flatMap { it.episodes })
    }
}

private val SearchPodcastMusicHints = listOf("music", "musica", "música", "musique", "musik", "музык", "song", "album", "hip hop", "rap", "jazz", "rock", "pop", "dj", "playlist")

internal fun searchPodcastsArtwork(episodes: List<Track>): String {
    fun art(track: Track) = track.largeThumbnailUrl.ifBlank { track.thumbnailUrl }.trim()
    val withArt = episodes.filter { art(it).isNotEmpty() }
    val music = withArt.firstOrNull { track ->
        val text = "${track.title} ${track.artist} ${track.album}".lowercase(Locale.ROOT)
        SearchPodcastMusicHints.any { hint -> text.contains(hint) }
    }
    return (music ?: withArt.firstOrNull())?.let(::art).orEmpty()
}

@Composable
private fun PrismBrowseCard(title: String, artworkUrl: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = com.zenoscripter.vyora.ui.theme.PrismDesign.cut(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF0E0C10))
            .vyoraPressable(onClick = onClick, pressedScale = VyoraPressScale.Tile, role = Role.Button)
            .semantics(mergeDescendants = true) { contentDescription = title }
    ) {
        if (artworkUrl.isNotBlank()) {
            coil3.compose.AsyncImage(
                artworkUrl, null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clearAndSetSemantics { }
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.86f), 0.55f to Color.Black.copy(alpha = 0.45f), 1f to Color.Transparent)
            )
        )
        Box(
            Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp).width(18.dp).height(3.dp)
                .clip(androidx.compose.foundation.shape.CircleShape).background(com.zenoscripter.vyora.ui.theme.PrismAccent.gradient(false))
        )
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp, end = 56.dp).clearAndSetSemantics { }
        )
    }
}
