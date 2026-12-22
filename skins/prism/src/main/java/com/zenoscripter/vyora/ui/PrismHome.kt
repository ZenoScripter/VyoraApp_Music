package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.ExploreZone
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.components.VyoraLoadingIndicator
import com.zenoscripter.vyora.ui.components.VyoraPlayingIndicator
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.*

@Composable
internal fun PrismPageHeader(title: String, subtitle: String = "", actions: @Composable RowScope.() -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (VyoraIsTorque) title.uppercase() else title, color = VyoraText,
                style = when {
                    VyoraIsSpotify -> MaterialTheme.typography.headlineMedium
                    VyoraIsTorque -> MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, lineHeight = 34.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, letterSpacing = 3.sp)
                    else -> MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp, lineHeight = 38.sp)
                },
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).semantics { heading() }
            )
            actions()
        }
        if (subtitle.isNotBlank()) Text(subtitle, color = VyoraMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun PrismPlayDisc(playing: Boolean, resolving: Boolean, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(PrismAccent.gradient()), contentAlignment = Alignment.Center) {
        val glyph = if (VyoraIsIvory) IvoryDesign.onInk else if (VyoraIsSpotify) Color.Black else Color.White
        if (resolving) VyoraLoadingIndicator(color = glyph, modifier = Modifier.size(size * 0.42f))
        else Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = glyph, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
internal fun PrismHomeHeader(
    greeting: String, date: String, hero: StudioHero?, inset: Dp, onSearch: () -> Unit, onSettings: () -> Unit,
    dayPart: String = "", name: String = "", onOpenZone: (ExploreZone) -> Unit = {}
) {
    if (VyoraIsSpotify) {
        SpotifyHomeHeader(hero, inset)
        return
    }
    if (VyoraIsIvory) {
        IvoryHomeHeader(greeting, date, hero, inset, onSearch, onSettings, dayPart, name)
        return
    }
    val strings = LocalVyoraStrings.current
    Column(Modifier.fillMaxWidth().padding(horizontal = inset)) {
        val actions: @Composable RowScope.() -> Unit = {
            com.zenoscripter.vyora.ui.rewind.RewindEntry()
            IconButton(onClick = onSearch, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Search, strings.search, tint = VyoraText) }
            IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Settings, strings.settings, tint = VyoraText) }
        }
        if (name.isNotBlank()) {
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                SkinNameGreeting(greeting, dayPart, name, Modifier.weight(1f))
                actions()
            }
        } else PrismPageHeader(greeting, date, actions)
        if (hero != null) {
            Spacer(Modifier.height(8.dp))
            if (VyoraIsTorque) TorqueSoundtrackHero(hero, strings.play) else PrismSoundtrackHero(hero, strings.play)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun PrismCompactShelf(items: List<StudioShelfItem>, isPlaying: Boolean, inset: Dp, modifier: Modifier) {
    if (VyoraIsSpotify) {
        SpotifyShortcutGrid(items, isPlaying, inset, modifier)
        return
    }
    if (VyoraIsIvory) {
        IvoryCompactShelf(items, isPlaying, inset, modifier)
        return
    }
    val pages = remember(items) { items.chunked(3) }
    LazyRow(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = (inset - 8.dp).coerceAtLeast(0.dp)), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(pages, key = { index, page -> "$index:${page.first().key}" }, contentType = { _, _ -> "PrismHome-pages" }) { _, page ->
            Column(Modifier.width(312.dp), verticalArrangement = Arrangement.spacedBy(if (VyoraIsTorque) 2.dp else 0.dp)) {
                page.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 72.dp).clip(RoundedCornerShape(PrismDesign.controlCorner))
                            .background(if (VyoraIsTorque) { if (item.current) VyoraPanelSoft else VyoraPanel } else if (item.current) PrismAccent.Tint else Color.Transparent)
                            .vyoraPressable(onClick = item.onClick, onLongClick = item.onLongClick, onClickLabel = item.title, role = Role.Button)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(Modifier.size(56.dp).clip(if (item.round) CircleShape else RoundedCornerShape(PrismDesign.tileCorner))) { item.artwork(Modifier.fillMaxSize(), item.round) }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.title, color = if (item.current) VyoraCyan else VyoraText, style = MaterialTheme.typography.titleSmall, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (item.subtitle.isNotBlank()) Text(item.subtitle, color = VyoraMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (item.current) VyoraPlayingIndicator(playing = isPlaying, color = VyoraCyan, size = 12.dp)
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrismCollectionCard(title: String, subtitle: String, artwork: Track?, onOpen: () -> Unit, modifier: Modifier) {
    val ivory = VyoraIsIvory
    val content = if (ivory) IvoryDesign.onInk else VyoraText
    Row(
        modifier.fillMaxWidth().clip(PrismDesign.cut(PrismDesign.surfaceCorner)).background(if (ivory) IvoryDesign.ink else VyoraPanel)
            .vyoraPressable(onClick = onOpen, onClickLabel = title, role = Role.Button).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = content, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = if (ivory) content.copy(alpha = 0.7f) else VyoraMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.size(36.dp).clip(CircleShape).background(if (ivory) IvoryDesign.onInk else PrismAccent.Tint), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = if (ivory) IvoryDesign.ink else VyoraCyan, modifier = Modifier.size(20.dp))
            }
        }
        if (artwork != null) Box(Modifier.size(96.dp).clip(if (ivory) IvoryDesign.coverShape else RoundedCornerShape(PrismDesign.controlCorner))) { CoverImage(artwork, Modifier.fillMaxSize()) }
    }
}

@Composable
internal fun PrismArtworkShelf(items: List<StudioShelfItem>, isPlaying: Boolean, inset: Dp, modifier: Modifier) {
    if (VyoraIsSpotify) {
        SpotifyCarousel(items, isPlaying, inset, modifier)
        return
    }
    if (VyoraIsIvory) {
        IvoryShowcaseShelf(items, isPlaying, inset, modifier)
        return
    }
    LazyRow(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = inset), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(items, key = { _, item -> item.key }, contentType = { _, _ -> "PrismHome-items" }) { _, item ->
            Column(
                Modifier.width(if (item.round) 124.dp else 148.dp)
                    .vyoraPressable(onClick = item.onClick, onLongClick = item.onLongClick, onClickLabel = item.title, role = Role.Button),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = if (item.round) Alignment.CenterHorizontally else Alignment.Start
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(if (item.round) CircleShape else RoundedCornerShape(PrismDesign.controlCorner))) {
                    item.artwork(Modifier.fillMaxSize(), false)
                    if (item.current) Box(
                        Modifier.align(Alignment.BottomEnd).padding(8.dp).size(28.dp).clip(CircleShape).background(PrismAccent.gradient()),
                        contentAlignment = Alignment.Center
                    ) { VyoraPlayingIndicator(playing = isPlaying, color = Color.White, size = 12.dp) }
                }
                Spacer(Modifier.height(2.dp))
                Text(item.title, color = if (item.current) VyoraCyan else VyoraText, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (item.subtitle.isNotBlank()) Text(item.subtitle, color = VyoraMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
