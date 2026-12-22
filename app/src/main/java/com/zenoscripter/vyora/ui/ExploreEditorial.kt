package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.vyoraMarquee
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.automirrored.rounded.Article
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.zenoscripter.vyora.data.news.MusicNewsStory
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.components.VyoraCardCaption
import com.zenoscripter.vyora.ui.components.VyoraFilterPill
import com.zenoscripter.vyora.ui.components.VyoraPlayingIndicator
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.VyoraSectionShowAll
import com.zenoscripter.vyora.ui.components.vyoraCalmHome
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.ExploreEditorialCopy
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.exploreEditorialCopy
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraHomeDesign
import com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
import com.zenoscripter.vyora.ui.theme.VyoraType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val ExploreCoverAspect = 3f / 2f
private const val ExploreSecondaryAspect = 4f / 3f
private const val ExploreReleaseGridMinimum = 6
private val ExploreEditorialMaxWidth = 680.dp
private val ExploreDeskThumb = 84.dp
private val ExploreReleaseColumnGap = 20.dp
private val ExploreReleaseRowGap = 18.dp
private val ExploreReleaseMenuInset = 12.dp

@Immutable
internal class ExploreEditorialContent(
    val storefront: String,
    val news: List<MusicNewsStory>,
    val onOpenNews: (MusicNewsStory) -> Unit,
    val onPlayChart: (List<Track>, Track) -> Unit,
    val onTrackMenu: (Track) -> Unit
)

@Composable
internal fun ExploreEditorialRow(row: ExploreRow, content: ExploreEditorialContent) {
    when (row) {
        ExploreRow.NewsHero -> when {
            com.zenoscripter.vyora.ui.theme.VyoraIsTorque -> TorqueNewsFront(content.news, content.onOpenNews)
            com.zenoscripter.vyora.ui.theme.VyoraIsIvory -> IvoryNewsFront(content.news, content.onOpenNews)
            VyoraIsPrismOnly -> PrismNewsFront(content.news, content.onOpenNews)
            vyoraCalmHome -> DefaultExploreNewsFront(content.news, content.onOpenNews)
            else -> ExploreNewsFrontPage(content.news, content.onOpenNews)
        }
        ExploreRow.NewsList -> when {
            com.zenoscripter.vyora.ui.theme.VyoraIsTorque -> TorqueNewsDesk(content.news, content.onOpenNews)
            VyoraIsPrismOnly -> PrismNewsDesk(content.news, content.onOpenNews)
            else -> ExploreNewsDesk(content.news, content.onOpenNews)
        }
        ExploreRow.DailyTop100 -> ExploreDailyTop100(
            storefront = content.storefront,
            onPlay = content.onPlayChart,
            onTrackActions = content.onTrackMenu,
            modifier = Modifier.padding(top = exploreSectionLead())
        )
        ExploreRow.CityCharts -> ExploreCityCharts(
            storefront = content.storefront,
            onPlay = content.onPlayChart,
            onTrackActions = content.onTrackMenu,
            modifier = Modifier.padding(top = exploreSectionLead())
        )
        else -> Unit
    }
}

@Composable
internal fun ExploreReleasesHeader(code: String, onSeeAll: () -> Unit) {
    ExploreEditorialHeader(
        title = exploreEditorialCopy(code).releasesTitle,
        overline = exploreOverline(com.zenoscripter.vyora.ui.i18n.HomeSubtitle.NewAlbums),
        onSeeAll = onSeeAll,
        leadingIcon = exploreHeaderIcon(androidx.compose.material.icons.Icons.Rounded.NewReleases),
        leadingSeed = com.zenoscripter.vyora.ui.components.VyoraPastelLavender
    )
}

internal fun exploreHeaderIcon(icon: androidx.compose.ui.graphics.vector.ImageVector): androidx.compose.ui.graphics.vector.ImageVector? =
    icon.takeIf { com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin }

@Composable
internal fun rememberExploreEditionDate(): String {
    val code = LocalVyoraStrings.current.code
    return remember(code) {
        val locale = Locale.forLanguageTag(code)
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale))
            .replaceFirstChar { char -> char.titlecase(locale) }
    }
}

@Composable
internal fun ExploreEditorialHeader(
    title: String,
    overline: String? = null,
    onSeeAll: (() -> Unit)? = null,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    leadingSeed: androidx.compose.ui.graphics.Color = com.zenoscripter.vyora.ui.components.VyoraUtilitySeed
) {
    VyoraSectionHeader(
        title = title,
        subtitle = overline,
        leadingIcon = leadingIcon,
        leadingSeed = leadingSeed,
        modifier = Modifier.padding(
            start = VyoraHomeDesign.HorizontalInset,
            end = VyoraHomeDesign.HorizontalInset,
            top = exploreSectionLead()
        ),
        actions = { onSeeAll?.let { action -> VyoraSectionShowAll(onClick = action) } }
    )
}

@Composable
internal fun ExploreEditorialScopeChips(
    scopes: List<ExploreFreshScope>,
    selected: ExploreFreshScope,
    localLabel: String,
    onSelect: (ExploreFreshScope) -> Unit
) {
    val strings = LocalVyoraStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = VyoraHomeDesign.HorizontalInset),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        scopes.forEach { scope ->
            VyoraFilterPill(
                label = if (scope == ExploreFreshScope.Local) localLabel else strings.freshScopeWorld,
                selected = scope == selected,
                onClick = { onSelect(scope) }
            )
        }
    }
}

@Composable
internal fun rememberEditorialCopy(): ExploreEditorialCopy {
    val code = LocalVyoraStrings.current.code
    return remember(code) { exploreEditorialCopy(code) }
}

@Composable
private fun rememberEditorialLocale(): Locale {
    val code = LocalVyoraStrings.current.code
    return remember(code) { Locale.forLanguageTag(code) }
}

internal fun exploreNewsAgeLabel(copy: ExploreEditorialCopy, nowMs: Long, publishedAtMs: Long): String? =
    exploreNewsAge(nowMs, publishedAtMs)?.let { (unit, value) ->
        when (unit) {
            ExploreNewsAgeUnit.Minutes -> if (value == 0) copy.justNow else copy.minutesAgo.replace("{count}", value.toString())
            ExploreNewsAgeUnit.Hours -> copy.hoursAgo.replace("{count}", value.toString())
            ExploreNewsAgeUnit.Days -> copy.daysAgo.replace("{count}", value.toString())
        }
    }

private fun exploreNewsGlyph(source: String): String =
    source.trim().firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "♪"

@Composable
private fun ExploreNewsFrontPage(stories: List<MusicNewsStory>, onOpen: (MusicNewsStory) -> Unit) {
    val front = remember(stories) { exploreNewsFront(stories) } ?: return
    val copy = rememberEditorialCopy()
    val nowMs = remember(stories) { System.currentTimeMillis() }
    Column(
        modifier = Modifier
            .widthIn(max = ExploreEditorialMaxWidth)
            .fillMaxWidth()
            .padding(horizontal = VyoraHomeDesign.HorizontalInset),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VyoraSectionHeader(title = copy.newsTitle, leadingIcon = exploreHeaderIcon(androidx.compose.material.icons.Icons.Rounded.Newspaper))
        ExploreCoverStory(
            story = front.lead,
            age = exploreNewsAgeLabel(copy, nowMs, front.lead.publishedAtMs),
            actionLabel = copy.readStory,
            onClick = { onOpen(front.lead) }
        )
        if (front.secondary.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                front.secondary.forEach { story ->
                    key(story.url) {
                        ExploreSecondaryStory(
                            story = story,
                            age = exploreNewsAgeLabel(copy, nowMs, story.publishedAtMs),
                            actionLabel = copy.readStory,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpen(story) }
                        )
                    }
                }
                if (front.secondary.size < ExploreNewsSecondaryCount) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ExploreCoverStory(story: MusicNewsStory, age: String?, actionLabel: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .vyoraPressable(onClick = onClick, onClickLabel = actionLabel, role = Role.Button, pressedScale = VyoraPressScale.Tile)
            .semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ExploreStoryArtwork(
            story = story,
            shape = VyoraCardDesign.EditorialShape,
            glyphStyle = MaterialTheme.typography.displayLarge,
            modifier = Modifier.fillMaxWidth().aspectRatio(ExploreCoverAspect)
        )
        Spacer(Modifier.height(6.dp))
        ExploreStoryKicker(story.source, age)
        Text(
            text = story.title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExploreSecondaryStory(
    story: MusicNewsStory,
    age: String?,
    actionLabel: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .vyoraPressable(onClick = onClick, onClickLabel = actionLabel, role = Role.Button, pressedScale = VyoraPressScale.Tile)
            .semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(VyoraCardDesign.CaptionLineGap)
    ) {
        ExploreStoryArtwork(
            story = story,
            shape = VyoraCardDesign.ArtworkShape,
            glyphStyle = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth().aspectRatio(ExploreSecondaryAspect)
        )
        Spacer(Modifier.height(VyoraCardDesign.CaptionTopGap - VyoraCardDesign.CaptionLineGap))
        ExploreStoryKicker(story.source, age = null)
        Text(
            text = story.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        age?.let { label ->
            Text(
                text = label,
                style = VyoraType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExploreStoryKicker(source: String, age: String?) {
    val colors = MaterialTheme.colorScheme
    val locale = rememberEditorialLocale()
    val rubric = source.trim().uppercase(locale)
    if (rubric.isEmpty() && age == null) return
    val text = remember(rubric, age, colors.primary, colors.onSurfaceVariant) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)) { append(rubric) }
            if (age != null) {
                withStyle(SpanStyle(color = colors.onSurfaceVariant)) {
                    if (rubric.isNotEmpty()) append("  ·  ")
                    append(age)
                }
            }
        }
    }
    Text(text = text, style = VyoraType.overline, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun ExploreStoryArtwork(story: MusicNewsStory, shape: Shape, glyphStyle: TextStyle, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = exploreNewsGlyph(story.source),
            style = glyphStyle.copy(fontWeight = FontWeight.Black),
            color = colors.primary.copy(alpha = 0.55f)
        )
        if (story.imageUrl.isNotBlank()) ExploreNewsImage(story.imageUrl, Modifier.fillMaxSize())
    }
}

@Composable
private fun ExploreNewsImage(url: String, modifier: Modifier) {
    val context = LocalContext.current
    val crossfadeMs = if (LocalAnimationsEnabled.current) 220 else 0
    val request = remember(context, url, crossfadeMs) {
        ImageRequest.Builder(context).data(url).crossfade(crossfadeMs).build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
private fun ExploreNewsDesk(stories: List<MusicNewsStory>, onOpen: (MusicNewsStory) -> Unit) {
    val copy = rememberEditorialCopy()
    val strings = LocalVyoraStrings.current
    val sources = remember(stories) { exploreNewsSources(stories) }
    var selectedSource by rememberSaveable { mutableStateOf("") }
    val source = selectedSource.takeIf { it in sources }
    val desk = remember(stories, source) { exploreNewsDesk(stories, source) }
    if (desk.isEmpty()) return
    val nowMs = remember(stories) { System.currentTimeMillis() }
    val divider = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    Column(modifier = Modifier.widthIn(max = ExploreEditorialMaxWidth).fillMaxWidth()) {
        ExploreEditorialHeader(title = copy.newsMore, leadingIcon = exploreHeaderIcon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Article))
        if (sources.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = VyoraHomeDesign.HorizontalInset),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "explore-news-source-all") {
                    VyoraFilterPill(label = strings.all, selected = source == null, onClick = { selectedSource = "" })
                }
                items(sources, key = { name -> "explore-news-source-$name" }, contentType = { "ExploreEditorial-sources" }) { name ->
                    VyoraFilterPill(label = name, selected = name == source, onClick = { selectedSource = name })
                }
            }
        }
        val segmented = com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
        Spacer(Modifier.height(if (segmented) 12.dp else 4.dp))
        desk.forEachIndexed { index, story ->
            key(story.url) {
                if (segmented) {
                    ExploreDeskRow(
                        story = story,
                        age = exploreNewsAgeLabel(copy, nowMs, story.publishedAtMs),
                        actionLabel = copy.readStory,
                        shape = com.zenoscripter.vyora.ui.components.vyoraGroupedListShape(index, desk.size),
                        onClick = { onOpen(story) }
                    )
                } else {
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = VyoraHomeDesign.HorizontalInset),
                            thickness = 1.dp,
                            color = divider
                        )
                    }
                    ExploreDeskRow(
                        story = story,
                        age = exploreNewsAgeLabel(copy, nowMs, story.publishedAtMs),
                        actionLabel = copy.readStory,
                        onClick = { onOpen(story) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreDeskRow(story: MusicNewsStory, age: String?, actionLabel: String, shape: Shape? = null, onClick: () -> Unit) {
    val segment = if (shape == null) {
        Modifier
    } else {
        Modifier
            .padding(start = VyoraHomeDesign.HorizontalInset, end = VyoraHomeDesign.HorizontalInset, bottom = 3.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    }
    Row(
        modifier = segment
            .fillMaxWidth()
            .heightIn(min = ExploreDeskThumb + 28.dp)
            .vyoraPressable(onClick = onClick, onClickLabel = actionLabel, role = Role.Button, pressedScale = VyoraPressScale.Row)
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = if (shape == null) VyoraHomeDesign.HorizontalInset else 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ExploreStoryKicker(story.source, age)
            Text(
                text = story.title,
                style = VyoraType.cardTitle.copy(fontSize = VyoraCardDesign.RowTitleSize),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        ExploreStoryArtwork(
            story = story,
            shape = VyoraCardDesign.ThumbShape,
            glyphStyle = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.size(ExploreDeskThumb)
        )
    }
}

@Composable
internal fun ExploreReleaseShelf(
    releases: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPlay: (Track) -> Unit,
    onOpenAlbum: (Track) -> Unit,
    actions: @Composable (Track) -> Unit
) {
    if (releases.isEmpty()) return
    val singleRow = VyoraIsDefaultSkin || releases.size < ExploreReleaseGridMinimum
    val columns = remember(releases, singleRow) {
        if (singleRow) releases.map(::listOf) else releases.chunked(2)
    }
    val shelfState = androidx.compose.foundation.lazy.rememberLazyListState()
    val tilt = VyoraIsDefaultSkin && defaultRailMotionEnabled()
    LazyRow(
        state = shelfState,
        contentPadding = PaddingValues(horizontal = VyoraHomeDesign.HorizontalInset),
        horizontalArrangement = Arrangement.spacedBy(if (vyoraCalmHome) VyoraHomeDesign.ShelfItemGap else ExploreReleaseColumnGap)
    ) {
        items(columns, key = { column -> "explore-release-${column.first().id}" }, contentType = { "explore-release-column" }) { column ->
            val columnKey = "explore-release-${column.first().id}"
            Column(
                modifier = Modifier
                    .width(VyoraHomeDesign.ArtworkCardWidth)
                    .then(if (tilt) Modifier.releaseShelfTilt(shelfState, columnKey) else Modifier),
                verticalArrangement = Arrangement.spacedBy(ExploreReleaseRowGap)
            ) {
                column.forEach { track ->
                    key(track.id) {
                        val isCurrent = track.id == currentTrackId
                        ExploreReleaseCard(
                            track = track,
                            isCurrent = isCurrent,
                            isPlaying = isPlaying && isCurrent,
                            isResolving = isResolving && isCurrent,
                            onPlay = { onPlay(track) },
                            onOpenAlbum = { onOpenAlbum(track) },
                            actions = { actions(track) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreReleaseCard(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPlay: () -> Unit,
    onOpenAlbum: () -> Unit,
    actions: @Composable () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val colors = MaterialTheme.colorScheme
    val locale = rememberEditorialLocale()
    val card = remember(track) { exploreReleaseCard(track) }
    val playing = isPlaying && !card.opensAlbum
    val actionLabel = when {
        card.opensAlbum -> strings.openAlbum
        playing -> strings.pause
        else -> strings.play
    }
    val eyebrow = exploreReleaseEyebrow(card.kind, strings).uppercase(locale)
    val calm = vyoraCalmHome
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(VyoraCardDesign.ArtworkShape)
                .background(colors.surfaceContainerHigh)
                .vyoraPressable(
                    onClick = if (card.opensAlbum) onOpenAlbum else onPlay,
                    enabled = !(isResolving && !card.opensAlbum),
                    onClickLabel = actionLabel,
                    role = Role.Button,
                    pressedScale = VyoraPressScale.Tile
                )
                .semantics { contentDescription = "$eyebrow, ${card.title}, ${card.subtitle}" }
        ) {
            CoverImage(track = exploreCoverArtworkTrack(track), modifier = Modifier.fillMaxSize())
            if (isCurrent && !card.opensAlbum) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (isResolving) {
                        DiscoveryLoadingIndicator(Modifier.size(18.dp), colors.onPrimaryContainer)
                    } else {
                        VyoraPlayingIndicator(playing = playing, color = colors.onPrimaryContainer, size = 14.dp)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.Top) {
            if (calm) {
                VyoraCardCaption(
                    title = card.title,
                    subtitle = card.subtitle,
                    titleLines = 1,
                    reserveTitleLines = false,
                    marqueeTitle = false,
                    modifier = Modifier.weight(1f).padding(top = VyoraCardDesign.CaptionTopGap - 6.dp).clearAndSetSemantics { }
                )
            } else Column(
                modifier = Modifier.weight(1f).padding(top = 6.dp).clearAndSetSemantics { },
                verticalArrangement = Arrangement.spacedBy(VyoraCardDesign.CaptionLineGap)
            ) {
                Text(eyebrow, style = VyoraType.overline, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(card.title, style = VyoraType.cardTitle, color = colors.onSurface, maxLines = 1, modifier = Modifier.vyoraMarquee(iterations = 1))
                Text(card.subtitle, style = VyoraType.caption, color = colors.onSurfaceVariant, maxLines = 1, modifier = Modifier.vyoraMarquee(iterations = 1))
            }
            Box(Modifier.offset(x = ExploreReleaseMenuInset)) { actions() }
        }
    }
}
