package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.VyoraPersonalOrbit
import com.zenoscripter.vyora.domain.Track
import java.util.Locale

internal const val HOME_PERSONAL_ORBIT_GRID_COLUMNS = 3
private const val HOME_PERSONAL_ORBIT_PAGE_SIZE = HOME_PERSONAL_ORBIT_GRID_COLUMNS * HOME_PERSONAL_ORBIT_GRID_COLUMNS
private const val HOME_PERSONAL_ORBIT_PAGE_COUNT = 3
internal const val HOME_PERSONAL_ORBIT_MAX_TRACKS = HOME_PERSONAL_ORBIT_PAGE_SIZE * HOME_PERSONAL_ORBIT_PAGE_COUNT

internal fun homePersonalOrbitPages(
    tracks: List<Track>,
    limit: Int = HOME_PERSONAL_ORBIT_MAX_TRACKS
): List<List<List<Track>>> {
    val distinct = VyoraPersonalOrbit.distinctWorks(
        VyoraPersonalOrbit.distinctRecordings(tracks)
    ).take(limit.coerceAtLeast(0))
    val available = distinct.size.coerceAtMost(HOME_PERSONAL_ORBIT_MAX_TRACKS)
    val visibleCount = if (available <= HOME_PERSONAL_ORBIT_PAGE_SIZE) available else available - available % HOME_PERSONAL_ORBIT_PAGE_SIZE
    return distinct
        .take(visibleCount)
        .chunked(HOME_PERSONAL_ORBIT_PAGE_SIZE)
        .map { page -> page.chunked(HOME_PERSONAL_ORBIT_GRID_COLUMNS) }
}

internal fun homePersonalOrbitFilledTracks(
    tracks: List<Track>,
    recommendations: List<Track>,
    excludedTracks: List<Track>
): List<Track> {
    if (tracks.isEmpty()) return emptyList()
    val blocked = VyoraPersonalOrbit.distinctWorks(
        VyoraPersonalOrbit.distinctRecordings(excludedTracks)
    )
    val candidates = tracks + recommendations.filter(VyoraPersonalOrbit::isReliableMusicCandidate)
    return VyoraPersonalOrbit.distinctWorks(
        VyoraPersonalOrbit.distinctRecordings(blocked + candidates)
    ).drop(blocked.size).take(HOME_PERSONAL_ORBIT_MAX_TRACKS)
}

internal fun homePersonalOrbitInitial(userName: String): String? {
    val trimmed = userName.trim()
    if (trimmed.isEmpty()) return null
    return trimmed.substring(0, trimmed.offsetByCodePoints(0, 1)).uppercase(Locale.getDefault())
}
