package com.zenoscripter.vyora.ui.theme

import com.zenoscripter.vyora.domain.VyoraVisualPerformance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraVisualPerformanceTest {

    @Test
    fun fullKeepsEveryEffectEvenOnConstrainedDevices() {
        val capabilities = resolveVisualCapabilities(
            selected = VyoraVisualPerformance.Full,
            animationsEnabled = true,
            lowRamDevice = true,
            powerSaveMode = true
        )
        assertEquals(VyoraVisualCapabilities.Full, capabilities)
    }

    @Test
    fun compositionDefaultMatchesFull() {
        assertEquals(
            VyoraVisualCapabilities.Full,
            resolveVisualCapabilities(VyoraVisualPerformance.Full, true, false, false)
        )
    }

    @Test
    fun smoothDropsDecorativeCostButNeverDependsOnDeviceSignals() {
        listOf(false, true).forEach { lowRam ->
            listOf(false, true).forEach { powerSave ->
                val capabilities = resolveVisualCapabilities(VyoraVisualPerformance.Smooth, true, lowRam, powerSave)
                assertFalse(capabilities.decorativeMotion)
                assertFalse(capabilities.depthTransitions)
                assertFalse(capabilities.microMotion)
                assertFalse(capabilities.heavyBlur)
            }
        }
    }

    @Test
    fun autoResolvesFromStableDeviceSignalsOnly() {
        assertEquals(
            VyoraVisualPerformance.Full,
            resolveVisualPerformance(VyoraVisualPerformance.Auto, lowRamDevice = false, powerSaveMode = false)
        )
        assertEquals(
            VyoraVisualPerformance.Smooth,
            resolveVisualPerformance(VyoraVisualPerformance.Auto, lowRamDevice = true, powerSaveMode = false)
        )
        assertEquals(
            VyoraVisualPerformance.Smooth,
            resolveVisualPerformance(VyoraVisualPerformance.Auto, lowRamDevice = false, powerSaveMode = true)
        )
    }

    @Test
    fun autoIsDeterministicForTheSameSignals() {
        val first = resolveVisualCapabilities(VyoraVisualPerformance.Auto, true, false, true)
        repeat(20) {
            assertEquals(first, resolveVisualCapabilities(VyoraVisualPerformance.Auto, true, false, true))
        }
    }

    @Test
    fun reducedMotionTurnsOffMotionButKeepsFullMaterial() {
        val capabilities = resolveVisualCapabilities(VyoraVisualPerformance.Full, false, false, false)
        assertFalse(capabilities.decorativeMotion)
        assertFalse(capabilities.depthTransitions)
        assertFalse(capabilities.microMotion)
        assertTrue(capabilities.heavyBlur)
    }
}
