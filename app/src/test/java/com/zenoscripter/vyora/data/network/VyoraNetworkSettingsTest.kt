package com.zenoscripter.vyora.data.network

import com.zenoscripter.vyora.domain.VyoraDnsMode
import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsError
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsValidator
import com.zenoscripter.vyora.domain.VyoraProxyMode
import java.net.Proxy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraNetworkSettingsTest {

    @Test
    fun defaultsUseSystemDnsAndNoProxy() {
        val settings = VyoraNetworkSettings()

        assertTrue(VyoraNetworkSettingsValidator.validate(settings, false).isEmpty())
        assertNull(VyoraDnsCatalog.endpointFor(settings))
        assertNull(VyoraNetworkConfiguration.proxyFor(settings))
    }

    @Test
    fun normalizationTrimsTextWithoutHidingInvalidPorts() {
        val normalized = VyoraNetworkSettings(
            proxyMode = VyoraProxyMode.Http,
            proxyHost = "  proxy.example.com  ",
            proxyPort = 0,
            proxyUsername = "  user  "
        ).normalized()

        assertEquals("proxy.example.com", normalized.proxyHost)
        assertEquals("user", normalized.proxyUsername)
        assertEquals(0, normalized.proxyPort)
        assertTrue(
            VyoraNetworkSettingsValidator.validate(normalized, false)
                .contains(VyoraNetworkSettingsError.ProxyPortOutOfRange)
        )
    }

    @Test
    fun malformedProxyHostsAreRejected() {
        listOf(
            "https://proxy.example",
            "example..com",
            "-proxy.example",
            "bad_name",
            "proxy/path",
            "::::",
            "a".repeat(VyoraNetworkSettings.MAX_HOST_LENGTH + 1)
        ).forEach { host ->
            val errors = VyoraNetworkSettingsValidator.validate(
                VyoraNetworkSettings(proxyMode = VyoraProxyMode.Http, proxyHost = host),
                false
            )
            assertTrue("Expected invalid host: $host", errors.contains(VyoraNetworkSettingsError.ProxyHostInvalid))
        }
    }

    @Test
    fun proxyCredentialsAreRequiredOnlyWhenAuthenticationIsEnabled() {
        val settings = VyoraNetworkSettings(
            proxyMode = VyoraProxyMode.Socks,
            proxyHost = "proxy.example.com",
            proxyPort = 1080,
            proxyAuthenticationEnabled = true
        )

        val errors = VyoraNetworkSettingsValidator.validate(settings, false)
        assertTrue(errors.contains(VyoraNetworkSettingsError.ProxyUsernameMissing))
        assertTrue(errors.contains(VyoraNetworkSettingsError.ProxyPasswordMissing))
        assertTrue(
            VyoraNetworkSettingsValidator.validate(settings.copy(proxyAuthenticationEnabled = false), false).isEmpty()
        )
    }

    @Test
    fun customDohRequiresAValidHttpsUrlWithoutUserInfoOrFragment() {
        assertTrue(VyoraNetworkSettingsValidator.validateCustomDohUrl("https://dns.example/dns-query").isEmpty())
        assertEquals(
            listOf(VyoraNetworkSettingsError.CustomDohUrlNotHttps),
            VyoraNetworkSettingsValidator.validateCustomDohUrl("http://dns.example/dns-query")
        )
        listOf(
            "https://user:pass@dns.example/dns-query",
            "https:///dns-query",
            "https://dns.example/dns-query#fragment"
        ).forEach { value ->
            assertEquals(
                listOf(VyoraNetworkSettingsError.CustomDohUrlInvalid),
                VyoraNetworkSettingsValidator.validateCustomDohUrl(value)
            )
        }
    }

    @Test
    fun httpAndSocksProxyTypesAreCreatedWithoutResolvingTheHost() {
        val http = VyoraNetworkConfiguration.proxyFor(
            VyoraNetworkSettings(proxyMode = VyoraProxyMode.Http, proxyHost = "proxy.example.com", proxyPort = 8080)
        )
        val socks = VyoraNetworkConfiguration.proxyFor(
            VyoraNetworkSettings(proxyMode = VyoraProxyMode.Socks, proxyHost = "proxy.example.com", proxyPort = 1080)
        )

        assertNotNull(http)
        assertNotNull(socks)
        assertEquals(Proxy.Type.HTTP, http?.type())
        assertEquals(Proxy.Type.SOCKS, socks?.type())
    }

    @Test
    fun dnsCatalogContainsEveryPreset() {
        val modes = listOf(
            VyoraDnsMode.Cloudflare,
            VyoraDnsMode.Google,
            VyoraDnsMode.AdGuard,
            VyoraDnsMode.Quad9
        )

        modes.forEach { mode ->
            val endpoint = VyoraDnsCatalog.endpointFor(VyoraNetworkSettings(dnsMode = mode))
            assertNotNull(endpoint)
            assertTrue(endpoint!!.url.startsWith("https://"))
            assertTrue(endpoint.bootstrapAddresses.isNotEmpty())
        }
    }
}
