package com.zenoscripter.vyora.nexus.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraRouteEngineTest {
    @Test
    fun fasterReliableRouteMovesFirst() {
        var now = 1_000L
        val engine = VyoraRouteEngine { now }
        val slow = VyoraRoute("slow", "example.com", VyoraTransport.OKHTTP, VyoraAddressFamily.IPV4, 0)
        val fast = VyoraRoute("fast", "example.com", VyoraTransport.OKHTTP, VyoraAddressFamily.IPV6, 1)

        repeat(4) { engine.recordSuccess(slow, 800L) }
        repeat(4) { engine.recordSuccess(fast, 120L) }

        assertEquals(fast, engine.order(listOf(slow, fast)).first())
    }

    @Test
    fun rateLimitedRouteIsBlockedWithoutAffectingOthers() {
        var now = 10_000L
        val engine = VyoraRouteEngine { now }
        val blocked = VyoraRoute("blocked", "example.com")
        val healthy = VyoraRoute("healthy", "example.com", priority = 1)

        engine.recordFailure(blocked, VyoraRouteFailure.RATE_LIMIT)

        assertEquals(listOf(healthy), engine.order(listOf(blocked, healthy)))
        now += 11L * 60L * 1_000L
        assertTrue(blocked in engine.order(listOf(blocked, healthy)))
    }

    @Test
    fun recoveredDenialDoesNotGloballyBlockRoute() {
        val engine = VyoraRouteEngine { 5_000L }
        val denied = VyoraRoute("denied", "example.com")
        val fallback = VyoraRoute("fallback", "example.com", priority = 1)

        repeat(5) {
            engine.recordFailure(denied, VyoraRouteFailure.ACCESS_DENIED, recoveredByFallback = true)
            engine.recordSuccess(fallback, 100L)
        }

        assertTrue(denied in engine.order(listOf(denied, fallback)))
        assertEquals(fallback, engine.order(listOf(denied, fallback)).first())
    }

    @Test
    fun staleSuccessDoesNotEraseActiveRateLimitBlock() {
        val engine = VyoraRouteEngine { 10_000L }
        val route = VyoraRoute("route", "example.com")
        engine.recordFailure(route, VyoraRouteFailure.RATE_LIMIT)
        engine.recordSuccess(route, 100L)
        assertTrue(engine.order(listOf(route)).isEmpty())
    }

    @Test
    fun networkResetClearsTemporaryBlocks() {
        val engine = VyoraRouteEngine { 1_000L }
        val route = VyoraRoute("route", "example.com")
        engine.recordFailure(route, VyoraRouteFailure.RATE_LIMIT)
        assertTrue(engine.order(listOf(route)).isEmpty())
        engine.resetVolatileState()
        assertEquals(listOf(route), engine.order(listOf(route)))
    }
}
