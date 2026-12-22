package com.zenoscripter.vyora.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.components.vyoraUtilityColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.zenoscripter.vyora.ui.components.VyoraPastelAmber
import com.zenoscripter.vyora.ui.components.VyoraPastelLavender
import com.zenoscripter.vyora.ui.components.VyoraPastelPeriwinkle
import com.zenoscripter.vyora.ui.components.VyoraPastelRose
import com.zenoscripter.vyora.ui.components.VyoraUtilitySeed
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_ALBUMS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_CHART_MARKET
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_COLLECTIONS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_CURATED_PLAYLISTS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_DAILY_DISCOVER
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_FAVORITE_RADIO
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_FORGOTTEN_FAVORITES
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_MORE_MUSIC
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_NEW_RELEASES
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_OFFLINE_DOWNLOADS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_OFFLINE_FAVORITES
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_OFFLINE_PLAYLISTS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_OFFLINE_RECENT
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_ORBIT
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_QUICK_PICKS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_RELEASE_RADAR
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_SIMILAR_ARTISTS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_TRENDING_ARTISTS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_VIDEOS
import com.zenoscripter.vyora.ui.i18n.HOME_SUBTITLE_YOUR_MUSIC
import com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin

@Immutable
internal data class HomeSectionMedallion(val icon: ImageVector, val seed: Color)

internal const val HOME_MEDALLION_NONE = -1
internal const val HOME_MEDALLION_GENRE_HITS = 100
internal const val HOME_MEDALLION_MOST_DISCUSSED = 101
internal const val HOME_MEDALLION_TRENDING_VIDEOS = 102
internal const val HOME_MEDALLION_DISCOVERY = 103

internal fun homeSectionMedallion(key: Int): HomeSectionMedallion? = null

private val homeSectionMedallions: Map<Int, HomeSectionMedallion> by lazy {
    mapOf(
        HOME_SUBTITLE_OFFLINE_DOWNLOADS to HomeSectionMedallion(Icons.Rounded.DownloadDone, VyoraUtilitySeed),
        HOME_SUBTITLE_OFFLINE_PLAYLISTS to HomeSectionMedallion(Icons.AutoMirrored.Rounded.QueueMusic, VyoraPastelLavender),
        HOME_SUBTITLE_OFFLINE_FAVORITES to HomeSectionMedallion(Icons.Rounded.Favorite, VyoraPastelRose),
        HOME_SUBTITLE_OFFLINE_RECENT to HomeSectionMedallion(Icons.Rounded.History, VyoraPastelPeriwinkle),
        HOME_SUBTITLE_ORBIT to HomeSectionMedallion(Icons.Rounded.TrackChanges, VyoraPastelLavender),
        HOME_SUBTITLE_QUICK_PICKS to HomeSectionMedallion(Icons.Rounded.Bolt, VyoraPastelAmber),
        HOME_SUBTITLE_FORGOTTEN_FAVORITES to HomeSectionMedallion(Icons.Rounded.Restore, VyoraPastelRose),
        HOME_SUBTITLE_ALBUMS to HomeSectionMedallion(Icons.Rounded.Album, VyoraPastelPeriwinkle),
        HOME_SUBTITLE_TRENDING_ARTISTS to HomeSectionMedallion(Icons.AutoMirrored.Rounded.TrendingUp, VyoraPastelRose),
        HOME_SUBTITLE_NEW_RELEASES to HomeSectionMedallion(Icons.Rounded.NewReleases, VyoraPastelAmber),
        HOME_SUBTITLE_VIDEOS to HomeSectionMedallion(Icons.Rounded.SmartDisplay, VyoraUtilitySeed),
        HOME_SUBTITLE_RELEASE_RADAR to HomeSectionMedallion(Icons.Rounded.Radar, VyoraPastelLavender),
        HOME_SUBTITLE_SIMILAR_ARTISTS to HomeSectionMedallion(Icons.Rounded.Group, VyoraPastelPeriwinkle),
        HOME_SUBTITLE_MORE_MUSIC to HomeSectionMedallion(Icons.Rounded.LibraryMusic, VyoraUtilitySeed),
        HOME_SUBTITLE_CURATED_PLAYLISTS to HomeSectionMedallion(Icons.Rounded.AutoAwesome, VyoraPastelLavender),
        HOME_SUBTITLE_COLLECTIONS to HomeSectionMedallion(Icons.Rounded.CollectionsBookmark, VyoraPastelAmber),
        HOME_SUBTITLE_DAILY_DISCOVER to HomeSectionMedallion(Icons.Rounded.Explore, VyoraUtilitySeed),
        HOME_SUBTITLE_FAVORITE_RADIO to HomeSectionMedallion(Icons.Rounded.Radio, VyoraPastelRose),
        HOME_SUBTITLE_CHART_MARKET to HomeSectionMedallion(Icons.Rounded.Leaderboard, VyoraPastelAmber),
        HOME_SUBTITLE_YOUR_MUSIC to HomeSectionMedallion(Icons.Rounded.LibraryMusic, VyoraPastelPeriwinkle),
        HOME_MEDALLION_GENRE_HITS to HomeSectionMedallion(Icons.Rounded.Leaderboard, VyoraPastelPeriwinkle),
        HOME_MEDALLION_MOST_DISCUSSED to HomeSectionMedallion(Icons.Rounded.Forum, VyoraPastelRose),
        HOME_MEDALLION_TRENDING_VIDEOS to HomeSectionMedallion(Icons.Rounded.Theaters, VyoraUtilitySeed),
        HOME_MEDALLION_DISCOVERY to HomeSectionMedallion(Icons.Rounded.Style, VyoraPastelRose)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeSectionMedallionBadge(medallion: HomeSectionMedallion, modifier: Modifier = Modifier) {
    val tone = vyoraUtilityColors(medallion.seed)
    Box(
        modifier.size(if (VyoraIsDefaultSkin) 32.dp else 40.dp).clip(MaterialShapes.Circle.toShape()).background(tone.accent),
        contentAlignment = Alignment.Center
    ) {
        Icon(medallion.icon, contentDescription = null, tint = tone.onAccent, modifier = Modifier.size(if (VyoraIsDefaultSkin) 16.dp else 20.dp))
    }
}
