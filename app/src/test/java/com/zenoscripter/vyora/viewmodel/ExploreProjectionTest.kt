package com.zenoscripter.vyora.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreProjectionTest {
    @Test
    fun samplesRuntimeStateChangesProjection() {
        val baseline = exploreProjection(VyoraUiState())

        assertFalse(baseline.isResolving)
        assertFalse(baseline.isVideoMode)
        assertFalse(baseline.isFreshCurrentsLoading)
        assertFalse(baseline.isSamplesLoading)
        assertFalse(baseline.samplesLoadFailed)

        assertTrue(exploreProjection(VyoraUiState(isResolving = true)).isResolving)
        assertTrue(exploreProjection(VyoraUiState(isVideoMode = true)).isVideoMode)
        assertTrue(exploreProjection(VyoraUiState(isFreshCurrentsLoading = true)).isFreshCurrentsLoading)
        assertTrue(exploreProjection(VyoraUiState(isSamplesLoading = true)).isSamplesLoading)
        assertTrue(exploreProjection(VyoraUiState(samplesLoadFailed = true)).samplesLoadFailed)
    }

    @Test
    fun mixRuntimeStateChangesProjectionImmediately() {
        val baseline = exploreProjection(VyoraUiState())
        val dragging = exploreProjection(VyoraUiState(mixFamiliarity = 0.82f))
        val loading = exploreProjection(VyoraUiState(mixLoading = true))
        val failed = exploreProjection(VyoraUiState(mixMessage = "mix-error"))

        assertEquals(0.5f, baseline.mixFamiliarity, 0.0001f)
        assertEquals(0.82f, dragging.mixFamiliarity, 0.0001f)
        assertTrue(loading.mixLoading)
        assertEquals("mix-error", failed.mixMessage)
    }
}
