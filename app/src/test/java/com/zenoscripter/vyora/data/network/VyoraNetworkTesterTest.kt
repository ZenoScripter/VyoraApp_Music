package com.zenoscripter.vyora.data.network

import com.zenoscripter.vyora.domain.VyoraNetworkTestOutcome
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraNetworkTesterTest {

    @Test
    fun classifiesDirectAndNestedNetworkFailures() {
        assertEquals(
            VyoraNetworkTestOutcome.DnsResolutionFailed,
            VyoraNetworkTester.classify(UnknownHostException("dns"))
        )
        assertEquals(
            VyoraNetworkTestOutcome.Timeout,
            VyoraNetworkTester.classify(IOException("outer", SocketTimeoutException("timeout")))
        )
        assertEquals(
            VyoraNetworkTestOutcome.Timeout,
            VyoraNetworkTester.classify(InterruptedIOException("interrupted"))
        )
        assertEquals(
            VyoraNetworkTestOutcome.ConnectionRefused,
            VyoraNetworkTester.classify(ConnectException("refused"))
        )
        assertEquals(
            VyoraNetworkTestOutcome.TlsFailure,
            VyoraNetworkTester.classify(SSLHandshakeException("tls"))
        )
        assertEquals(
            VyoraNetworkTestOutcome.ProxyAuthenticationFailed,
            VyoraNetworkTester.classify(IOException("Failed to authenticate with proxy"))
        )
        assertEquals(
            VyoraNetworkTestOutcome.UnknownError,
            VyoraNetworkTester.classify(IllegalStateException("other"))
        )
    }
}
