package com.zenoscripter.vyora.data.network

import com.zenoscripter.vyora.domain.VyoraDnsMode
import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraProxyMode
import java.net.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VyoraNetworkConfigurationTest {

    @Before
    @After
    fun resetConfiguration() {
        VyoraNetworkConfiguration.apply(VyoraNetworkSettings(), "")
    }

    @Test
    fun dnsHolderMaintainsCoherentGenerationAcrossFastPath() {
        val initialGeneration = VyoraNetworkConfiguration.generation
        val dns1 = VyoraNetworkConfiguration.dns()
        assertNotNull(dns1)

        val settings = VyoraNetworkSettings(
            dnsMode = VyoraDnsMode.Cloudflare
        )
        VyoraNetworkConfiguration.apply(settings, "")

        val newGeneration = VyoraNetworkConfiguration.generation
        assertTrue(newGeneration > initialGeneration)

        val dns2 = VyoraNetworkConfiguration.dns()
        assertNotNull(dns2)
        assertEquals(dns2, VyoraNetworkConfiguration.dns())
    }

    @Test
    fun concurrentDnsReadsAndConfigurationUpdatesDoNotProduceTornGenerations() {
        val threads = 4
        val iterations = 200
        val executor = Executors.newFixedThreadPool(threads + 1)
        val failureOccurred = AtomicBoolean(false)
        val startLatch = CountDownLatch(1)
        val doneLatch = CountDownLatch(threads + 1)

        for (i in 0 until threads) {
            executor.execute {
                try {
                    startLatch.await()
                    repeat(iterations) {
                        assertNotNull(VyoraNetworkConfiguration.dns())
                    }
                } catch (t: Throwable) {
                    failureOccurred.set(true)
                } finally {
                    doneLatch.countDown()
                }
            }
        }

        executor.execute {
            try {
                startLatch.await()
                for (j in 0 until iterations) {
                    val mode = if (j % 2 == 0) VyoraDnsMode.Google else VyoraDnsMode.System
                    VyoraNetworkConfiguration.apply(VyoraNetworkSettings(dnsMode = mode), "")
                }
            } catch (t: Throwable) {
                failureOccurred.set(true)
            } finally {
                doneLatch.countDown()
            }
        }

        startLatch.countDown()
        assertTrue(doneLatch.await(10, TimeUnit.SECONDS))
        assertFalse(failureOccurred.get())
        executor.shutdown()
    }

    @Test
    fun buildDnsUsesCandidateProxyPassword() {
        val settings = VyoraNetworkSettings(
            dnsMode = VyoraDnsMode.Cloudflare,
            proxyMode = VyoraProxyMode.Http,
            proxyHost = "127.0.0.1",
            proxyPort = 8080,
            proxyUsername = "testuser",
            proxyAuthenticationEnabled = true
        )

        val dns = VyoraNetworkConfiguration.buildDns(settings, "candidatePassword123")
        assertNotNull(dns)
        assertFalse(VyoraNetworkConfiguration.hasProxyPassword())
    }

    @Test
    fun proxyAuthenticatorEnforcesBasicAuthAndValidation() {
        val settings = VyoraNetworkSettings(
            proxyMode = VyoraProxyMode.Http,
            proxyHost = "127.0.0.1",
            proxyPort = 8080,
            proxyUsername = "myuser",
            proxyAuthenticationEnabled = true
        )
        val authenticator = VyoraNetworkConfiguration.proxyAuthenticatorFor(settings, "mypassword")
        assertNotNull(authenticator)

        val unauthenticatedSettings = settings.copy(proxyAuthenticationEnabled = false)
        assertNull(VyoraNetworkConfiguration.proxyAuthenticatorFor(unauthenticatedSettings, "mypassword"))

        val emptyPasswordSettings = settings.copy(proxyAuthenticationEnabled = true)
        assertNull(VyoraNetworkConfiguration.proxyAuthenticatorFor(emptyPasswordSettings, ""))
    }
}
