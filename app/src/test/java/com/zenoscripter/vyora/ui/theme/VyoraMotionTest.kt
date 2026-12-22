package com.zenoscripter.vyora.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraMotionTest {

    private val tokens = listOf(
        VyoraMotion.press,
        VyoraMotion.release,
        VyoraMotion.expand,
        VyoraMotion.collapse,
        VyoraMotion.playerExpand,
        VyoraMotion.playerCollapse,
        VyoraMotion.settle,
        VyoraMotion.snappy,
        VyoraMotion.expressive,
        VyoraMotion.reorder,
        VyoraMotion.spatial,
        VyoraMotion.gesture,
        VyoraMotion.feedback
    )

    @Test
    fun `spring tokens are deterministic and physically sane`() {
        tokens.forEach { token ->
            assertTrue("$token damping", token.dampingRatio in 0.5f..1f)
            assertTrue("$token stiffness", token.stiffness in 200f..1_500f)
            val first = token.spec<Float>()
            val second = token.spec<Float>()
            assertEquals(first, second)
            assertEquals(token.dampingRatio, first.dampingRatio, 0f)
            assertEquals(token.stiffness, first.stiffness, 0f)
        }
    }

    @Test
    fun `only feedback springs are allowed to bounce noticeably`() {
        val bouncy = tokens.filter { it.dampingRatio < 0.7f }
        assertEquals(setOf(VyoraMotion.release, VyoraMotion.expressive, VyoraMotion.feedback), bouncy.toSet())
        assertTrue(VyoraMotion.gesture.dampingRatio >= 0.9f)
        assertTrue(VyoraMotion.spatial.dampingRatio > VyoraMotion.expand.dampingRatio)
        assertTrue(VyoraMotion.settle.dampingRatio >= 0.9f)
        assertTrue(VyoraMotion.collapse.dampingRatio > VyoraMotion.expand.dampingRatio)
    }

    @Test
    fun `player morph springs are quick and settle without bounce`() {
        assertEquals(1f, VyoraMotion.playerExpand.dampingRatio, 0f)
        assertEquals(240f, VyoraMotion.playerExpand.stiffness, 0f)
        assertEquals(VyoraMotion.playerExpand.dampingRatio, VyoraMotion.playerCollapse.dampingRatio, 0f)
        assertEquals(VyoraMotion.playerExpand.stiffness, VyoraMotion.playerCollapse.stiffness, 0f)
        assertEquals(VyoraMotion.playerExpand.spec<Float>(), VyoraPlayerDesign.expandSpring<Float>())
        assertEquals(VyoraMotion.playerCollapse.spec<Float>(), VyoraPlayerDesign.collapseSpring<Float>())
    }

    @Test
    fun `durations are ordered and short enough for a music app`() {
        val durations = with(VyoraMotion.Durations) { listOf(Instant, Quick, Short, Medium, Long, Palette) }
        assertEquals(durations.sorted(), durations)
        assertTrue(durations.all { it in 1..700 })
    }

    @Test
    fun `reduced motion snaps every spec`() {
        assertTrue(VyoraMotion.spec(false, VyoraMotion.crossfade<Float>()) is SnapSpec)
        assertTrue(VyoraMotion.physics<Float>(false, VyoraMotion.press) is SnapSpec)
        assertTrue(VyoraMotion.physics<Float>(true, VyoraMotion.press) is SpringSpec)
        assertTrue(VyoraMotion.spec(true, VyoraMotion.crossfade<Float>()) is TweenSpec)
        assertSame(EnterTransition.None, VyoraMotion.overlayEnter(false))
        assertSame(ExitTransition.None, VyoraMotion.overlayExit(false))
        assertSame(EnterTransition.None, VyoraMotion.sheetEnter(false))
        assertSame(ExitTransition.None, VyoraMotion.sheetExit(false))
        assertNotEquals(EnterTransition.None, VyoraMotion.overlayEnter(true))
        val reduced = VyoraMotion.contentSwap(false)
        assertSame(EnterTransition.None, reduced.targetContentEnter)
        assertSame(ExitTransition.None, reduced.initialContentExit)
    }

    @Test
    fun `time based specs keep their duration contract`() {
        assertEquals(VyoraMotion.Durations.Medium, VyoraMotion.crossfade<Float>().durationMillis)
        assertEquals(VyoraMotion.Durations.Long, VyoraMotion.artwork<Float>().durationMillis)
        assertEquals(VyoraMotion.Durations.Palette, VyoraMotion.palette<Float>().durationMillis)
        assertEquals(VyoraMotion.Durations.Short, VyoraMotion.fade<Float>().durationMillis)
        assertEquals(0, VyoraMotion.fade<Float>().delay)
    }

    @Test
    fun `player design delegates to the shared motion language without changing values`() {
        assertEquals(0.64f, VyoraPlayerDesign.ExpressiveDamping, 0f)
        assertEquals(460f, VyoraPlayerDesign.ExpressiveStiffness, 0f)
        assertEquals(0.90f, VyoraPlayerDesign.SmoothDamping, 0f)
        assertEquals(540f, VyoraPlayerDesign.SmoothStiffness, 0f)
        assertEquals(0.58f, VyoraPlayerDesign.PressDamping, 0f)
        assertEquals(760f, VyoraPlayerDesign.PressStiffness, 0f)
        assertEquals(650, VyoraPlayerDesign.PaletteMillis)
        assertEquals(VyoraMotion.expressive.spec<Float>(), VyoraPlayerDesign.expressiveSpring<Float>())
        assertEquals(VyoraMotion.settle.spec<Float>(), VyoraPlayerDesign.smoothSpring<Float>())
        assertEquals(VyoraMotion.release.spec<Float>(), VyoraPlayerDesign.pressSpring<Float>())
        assertEquals(320, VyoraPlayerDesign.emphasizedTween<Float>().durationMillis)
        assertEquals(220, VyoraPlayerDesign.standardTween<Float>().durationMillis)
        assertTrue(VyoraPlayerDesign.motion(false, VyoraPlayerDesign.paletteTween<Float>()) is SnapSpec)
    }

    @Test
    fun `press scales come from one place`() {
        assertEquals(VyoraMotion.Scale.Row, VyoraPressScale.Row, 0f)
        assertEquals(VyoraMotion.Scale.Tile, VyoraPressScale.Tile, 0f)
        assertEquals(VyoraMotion.Scale.Surface, VyoraPressScale.Surface, 0f)
        assertEquals(VyoraMotion.Scale.Control, VyoraPressScale.Control, 0f)
        listOf(VyoraPressScale.Row, VyoraPressScale.Tile, VyoraPressScale.Surface, VyoraPressScale.Control).forEach {
            assertTrue(it in 0.9f..1f)
        }
    }
}
