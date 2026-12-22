package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.rememberVyoraAvatarPressShape
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.components.vyoraGroupedListShape
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.domain.ArtistHit
import com.zenoscripter.vyora.ui.theme.*

@Composable
internal fun SearchArtistSuggestions(
    title: String,
    artists: List<ArtistHit>,
    fallbackNames: List<String>,
    loading: Boolean,
    onArtistClick: (ArtistHit) -> Unit,
    onFallbackClick: (String) -> Unit,
) {
    val visibleArtists = artists
        .asSequence()
        .filter { it.name.isNotBlank() && it.thumbnailUrl.isNotBlank() }
        .distinctBy { artist -> artist.browseId.ifBlank { artist.name.trim().lowercase() } }
        .take(7)
        .toList()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (VyoraSkinManagesLayout) SkinSectionTitle(title, 0.dp) else VyoraSectionHeader(
            title = title,
            titleColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        when {
            visibleArtists.isNotEmpty() -> {
                visibleArtists.forEachIndexed { index, artist ->
                    SearchArtistRow(
                        index = index,
                        count = visibleArtists.size,
                        name = artist.name,
                        detail = searchArtistAudienceDetail(artist.subscribers),
                        onClick = { onArtistClick(artist) },
                    ) {
                        AsyncImage(
                            model = artist.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )
                    }
                }
            }

            loading -> {
                repeat(5) {
                    SearchArtistSuggestionSkeleton()
                }
            }

            else -> {
                val fallback = fallbackNames.take(7)
                fallback.forEachIndexed { index, name ->
                    SearchArtistRow(
                        index = index,
                        count = fallback.size,
                        name = name,
                        detail = "",
                        onClick = { onFallbackClick(name) },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchArtistRow(
    index: Int,
    count: Int,
    name: String,
    detail: String,
    onClick: () -> Unit,
    avatar: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val avatarShape = rememberVyoraAvatarPressShape(pressed = pressed, animated = LocalAnimationsEnabled.current)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SearchArtistRowHeight)
            .clip(if (VyoraIsPrism) PrismDesign.cut(PrismDesign.controlCorner) else vyoraGroupedListShape(index, count))
            .background(if (com.zenoscripter.vyora.ui.theme.VyoraIsSpotify) Color.Transparent else if (VyoraIsPrism) VyoraPanel else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f))
            .vyoraPressable(
                onClick = onClick,
                role = Role.Button,
                pressedScale = VyoraPressScale.Row,
                interactionSource = interaction
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(SearchArtistAvatarSize)
                .clip(searchArtistAvatarShape(avatarShape)),
        ) {
            avatar()
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = name,
                color = MaterialTheme.colorScheme.onSurface,
                style = VyoraType.contentTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = VyoraType.metadata,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
    }
}

private fun searchArtistAvatarShape(default: androidx.compose.ui.graphics.Shape): androidx.compose.ui.graphics.Shape = when {
    VyoraIsTorque -> RoundedCornerShape(2.dp)
    VyoraIsNocturne -> RoundedCornerShape(Nocturne78Design.artworkCorner)
    else -> default
}

@Composable
private fun SearchArtistSuggestionSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SearchArtistRowHeight)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(SearchArtistAvatarSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.46f)
                    .height(15.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.28f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
            )
        }
    }
}

private val SearchArtistAvatarSize = 56.dp
private val SearchArtistRowHeight = 72.dp

private val SearchArtistLeadingLabel = Regex("^[^•·|]{1,24}\\s*[•·|]\\s*")

internal fun searchArtistAudienceDetail(detail: String): String {
    val trimmed = detail.trim()
    val stripped = trimmed.replaceFirst(SearchArtistLeadingLabel, "").trim()
    return stripped.ifBlank { trimmed }
}
