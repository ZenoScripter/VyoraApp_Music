package com.zenoscripter.vyora.domain

import java.net.URI

enum class VyoraDnsMode(val id: String) {
    System("system"),
    Cloudflare("cloudflare"),
    Google("google"),
    AdGuard("adguard"),
    Quad9("quad9"),
    Custom("custom");

    companion object {
        fun fromId(value: String?): VyoraDnsMode =
            entries.firstOrNull { it.id.equals(value?.trim(), ignoreCase = true) } ?: System
    }
}

enum class VyoraProxyMode(val id: String) {
    Disabled("disabled"),
    Http("http"),
    Socks("socks");

    companion object {
        fun fromId(value: String?): VyoraProxyMode =
            entries.firstOrNull { it.id.equals(value?.trim(), ignoreCase = true) } ?: Disabled
    }
}

data class VyoraNetworkSettings(
    val dnsMode: VyoraDnsMode = VyoraDnsMode.System,
    val customDohUrl: String = "",
    val proxyMode: VyoraProxyMode = VyoraProxyMode.Disabled,
    val proxyHost: String = "",
    val proxyPort: Int = DEFAULT_PROXY_PORT,
    val proxyUsername: String = "",
    val proxyAuthenticationEnabled: Boolean = false,
    val bypassProxyForStreams: Boolean = true,
    val byeDpiEnabled: Boolean = false,
    val youtubeRegionProfileEnabled: Boolean = false
) {
    val usesProxy: Boolean get() = proxyMode != VyoraProxyMode.Disabled

    fun normalized(): VyoraNetworkSettings = copy(
        customDohUrl = customDohUrl.trim().take(MAX_URL_LENGTH),
        proxyHost = proxyHost.trim().take(MAX_HOST_LENGTH),
        proxyUsername = proxyUsername.trim().take(MAX_CREDENTIAL_LENGTH)
    )

    companion object {
        const val MIN_PORT = 1
        const val MAX_PORT = 65_535
        const val DEFAULT_PROXY_PORT = 8080
        const val MAX_HOST_LENGTH = 253
        const val MAX_URL_LENGTH = 512
        const val MAX_CREDENTIAL_LENGTH = 256
    }
}

enum class VyoraNetworkSettingsError {
    ProxyHostMissing,
    ProxyHostInvalid,
    ProxyPortOutOfRange,
    ProxyUsernameMissing,
    ProxyPasswordMissing,
    CustomDohUrlMissing,
    CustomDohUrlNotHttps,
    CustomDohUrlInvalid
}

object VyoraNetworkSettingsValidator {
    private val HOST_LABEL_PATTERN = Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$")
    private val IPV4_PATTERN = Regex("^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}$")

    fun validate(settings: VyoraNetworkSettings, hasProxyPassword: Boolean): List<VyoraNetworkSettingsError> {
        val errors = mutableListOf<VyoraNetworkSettingsError>()
        if (settings.dnsMode == VyoraDnsMode.Custom) {
            errors += validateCustomDohUrl(settings.customDohUrl)
        }
        if (settings.usesProxy) {
            val host = settings.proxyHost.trim()
            when {
                host.isBlank() -> errors += VyoraNetworkSettingsError.ProxyHostMissing
                host.length > VyoraNetworkSettings.MAX_HOST_LENGTH || !isValidProxyHost(host) ->
                    errors += VyoraNetworkSettingsError.ProxyHostInvalid
            }
            if (settings.proxyPort !in VyoraNetworkSettings.MIN_PORT..VyoraNetworkSettings.MAX_PORT) {
                errors += VyoraNetworkSettingsError.ProxyPortOutOfRange
            }
            if (settings.proxyAuthenticationEnabled) {
                val username = settings.proxyUsername.trim()
                if (username.isBlank() || username.length > VyoraNetworkSettings.MAX_CREDENTIAL_LENGTH) {
                    errors += VyoraNetworkSettingsError.ProxyUsernameMissing
                }
                if (!hasProxyPassword) errors += VyoraNetworkSettingsError.ProxyPasswordMissing
            }
        }
        return errors
    }

    fun validateCustomDohUrl(value: String): List<VyoraNetworkSettingsError> {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return listOf(VyoraNetworkSettingsError.CustomDohUrlMissing)
        if (trimmed.length > VyoraNetworkSettings.MAX_URL_LENGTH) {
            return listOf(VyoraNetworkSettingsError.CustomDohUrlInvalid)
        }
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return listOf(VyoraNetworkSettingsError.CustomDohUrlNotHttps)
        }
        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return listOf(VyoraNetworkSettingsError.CustomDohUrlInvalid)
        val host = uri.host?.trim().orEmpty()
        if (host.isBlank() || uri.userInfo != null || uri.fragment != null) {
            return listOf(VyoraNetworkSettingsError.CustomDohUrlInvalid)
        }
        if (uri.port != -1 && uri.port !in VyoraNetworkSettings.MIN_PORT..VyoraNetworkSettings.MAX_PORT) {
            return listOf(VyoraNetworkSettingsError.CustomDohUrlInvalid)
        }
        return emptyList()
    }

    private fun isValidProxyHost(value: String): Boolean {
        if (IPV4_PATTERN.matches(value)) {
            return value.split('.').all { it.toIntOrNull() in 0..255 }
        }
        if (value.contains(':')) {
            val literal = value.removePrefix("[").removeSuffix("]")
            if (literal == value && (value.startsWith('[') || value.endsWith(']'))) return false
            if (!literal.contains(':') || literal.any {
                    !it.isDigit() && it !in 'a'..'f' && it !in 'A'..'F' && it != ':'
                }
            ) return false
            return runCatching { URI("http://[$literal]/").host != null }.getOrDefault(false)
        }
        if (value.length > VyoraNetworkSettings.MAX_HOST_LENGTH) return false
        return value.split('.').all { HOST_LABEL_PATTERN.matches(it) }
    }
}

enum class VyoraNetworkTestOutcome {
    Success,
    InvalidConfiguration,
    DnsResolutionFailed,
    ProxyAuthenticationFailed,
    Timeout,
    ConnectionRefused,
    TlsFailure,
    UnknownError
}
