package com.zenoscripter.vyora.desktop.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.PlatformContext
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.zenoscripter.vyora.data.ArtworkTier
import com.zenoscripter.vyora.data.ArtworkTierOverride
import com.zenoscripter.vyora.data.SizedArtwork
import com.zenoscripter.vyora.desktop.app.ui.icons.VyoraIcons
import com.zenoscripter.vyora.desktop.app.ui.theme.VyoraBrand
import com.zenoscripter.vyora.desktop.core.artwork.ArtworkSource
import com.zenoscripter.vyora.desktop.core.artwork.ArtworkSources

@Composable
internal fun Artwork(
    url: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    iconSize: Dp = 24.dp,
    artworkTier: ArtworkTier? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val request = rememberArtworkRequest(url, artworkTier)
    var unavailable by remember(url) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        VyoraBrand.deepBlue,
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (request == null || unavailable) {
            Icon(
                imageVector = VyoraIcons.Disc,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(iconSize)
            )
        } else {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { state -> unavailable = state is AsyncImagePainter.State.Error },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
internal fun rememberArtworkRequest(url: String, artworkTier: ArtworkTier? = null): ImageRequest? {
    val context = LocalPlatformContext.current
    return remember(url, artworkTier, context) {
        when (val source = ArtworkSources.of(url)) {
            null -> null
            is ArtworkSource.Remote -> imageRequest(context, SizedArtwork(desktopVideoThumbnail(source.url)), artworkTier)
            is ArtworkSource.LocalFile -> imageRequest(context, source.path.toFile())
        }
    }
}

private val YoutubeThumbnailVariant = Regex("""/(default|mqdefault)\.jpg""")

private fun desktopVideoThumbnail(url: String): String =
    if (url.startsWith("https://i.ytimg.com/vi/") && '?' !in url) {
        url.replace(YoutubeThumbnailVariant, "/hqdefault.jpg")
    } else {
        url
    }

private fun imageRequest(context: PlatformContext, data: Any, artworkTier: ArtworkTier? = null): ImageRequest =
    ImageRequest.Builder(context)
        .data(data)
        .apply { extras.set(ArtworkTierOverride, artworkTier) }
        .crossfade(false)
        .build()
