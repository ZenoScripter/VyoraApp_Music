package com.zenoscripter.vyora.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zenoscripter.vyora.domain.AlbumHit
import com.zenoscripter.vyora.ui.i18n.VyoraMonoHomeStrings
import com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic
import com.zenoscripter.vyora.ui.theme.VyoraIsAtelier
import com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
import com.zenoscripter.vyora.ui.theme.VyoraIsIvory
import com.zenoscripter.vyora.ui.theme.VyoraIsMono
import com.zenoscripter.vyora.ui.theme.VyoraIsQobuz
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.VyoraIsTorque
import com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic
import com.zenoscripter.vyora.viewmodel.HomeViewModel

internal data class DefaultHomeAlbumShelf(val albums: List<AlbumHit>, val title: String)

@Composable
internal fun rememberDefaultHomeAlbumShelf(
    viewModel: HomeViewModel,
    enabled: Boolean,
    selectedChartId: String?,
    languageCode: String,
    personalAlbums: List<AlbumHit>,
    personalTitle: String
): DefaultHomeAlbumShelf {
    if (!homeAlbumsUseNewReleases(enabled)) {
        return remember(personalAlbums, personalTitle) { DefaultHomeAlbumShelf(personalAlbums, personalTitle) }
    }
    val newThisWeek by viewModel.appleNewThisWeek.collectAsStateWithLifecycle()
    LifecycleResumeEffect(selectedChartId, languageCode) {
        viewModel.ensureAppleNewThisWeek()
        onPauseOrDispose { }
    }
    return remember(newThisWeek.albums, personalAlbums, personalTitle, languageCode) {
        val releases = newThisWeek.albums.distinctBy(::atelierAlbumKey)
        if (releases.isEmpty()) DefaultHomeAlbumShelf(personalAlbums, personalTitle)
        else DefaultHomeAlbumShelf(releases, VyoraMonoHomeStrings.forCode(languageCode).newAlbums)
    }
}

internal fun homeAlbumsUseNewReleases(enabled: Boolean): Boolean = defaultHomeUsesNewReleases(enabled) || (enabled && VyoraIsSpotify)

internal fun defaultHomeUsesNewReleases(enabled: Boolean): Boolean =
    enabled && VyoraIsDefaultSkin && !VyoraIsTorque && !VyoraIsIvory &&
        !VyoraIsMono && !VyoraIsAtelier && !VyoraIsQobuz && !VyoraIsAppleMusic && !VyoraIsYouTubeMusic && !VyoraIsSpotify

@Composable
internal fun rememberDefaultHomePullRefresh(viewModel: HomeViewModel, enabled: Boolean, onPullRefresh: () -> Unit): () -> Unit {
    val active = homeAlbumsUseNewReleases(enabled)
    val latestRefresh by rememberUpdatedState(onPullRefresh)
    return remember(viewModel, active) {
        {
            latestRefresh()
            if (active) viewModel.ensureAppleNewThisWeek(force = true)
        }
    }
}
