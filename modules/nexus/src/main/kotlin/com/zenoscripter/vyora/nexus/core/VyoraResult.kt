package com.zenoscripter.vyora.nexus.core

enum class VyoraDataSource {
    NETWORK,
    CACHE,
    FALLBACK,
    LOCAL
}

enum class VyoraFreshness {
    LIVE,
    FRESH,
    STALE
}

enum class VyoraFailureType {
    NETWORK,
    TIMEOUT,
    RATE_LIMITED,
    ACCESS_DENIED,
    NOT_FOUND,
    INVALID_DATA,
    CANCELLED,
    SECURITY,
    UNSUPPORTED,
    UNKNOWN
}

sealed interface VyoraResult<out T> {
    data class Success<T>(
        val value: T,
        val source: VyoraDataSource = VyoraDataSource.NETWORK,
        val freshness: VyoraFreshness = VyoraFreshness.LIVE,
        val metadata: Map<String, String> = emptyMap()
    ) : VyoraResult<T>

    data class Failure(
        val type: VyoraFailureType,
        val retryable: Boolean,
        val message: String = "",
        val cause: Throwable? = null,
        val metadata: Map<String, String> = emptyMap()
    ) : VyoraResult<Nothing>
}

inline fun <T, R> VyoraResult<T>.map(transform: (T) -> R): VyoraResult<R> = when (this) {
    is VyoraResult.Success -> VyoraResult.Success(
        value = transform(value),
        source = source,
        freshness = freshness,
        metadata = metadata
    )
    is VyoraResult.Failure -> this
}

inline fun <T, R> VyoraResult<T>.fold(
    onSuccess: (VyoraResult.Success<T>) -> R,
    onFailure: (VyoraResult.Failure) -> R
): R = when (this) {
    is VyoraResult.Success -> onSuccess(this)
    is VyoraResult.Failure -> onFailure(this)
}
