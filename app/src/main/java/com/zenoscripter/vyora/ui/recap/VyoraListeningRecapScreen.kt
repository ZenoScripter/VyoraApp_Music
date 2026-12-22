package com.zenoscripter.vyora.ui.recap

import com.zenoscripter.vyora.ui.components.VyoraMediaTitle
import com.zenoscripter.vyora.ui.overlayScreenBottomPadding
import com.zenoscripter.vyora.ui.components.VyoraBackButton
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.domain.recap.Daypart
import com.zenoscripter.vyora.domain.recap.ListeningPulsePoint
import com.zenoscripter.vyora.domain.recap.ListeningRecapPeriod
import com.zenoscripter.vyora.domain.recap.ListeningRecapSummary
import com.zenoscripter.vyora.domain.recap.RecapHighlightStat
import com.zenoscripter.vyora.domain.recap.TopAlbumStat
import com.zenoscripter.vyora.domain.recap.TopArtistStat
import com.zenoscripter.vyora.domain.recap.TopTrackStat
import com.zenoscripter.vyora.ui.components.VyoraArtistAvatar
import com.zenoscripter.vyora.ui.components.VyoraConnectedDefaults
import com.zenoscripter.vyora.ui.components.VyoraConnectedPosition
import com.zenoscripter.vyora.ui.components.VyoraConnectedStyle
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraSkeletonBlock
import com.zenoscripter.vyora.ui.components.vyoraArtistAccent
import com.zenoscripter.vyora.ui.components.vyoraConnectedRowSurface
import com.zenoscripter.vyora.ui.components.vyoraConnectedSurface
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.VyoraBlack
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraInk
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraOrange
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraPink
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.VyoraTypeRhythm
import com.zenoscripter.vyora.ui.theme.VyoraViolet
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.time.format.TextStyle as DayTextStyle

private val RecapPeriods = listOf(
    ListeningRecapPeriod.Days7,
    ListeningRecapPeriod.Days30,
    ListeningRecapPeriod.Days365,
    ListeningRecapPeriod.AllTime
)

@Composable
fun VyoraListeningRecapOverlay(
    recap: ListeningRecapSummary,
    period: ListeningRecapPeriod,
    loading: Boolean,
    modifier: Modifier = Modifier,
    onSelectPeriod: (ListeningRecapPeriod) -> Unit,
    onPlayTrack: ((TopTrackStat) -> Unit)? = null,
    onOpenArtist: ((String) -> Unit)? = null,
    onClose: () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val locale = remember(strings.code) { Locale.forLanguageTag(strings.code) }
    val number = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val isDark = MaterialTheme.colorScheme.background.run { (red * 0.299 + green * 0.587 + blue * 0.114) < 0.5 }
    val bgGradient = if (isDark) {
        Brush.verticalGradient(listOf(VyoraInk, VyoraBlack))
    } else {
        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background))
    }

    val style = VyoraConnectedDefaults.style(accent = VyoraCyan)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = overlayScreenBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(contentType = "recap-header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VyoraBackButton(onClick = onClose, contentDescription = strings.back)
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = strings.listeningRecap,
                            color = VyoraText,
                            fontSize = 24.sp,
                            lineHeight = VyoraTypeRhythm.lineHeight(24.sp),
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = strings.recapSubtitle,
                            color = VyoraMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item(contentType = "recap-period-selector") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(style.gap)
                ) {
                    RecapPeriods.forEachIndexed { index, entry ->
                        RecapPeriodChip(
                            label = periodLabel(entry, strings),
                            selected = entry == period,
                            position = VyoraConnectedPosition.of(index, RecapPeriods.size),
                            style = style,
                            accent = VyoraCyan,
                            onClick = { onSelectPeriod(entry) }
                        )
                    }
                }
            }

            if (loading && !recap.hasSignal) {
                item(contentType = "recap-loading") {
                    Column(
                        modifier = Modifier.padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VyoraSkeletonBlock(width = 240.dp, height = 32.dp, accent = VyoraCyan)
                        VyoraSkeletonBlock(width = 340.dp, height = 110.dp, accent = VyoraCyan)
                        VyoraSkeletonBlock(width = 340.dp, height = 80.dp, accent = VyoraCyan)
                        VyoraSkeletonBlock(width = 340.dp, height = 80.dp, accent = VyoraCyan)
                    }
                }
            } else if (!recap.hasSignal) {
                item(contentType = "recap-empty") {
                    RecapEmptyView(strings = strings)
                }
            } else {
                item(contentType = "recap-hero") {
                    RecapHeroCard(
                        recap = recap,
                        period = period,
                        strings = strings,
                        number = number,
                        isDark = isDark
                    )
                }

                item(contentType = "recap-highlights-title") {
                    RecapSectionTitle(title = strings.highlightsTitle, icon = Icons.Rounded.AutoAwesome, accent = VyoraViolet)
                }
                item(contentType = "recap-highlights") {
                    RecapHighlightsGrid(
                        recap = recap,
                        strings = strings,
                        locale = locale,
                        number = number,
                        isDark = isDark
                    )
                }

                if (recap.topTracks.isNotEmpty()) {
                    item(contentType = "recap-tracks-title") {
                        RecapSectionTitle(title = strings.topTracksTitle, icon = Icons.Rounded.Headphones, accent = VyoraCyan)
                    }
                    itemsIndexed(
                        recap.topTracks,
                        key = { _, track -> "recap-track-${track.trackId}-${track.rank}" },
                        contentType = { _, _ -> "recap-track-row" }
                    ) { index, track ->
                        TopTrackRow(
                            track = track,
                            position = VyoraConnectedPosition.of(index, recap.topTracks.size),
                            style = style,
                            strings = strings,
                            number = number,
                            onPlay = { onPlayTrack?.invoke(track) }
                        )
                    }
                }

                if (recap.topArtists.isNotEmpty()) {
                    item(contentType = "recap-artists-title") {
                        RecapSectionTitle(title = strings.topArtistsTitle, icon = Icons.Rounded.Person, accent = VyoraPink)
                    }
                    itemsIndexed(
                        recap.topArtists,
                        key = { _, artist -> "recap-artist-${artist.name}-${artist.rank}" },
                        contentType = { _, _ -> "recap-artist-row" }
                    ) { index, artist ->
                        TopArtistRow(
                            artist = artist,
                            position = VyoraConnectedPosition.of(index, recap.topArtists.size),
                            style = style,
                            strings = strings,
                            number = number,
                            onOpen = { onOpenArtist?.invoke(artist.name) }
                        )
                    }
                }

                if (recap.topAlbums.isNotEmpty()) {
                    item(contentType = "recap-albums-title") {
                        RecapSectionTitle(title = strings.topAlbumsTitle, icon = Icons.Rounded.Album, accent = VyoraOrange)
                    }
                    itemsIndexed(
                        recap.topAlbums,
                        key = { _, album -> "recap-album-${album.title}-${album.rank}" },
                        contentType = { _, _ -> "recap-album-row" }
                    ) { index, album ->
                        TopAlbumRow(
                            album = album,
                            position = VyoraConnectedPosition.of(index, recap.topAlbums.size),
                            style = style,
                            strings = strings,
                            number = number
                        )
                    }
                }

                if (recap.dailyActivity.any { it.listenedMs > 0L }) {
                    item(contentType = "recap-pulse-title") {
                        val chartTitle = if (period == ListeningRecapPeriod.Days365 || period == ListeningRecapPeriod.AllTime) {
                            strings.recapRecentActivity
                        } else {
                            strings.pulseProActivity
                        }
                        val chartSubtitle = if (period == ListeningRecapPeriod.Days365 || period == ListeningRecapPeriod.AllTime) {
                            strings.recapActivityLast30Days
                        } else {
                            null
                        }
                        RecapSectionTitle(
                            title = chartTitle,
                            subtitle = chartSubtitle,
                            icon = Icons.Rounded.CalendarMonth,
                            accent = VyoraCyan
                        )
                    }
                    item(contentType = "recap-pulse-chart") {
                        RecapTimelineChart(
                            points = recap.dailyActivity,
                            locale = locale,
                            strings = strings,
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RecapPeriodChip(
    label: String,
    selected: Boolean,
    position: VyoraConnectedPosition,
    style: VyoraConnectedStyle,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .vyoraConnectedRowSurface(position, style, selected = selected)
            .vyoraPressable(
                onClick = onClick,
                pressedScale = VyoraPressScale.Row,
                role = Role.Tab,
                onClickLabel = label
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) accent else VyoraMuted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecapHeroCard(
    recap: ListeningRecapSummary,
    period: ListeningRecapPeriod,
    strings: VyoraStrings,
    number: NumberFormat,
    isDark: Boolean
) {
    val shape = RoundedCornerShape(26.dp)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
    val panelBg = if (isDark) VyoraPanel.copy(alpha = 0.95f) else MaterialTheme.colorScheme.surface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = panelBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            VyoraCyan.copy(alpha = if (isDark) 0.12f else 0.08f),
                            VyoraViolet.copy(alpha = if (isDark) 0.08f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VyoraCyan.copy(alpha = 0.14f))
                        .border(1.dp, VyoraCyan.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = periodLabel(period, strings).uppercase(),
                        color = VyoraCyan,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = formatRecapDuration(recap.totalListenMs, strings, number),
                        color = VyoraText,
                        fontSize = 38.sp,
                        lineHeight = VyoraTypeRhythm.lineHeight(38.sp),
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.0).sp
                    )
                    Text(
                        text = strings.pulseMinutes,
                        color = VyoraMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapMiniStat(
                        icon = Icons.Rounded.PlayArrow,
                        value = number.format(recap.totalPlays),
                        label = strings.pulsePlays,
                        accent = VyoraCyan,
                        isDark = isDark
                    )
                    RecapMiniStat(
                        icon = Icons.Rounded.MusicNote,
                        value = number.format(recap.uniqueTracks),
                        label = strings.statTracks,
                        accent = VyoraViolet,
                        isDark = isDark
                    )
                    RecapMiniStat(
                        icon = Icons.Rounded.Person,
                        value = number.format(recap.uniqueArtists),
                        label = strings.statArtists,
                        accent = VyoraPink,
                        isDark = isDark
                    )
                    if (recap.uniqueAlbums > 0) {
                        RecapMiniStat(
                            icon = Icons.Rounded.Album,
                            value = number.format(recap.uniqueAlbums),
                            label = strings.albumsPlain,
                            accent = VyoraOrange,
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.RecapMiniStat(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    isDark: Boolean = true
) {
    val bg = if (isDark) Color.White.copy(alpha = 0.035f) else Color.Black.copy(alpha = 0.03f)
    val border = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Text(text = value, color = VyoraText, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1)
        Text(
            text = label,
            color = VyoraMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecapHighlightsGrid(
    recap: ListeningRecapSummary,
    strings: VyoraStrings,
    locale: Locale,
    number: NumberFormat,
    isDark: Boolean
) {
    val highlights = recap.highlights
    val timeFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
    }
    val percentFormat = remember(locale) {
        NumberFormat.getPercentInstance(locale).apply {
            maximumFractionDigits = 0
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecapHighlightCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.LocalFireDepartment,
                accent = VyoraOrange,
                title = strings.streakHighlight,
                headline = "${number.format(highlights.currentStreakDays)} ${strings.recapUnitDays}",
                subtitle = if (highlights.bestStreakDays > 0) {
                    strings.recapStreakMax.replace("%s", number.format(highlights.bestStreakDays))
                } else "",
                isDark = isDark
            )
            val daypartName = highlights.favoriteDaypart?.let { formatDaypart(it, strings) }.orEmpty()
            val hourText = if (highlights.favoriteHour in 0..23) {
                LocalTime.of(highlights.favoriteHour, 0).format(timeFormatter)
            } else ""
            if (daypartName.isNotBlank()) {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Schedule,
                    accent = VyoraViolet,
                    title = strings.favoriteTimeHighlight,
                    headline = daypartName,
                    subtitle = if (hourText.isNotBlank()) "${strings.pulseProPeak}: $hourText" else "",
                    isDark = isDark
                )
            } else {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.CheckCircle,
                    accent = VyoraViolet,
                    title = strings.recapCompletionRate,
                    headline = percentFormat.format(recap.completionRate / 100.0),
                    subtitle = "${number.format(recap.totalPlays)} ${strings.pulsePlays}",
                    isDark = isDark
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val mostActiveText = highlights.mostActiveDayDate?.format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
            ) ?: ""
            RecapHighlightCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.CalendarMonth,
                accent = VyoraCyan,
                title = strings.mostActiveDayHighlight,
                headline = if (highlights.mostActiveDayMinutes > 0) "${number.format(highlights.mostActiveDayMinutes)} ${strings.recapUnitMinutes}" else "—",
                subtitle = mostActiveText,
                isDark = isDark
            )
            if (highlights.discoveryRate >= 0) {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Explore,
                    accent = VyoraPink,
                    title = strings.discoveryHighlight,
                    headline = percentFormat.format(highlights.discoveryRate / 100.0),
                    subtitle = "${percentFormat.format(highlights.repeatRate / 100.0)} ${strings.recapRepeatLabel}",
                    isDark = isDark
                )
            } else {
                RecapHighlightCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Schedule,
                    accent = VyoraPink,
                    title = strings.pulseProAverage,
                    headline = "${number.format(highlights.averageMinutesPerDay)} ${strings.recapUnitMinutes}",
                    subtitle = periodLabel(recap.period, strings),
                    isDark = isDark
                )
            }
        }

        if (highlights.mostReplayedTrack != null) {
            val track = highlights.mostReplayedTrack
            RecapHighlightCard(
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Replay,
                accent = Color(0xFFFFC857),
                title = strings.replayHighlight,
                headline = track.title,
                subtitle = "${track.artist} · ${number.format(track.plays)} ${strings.pulsePlays}",
                isDark = isDark
            )
        }
    }
}

@Composable
private fun RecapHighlightCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    accent: Color,
    title: String,
    headline: String,
    subtitle: String,
    isDark: Boolean
) {
    val cardShape = RoundedCornerShape(18.dp)
    val panelBg = if (isDark) VyoraPanel.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface
    val borderCol = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)

    Surface(
        modifier = modifier,
        shape = cardShape,
        color = panelBg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Text(
                    text = title,
                    color = VyoraMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = headline,
                color = VyoraText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = VyoraMuted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopTrackRow(
    track: TopTrackStat,
    position: VyoraConnectedPosition,
    style: VyoraConnectedStyle,
    strings: VyoraStrings,
    number: NumberFormat,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .vyoraConnectedSurface(position, style)
            .vyoraPressable(
                onClick = onPlay,
                pressedScale = VyoraPressScale.Row,
                role = Role.Button,
                onClickLabel = track.title
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(track.rank)}",
            color = if (track.rank == 1) VyoraCyan else VyoraMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            if (track.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = track.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = VyoraMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            VyoraMediaTitle(
                text = track.title,
                color = VyoraText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = VyoraMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(track.plays)} ${strings.pulsePlays}",
                color = VyoraCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(track.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VyoraMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TopArtistRow(
    artist: TopArtistStat,
    position: VyoraConnectedPosition,
    style: VyoraConnectedStyle,
    strings: VyoraStrings,
    number: NumberFormat,
    onOpen: () -> Unit
) {
    val artistAccents = remember(artist.name) { vyoraArtistAccent(artist.name) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .vyoraConnectedSurface(position, style)
            .vyoraPressable(
                onClick = onOpen,
                pressedScale = VyoraPressScale.Row,
                role = Role.Button,
                onClickLabel = artist.name
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(artist.rank)}",
            color = if (artist.rank == 1) VyoraPink else VyoraMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        VyoraArtistAvatar(
            name = artist.name,
            thumbnailUrl = artist.thumbnailUrl,
            accentStart = artistAccents.first,
            accentEnd = artistAccents.second,
            size = 44.dp
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = artist.name,
                color = VyoraText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (artist.trackCount > 0) {
                Text(
                    text = strings.formatTrackCount(artist.trackCount),
                    color = VyoraMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(artist.plays)} ${strings.pulsePlays}",
                color = VyoraPink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(artist.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VyoraMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TopAlbumRow(
    album: TopAlbumStat,
    position: VyoraConnectedPosition,
    style: VyoraConnectedStyle,
    strings: VyoraStrings,
    number: NumberFormat
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .vyoraConnectedSurface(position, style)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "#${number.format(album.rank)}",
            color = if (album.rank == 1) VyoraOrange else VyoraMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(VyoraOrange.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            if (album.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = album.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = VyoraOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = album.title,
                color = VyoraText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = album.artist,
                color = VyoraMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${number.format(album.plays)} ${strings.pulsePlays}",
                color = VyoraOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${number.format(album.totalMinutes)} ${strings.recapUnitMinutes}",
                color = VyoraMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun RecapTimelineChart(
    points: List<ListeningPulsePoint>,
    locale: Locale,
    strings: VyoraStrings,
    isDark: Boolean
) {
    val peakMs = points.maxOfOrNull { it.listenedMs } ?: 0L
    val panelBg = if (isDark) VyoraPanel.copy(alpha = 0.85f) else MaterialTheme.colorScheme.surface
    val borderCol = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = panelBg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { point ->
                    val fraction = if (peakMs > 0L) {
                        (point.listenedMs.toFloat() / peakMs.toFloat()).coerceIn(0.08f, 1f)
                    } else {
                        0.08f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                if (point.listenedMs == peakMs && peakMs > 0L) {
                                    VyoraCyan
                                } else if (point.listenedMs > 0L) {
                                    VyoraCyan.copy(alpha = 0.65f)
                                } else {
                                    Color.White.copy(alpha = 0.06f)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapSectionTitle(
    title: String,
    icon: ImageVector,
    accent: Color,
    subtitle: String? = null
) {
    Column(modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                color = VyoraText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = VyoraMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 24.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun RecapEmptyView(strings: VyoraStrings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(VyoraCyan.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = null,
                tint = VyoraCyan,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = strings.emptyRecapTitle,
            color = VyoraText,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = strings.emptyRecapSubtitle,
            color = VyoraMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

private fun periodLabel(period: ListeningRecapPeriod, strings: VyoraStrings): String = when (period) {
    ListeningRecapPeriod.Days7 -> strings.recapPeriod7Days
    ListeningRecapPeriod.Days30 -> strings.recapPeriod30Days
    ListeningRecapPeriod.Days365 -> strings.recapPeriod365Days
    ListeningRecapPeriod.AllTime -> strings.recapPeriodAllTime
}

private fun formatRecapDuration(listenedMs: Long, strings: VyoraStrings, number: NumberFormat): String {
    val totalMinutes = listenedMs / 60_000L
    val hours = totalMinutes / 60L
    val remainingMinutes = totalMinutes % 60L
    return when {
        hours > 0 && remainingMinutes > 0 -> "${number.format(hours)} ${strings.recapUnitHours} ${number.format(remainingMinutes)} ${strings.recapUnitMinutes}"
        hours > 0 -> "${number.format(hours)} ${strings.recapUnitHours}"
        else -> "${number.format(totalMinutes)} ${strings.recapUnitMinutes}"
    }
}

private fun formatDaypart(daypart: Daypart, strings: VyoraStrings): String = when (daypart) {
    Daypart.Morning -> strings.daypartMorning
    Daypart.Afternoon -> strings.daypartAfternoon
    Daypart.Evening -> strings.daypartEvening
    Daypart.Night -> strings.daypartNight
}
