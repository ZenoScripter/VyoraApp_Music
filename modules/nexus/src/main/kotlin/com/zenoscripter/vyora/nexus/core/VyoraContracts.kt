package com.zenoscripter.vyora.nexus.core

data class VyoraRequestContext(
    val languageCode: String = "en",
    val countryCode: String = "US",
    val offlineAllowed: Boolean = true,
    val deadlineMs: Long = 30_000L,
    val attributes: Map<String, String> = emptyMap()
)

fun interface VyoraCatalogGateway<Q, R> {
    suspend fun execute(query: Q, context: VyoraRequestContext): VyoraResult<R>
}

fun interface VyoraStreamResolver<I, O> {
    suspend fun resolve(input: I, context: VyoraRequestContext): VyoraResult<O>
}

fun interface VyoraLyricsGateway<I, O> {
    suspend fun load(input: I, context: VyoraRequestContext): VyoraResult<O>
}

interface VyoraQueueStore<T> {
    suspend fun load(): VyoraResult<List<T>>
    suspend fun save(items: List<T>): VyoraResult<Unit>
}

fun interface VyoraRecommendationEngine<T, C> {
    suspend fun rank(candidates: List<T>, context: C): VyoraResult<List<T>>
}

fun interface VyoraPlaybackHistoryStore<E> {
    suspend fun append(event: E): VyoraResult<Unit>
}

interface VyoraPlaybackPort<T> {
    suspend fun prepare(item: T): VyoraResult<Unit>
    suspend fun play(): VyoraResult<Unit>
    suspend fun pause(): VyoraResult<Unit>
    suspend fun seekTo(positionMs: Long): VyoraResult<Unit>
    suspend fun stop(): VyoraResult<Unit>
}
