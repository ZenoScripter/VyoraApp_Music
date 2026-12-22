package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.data.FollowedArtistsStore
import com.zenoscripter.vyora.data.ListeningPulseStore
import com.zenoscripter.vyora.domain.HomeSection
import com.zenoscripter.vyora.domain.VyoraPersonalOrbit
import com.zenoscripter.vyora.domain.MixLabCandidate
import com.zenoscripter.vyora.domain.SimilarSongsSelector
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.domain.listenEventMixKey
import com.zenoscripter.vyora.domain.mixTrackKey

object MixLabCandidateSource {

    private const val HistoryWindowDays = 180
    private const val SimilarSeedLimit = 6
    private const val PoolBudget = 300

    suspend fun assemble(
        favorites: List<Track>,
        homeSections: List<HomeSection>,
        charts: List<Track>,
        followedArtistsStore: FollowedArtistsStore,
        listeningPulseStore: ListeningPulseStore
    ): List<MixLabCandidate> {
        val listens = runCatching { listeningPulseStore.eventsWindow(HistoryWindowDays) }.getOrDefault(emptyList())
        val playCounts = HashMap<String, Int>()
        val listenedMsByTrack = HashMap<String, Long>()
        val lastPlayedByTrack = HashMap<String, Long>()
        for (event in listens) {
            val key = listenEventMixKey(event)
            if (key.isEmpty()) continue
            playCounts[key] = (playCounts[key] ?: 0) + 1
            listenedMsByTrack[key] = (listenedMsByTrack[key] ?: 0L) + event.listenedMs.coerceAtLeast(0L)
            val previous = lastPlayedByTrack[key] ?: 0L
            if (event.startedAt > previous) lastPlayedByTrack[key] = event.startedAt
        }

        val favoriteIdentities = favorites.map(VyoraPersonalOrbit::identityKey).toSet()
        val followedArtists = runCatching { followedArtistsStore.load() }.getOrDefault(emptyList())
        val followedKeys = followedArtists
            .flatMap { listOf(it.key, it.name) }
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

        val basePool = LinkedHashMap<String, Track>()
        fun offer(track: Track) {
            if (!VyoraPersonalOrbit.isReliableMusicCandidate(track)) return
            val identity = VyoraPersonalOrbit.identityKey(track)
            if (identity.isEmpty() || identity in basePool) return
            if (basePool.size >= PoolBudget) return
            basePool[identity] = track
        }

        favorites.forEach(::offer)
        homeSections.forEach { section -> section.tracks.forEach(::offer) }
        charts.forEach(::offer)

        val historySeeds = runCatching {
            listeningPulseStore.mostPlayedTracks(days = HistoryWindowDays, limit = SimilarSeedLimit)
        }.getOrDefault(emptyList())
        val seedTracks = (favorites.take(SimilarSeedLimit) + historySeeds)
            .distinctBy(VyoraPersonalOrbit::identityKey)
            .take(SimilarSeedLimit)

        val similarSeedIdentities = HashSet<String>()
        val candidatePoolForSimilar = basePool.values.toList()
        seedTracks.forEach { seed ->
            SimilarSongsSelector.select(
                candidates = candidatePoolForSimilar,
                seed = seed,
                excludedIdentities = emptySet(),
                limit = SimilarSongsSelector.POOL_SIZE
            ).forEach { related ->
                offer(related)
                similarSeedIdentities += VyoraPersonalOrbit.identityKey(related)
            }
        }

        return basePool.values.map { track ->
            val historyKey = mixTrackKey(track)
            val artistKey = VyoraPersonalOrbit.artistKeys(track).firstOrNull() ?: track.artist.trim().lowercase()
            MixLabCandidate(
                track = track,
                playCount = playCounts[historyKey] ?: 0,
                listenedMs = listenedMsByTrack[historyKey] ?: 0L,
                lastPlayedAt = lastPlayedByTrack[historyKey] ?: 0L,
                isFavorite = VyoraPersonalOrbit.identityKey(track) in favoriteIdentities,
                isFollowedArtist = artistKey.isNotEmpty() && artistKey in followedKeys,
                isSimilarSeed = VyoraPersonalOrbit.identityKey(track) in similarSeedIdentities
            )
        }
    }
}
