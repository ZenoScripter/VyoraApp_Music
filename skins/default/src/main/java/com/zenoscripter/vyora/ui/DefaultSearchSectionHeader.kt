package com.zenoscripter.vyora.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.domain.SearchFilter
import com.zenoscripter.vyora.ui.components.VyoraPastelAmber
import com.zenoscripter.vyora.ui.components.VyoraPastelLavender
import com.zenoscripter.vyora.ui.components.VyoraPastelPeriwinkle
import com.zenoscripter.vyora.ui.components.VyoraPastelRose
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.VyoraSectionShowAll
import com.zenoscripter.vyora.ui.components.VyoraUtilitySeed

@Composable
internal fun DefaultSearchSectionHeader(
    title: String,
    section: SearchFilter,
    showAll: Boolean,
    onShowAll: () -> Unit
) {
    val (icon, seed) = when (section) {
        SearchFilter.Artists -> Icons.Rounded.Person to VyoraPastelRose
        SearchFilter.Albums -> Icons.Rounded.Album to VyoraPastelLavender
        SearchFilter.Playlists -> Icons.AutoMirrored.Rounded.QueueMusic to VyoraPastelPeriwinkle
        SearchFilter.Songs -> Icons.Rounded.MusicNote to VyoraPastelAmber
        SearchFilter.Videos -> Icons.Rounded.SmartDisplay to VyoraUtilitySeed
        SearchFilter.All -> Icons.Rounded.Search to VyoraUtilitySeed
    }
    VyoraSectionHeader(
        title = title,
        leadingIcon = icon,
        leadingSeed = seed,
        modifier = Modifier.heightIn(min = 48.dp),
        actions = { if (showAll) VyoraSectionShowAll(onClick = onShowAll) }
    )
}
