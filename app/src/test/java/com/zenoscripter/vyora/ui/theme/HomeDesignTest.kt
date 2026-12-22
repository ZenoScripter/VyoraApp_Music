package com.zenoscripter.vyora.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeDesignTest {
    @Test
    fun `header keeps a premium touch friendly scale`() {
        assertTrue(VyoraHomeDesign.SettingsControlHeight >= VyoraPlayerDesign.MinimumTouchTarget)
        assertTrue(VyoraHomeDesign.MoodChipHeight >= VyoraPlayerDesign.MinimumTouchTarget)
        assertTrue(VyoraHomeDesign.HeaderCorner < VyoraHomeDesign.SettingsControlHeight)
        assertTrue(VyoraHomeDesign.HeaderPadding.value > 0f)
    }

    @Test
    fun `home hierarchy keeps a clear editorial scale`() {
        assertTrue(VyoraHomeDesign.HeaderCorner <= VyoraPlayerDesign.CornerLg)
        assertTrue(VyoraHomeDesign.HeroCorner > VyoraHomeDesign.ShelfCorner)
        assertTrue(VyoraHomeDesign.HeroHeight.value >= 240f)
        assertTrue(VyoraHomeDesign.SectionGap > VyoraHomeDesign.SectionGapCompact)
        assertEquals(16f, VyoraHomeDesign.HorizontalInset.value, 0f)
    }

    @Test
    fun `sections separate more than a header separates from its content`() {
        assertTrue(VyoraHomeDesign.SectionStride > VyoraHomeDesign.SectionStrideCompact)
        assertTrue(VyoraHomeDesign.SectionStride > VyoraHomeDesign.SectionGap * 2f)
        assertTrue(VyoraHomeDesign.SectionStrideCompact > VyoraHomeDesign.SectionGapCompact * 2f)
        assertTrue(VyoraHomeDesign.sectionLead(compact = false) > VyoraHomeDesign.sectionLead(compact = true))
        assertEquals(
            VyoraHomeDesign.SectionStride.value,
            (VyoraHomeDesign.sectionLead(compact = false) + VyoraHomeDesign.sectionGap(compact = false)).value,
            0.001f
        )
        assertEquals(
            VyoraHomeDesign.SectionStrideCompact.value,
            (VyoraHomeDesign.sectionLead(compact = true) + VyoraHomeDesign.sectionGap(compact = true)).value,
            0.001f
        )
    }

    @Test
    fun `artwork cards keep one radius family and two widths`() {
        assertTrue(VyoraHomeDesign.ArtworkCorner > VyoraHomeDesign.ShelfCorner)
        assertTrue(VyoraHomeDesign.ArtworkCorner < VyoraHomeDesign.HeroCorner)
        assertTrue(VyoraHomeDesign.ArtworkCardWidth > VyoraHomeDesign.ArtworkGridCardWidth)
        assertTrue(VyoraHomeDesign.ShelfItemGap.value > 0f)
    }
}
