package com.zenoscripter.vyora.data.network

import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsValidator
import com.zenoscripter.vyora.domain.VyoraNetworkTestOutcome
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.Proxy
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

object VyoraNetworkTester {
    private const val PROBE_URL = "https://www.youtube.com/generate_204"
    private const val PROBE_TIMEOUT_SECONDS = 10L
    private const val PROXY_AUTH_REQUIRED = 407

    suspend fun test(
        settings: VyoraNetworkSettings,
        proxyPassword: String
    ): VyoraNetworkTestOutcome = withContext(Dispatchers.IO) {
        if (VyoraNetworkSettingsValidator.validate(settings, proxyPassword.isNotEmpty()).isNotEmpty()) {
            return@withContext VyoraNetworkTestOutcome.InvalidConfiguration
        }
        val normalized = settings.normalized()
        val client = OkHttpClient.Builder()
            .connectTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .dns(VyoraNetworkConfiguration.buildDns(normalized, proxyPassword))
            .apply {
                val configuredProxy = VyoraNetworkConfiguration.proxyFor(normalized)
                if (configuredProxy != null) {
                    proxy(configuredProxy)
                    VyoraNetworkConfiguration.proxyAuthenticatorFor(normalized, proxyPassword)
                        ?.let(::proxyAuthenticator)
                } else {
                    proxy(Proxy.NO_PROXY)
                }
            }
            .build()
        try {
            val request = Request.Builder().url(PROBE_URL).head().build()
            client.newCall(request).execute().use { response ->
                when {
                    response.code == PROXY_AUTH_REQUIRED -> VyoraNetworkTestOutcome.ProxyAuthenticationFailed
                    response.isSuccessful || response.isRedirect -> VyoraNetworkTestOutcome.Success
                    else -> VyoraNetworkTestOutcome.UnknownError
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            classify(error)
        } finally {
            runCatching { client.connectionPool.evictAll() }
            runCatching { client.dispatcher.executorService.shutdown() }
        }
    }

    internal fun classify(error: Throwable): VyoraNetworkTestOutcome {
        var current: Throwable? = error
        var depth = 0
        while (current != null && depth < MAX_CAUSE_DEPTH) {
            when (current) {
                is UnknownHostException -> return VyoraNetworkTestOutcome.DnsResolutionFailed
                is SSLException -> return VyoraNetworkTestOutcome.TlsFailure
                is SocketTimeoutException -> return VyoraNetworkTestOutcome.Timeout
                is ConnectException,
                is NoRouteToHostException -> return VyoraNetworkTestOutcome.ConnectionRefused
                is InterruptedIOException -> return VyoraNetworkTestOutcome.Timeout
            }
            if (isProxyAuthenticationFailure(current)) return VyoraNetworkTestOutcome.ProxyAuthenticationFailed
            val next = current.cause
            current = if (next === current) null else next
            depth++
        }
        return VyoraNetworkTestOutcome.UnknownError
    }

    private fun isProxyAuthenticationFailure(error: Throwable): Boolean {
        val message = error.message ?: return false
        return message.contains("Failed to authenticate with proxy", ignoreCase = true)
    }

    private const val MAX_CAUSE_DEPTH = 8
}
