package com.zenoscripter.vyora.domain

import com.zenoscripter.vyora.ui.i18n.homeStudioLocalizationCodes
import com.zenoscripter.vyora.ui.reorderStep
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraHomeStudioSettingsTest {
    @Test
    fun untouchedOriginalKeepsTheClassicHomeRenderer() {
        assertTrue(VyoraHomeStudioSettings().usesClassicOriginalHome())
        assertTrue(VyoraHomeStudioSettings.decode(null).usesClassicOriginalHome())
        val resetAfterEdit = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.withVisibility(HomeSectionId.PersonalOrbit, false) }
            .resetStyle(HomeStyle.Original)
        assertTrue(resetAfterEdit.usesClassicOriginalHome())
    }

    @Test
    fun customizedOriginalUsesTheRendererThatHonoursHiddenAndReorderedSections() {
        val hidden = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.withVisibility(HomeSectionId.PersonalOrbit, false) }
        val reordered = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.moved(2, 0) }

        assertFalse(hidden.usesClassicOriginalHome())
        assertFalse(reordered.usesClassicOriginalHome())
        assertFalse(VyoraHomeStudioSettings(style = HomeStyle.ExpressiveMax).usesClassicOriginalHome())
    }

    @Test
    fun freshInstallDefaultsToOriginalWithCurrentHomeOrder() {
        val settings = VyoraHomeStudioSettings.decode(null)
        val layout = settings.activeLayout()

        assertEquals(HomeStyle.Original, settings.style)
        assertEquals(HomeSectionId.entries.toList(), layout.order)
        assertTrue(layout.hidden.isEmpty())
        assertTrue(layout.layouts.isEmpty())
        assertEquals(HomeDensity.Balanced, layout.density)
        assertEquals(HomeMotion.Normal, layout.motion)
        assertTrue(layout.dynamicPalette)
    }

    @Test
    fun corruptPayloadFallsBackToOriginal() {
        assertEquals(VyoraHomeStudioSettings(), VyoraHomeStudioSettings.decode("{not json"))
        assertEquals(HomeStyle.Original, VyoraHomeStudioSettings.decode("""{"style":"retired_style"}""").style)
    }

    @Test
    fun everyStyleRoundTripsThroughStorage() {
        HomeStyle.entries.forEach { style ->
            val settings = VyoraHomeStudioSettings()
                .withStyle(style)
                .updateLayout(style) { layout ->
                    layout.moved(0, 3)
                        .withVisibility(HomeSectionId.Charts, visible = false)
                        .withLayout(HomeSectionId.QuickPicks, HomeSectionLayout.Grid)
                        .withFeatured(HomeSectionId.AlbumsForYou, featuredOn = true)
                        .copy(density = HomeDensity.Spacious, dynamicPalette = false)
                }

            val restored = VyoraHomeStudioSettings.decode(settings.encode())

            assertEquals(settings, restored)
            assertEquals(style, restored.style)
        }
    }

    @Test
    fun eachStyleKeepsItsOwnCustomization() {
        val settings = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Flow) { it.withVisibility(HomeSectionId.Resonance, visible = false) }
            .updateLayout(HomeStyle.Editorial) { it.withLayout(HomeSectionId.QuickPicks, HomeSectionLayout.Grid) }
            .withStyle(HomeStyle.Editorial)
            .withStyle(HomeStyle.Flow)

        assertTrue(settings.layoutFor(HomeStyle.Flow).isHidden(HomeSectionId.Resonance))
        assertEquals(HomeSectionLayout.Grid, settings.layoutFor(HomeStyle.Editorial).layoutFor(HomeSectionId.QuickPicks))
        assertFalse(settings.layoutFor(HomeStyle.Editorial).isHidden(HomeSectionId.Resonance))
    }

    @Test
    fun newSectionsFromFutureReleasesAreMergedNearTheirDefaultNeighbour() {
        val stored = JSONObject()
            .put("style", "original")
            .put(
                "layouts",
                JSONObject().put(
                    "original",
                    JSONObject()
                        .put("order", JSONArray(listOf("charts", "genre_chips", "unknown_section", "quick_picks")))
                        .put("hidden", JSONArray(listOf("unknown_section")))
                )
            )
            .toString()

        val layout = VyoraHomeStudioSettings.decode(stored).activeLayout()

        assertEquals(HomeSectionId.entries.size, layout.order.size)
        assertEquals(HomeSectionId.entries.toSet(), layout.order.toSet())
        assertEquals(HomeSectionId.Charts, layout.order.first())
        assertEquals(HomeSectionId.SpeedDial, layout.order[layout.order.indexOf(HomeSectionId.GenreChips) + 1])
    }

    @Test
    fun fixedSectionsIgnoreLayoutOverrides() {
        val layout = VyoraHomeStudioSettings.defaultLayout(HomeStyle.Original)
            .withLayout(HomeSectionId.PersonalOrbit, HomeSectionLayout.Grid)

        assertEquals(HomeSectionLayout.Auto, layout.layoutFor(HomeSectionId.PersonalOrbit))
    }

    @Test
    fun featuredSectionsAreCappedAndRenderedFirst() {
        val layout = VyoraHomeStudioSettings.defaultLayout(HomeStyle.Original)
            .withFeatured(HomeSectionId.Charts, featuredOn = true)
            .withFeatured(HomeSectionId.Resonance, featuredOn = true)
            .withFeatured(HomeSectionId.QuickPicks, featuredOn = true)

        assertEquals(listOf(HomeSectionId.Resonance, HomeSectionId.QuickPicks), layout.featured)
        assertEquals(listOf(HomeSectionId.Resonance, HomeSectionId.QuickPicks), layout.renderOrder().take(2))
    }

    @Test
    fun resettingRestoresDefaultsWithoutTouchingOtherStyles() {
        val customized = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Minimal) { it.copy(density = HomeDensity.Spacious) }
            .updateLayout(HomeStyle.Immersive) { it.copy(motion = HomeMotion.Reduced) }
            .withStyle(HomeStyle.Minimal)

        val reset = customized.resetStyle(HomeStyle.Minimal)

        assertEquals(VyoraHomeStudioSettings.defaultLayout(HomeStyle.Minimal), reset.layoutFor(HomeStyle.Minimal))
        assertEquals(HomeMotion.Reduced, reset.layoutFor(HomeStyle.Immersive).motion)
        assertEquals(HomeStyle.Minimal, reset.style)
    }

    @Test
    fun defaultLayoutsAreNotPersisted() {
        val untouched = VyoraHomeStudioSettings().updateLayout(HomeStyle.Flow) { it }

        assertTrue(untouched.styleLayouts.isEmpty())
        assertFalse(JSONObject(untouched.encode()).getJSONObject("layouts").has("flow"))
    }

    @Test
    fun originalNeverUsesExpressiveMotion() {
        val layout = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.copy(motion = HomeMotion.Expressive) }
            .layoutFor(HomeStyle.Original)

        assertEquals(HomeMotion.Normal, layout.motion)
    }

    @Test
    fun everyStyleDefaultCoversEverySectionOnce() {
        HomeStyle.entries.forEach { style ->
            val order = VyoraHomeStudioSettings.defaultLayout(style).order
            assertEquals(style.name, HomeSectionId.entries.size, order.size)
            assertEquals(style.name, HomeSectionId.entries.toSet(), order.toSet())
        }
    }

    @Test
    fun dragReorderSwapsOnlyPastHalfOfTheNeighbour() {
        val order = listOf(HomeSectionId.QuickPicks, HomeSectionId.Charts, HomeSectionId.Resonance)
        val heights = order.associateWith { 100 }

        assertEquals(null, reorderStep(order, HomeSectionId.Charts, 40f, heights))
        assertEquals(
            listOf(HomeSectionId.QuickPicks, HomeSectionId.Resonance, HomeSectionId.Charts) to -40f,
            reorderStep(order, HomeSectionId.Charts, 60f, heights)
        )
        assertEquals(
            listOf(HomeSectionId.Charts, HomeSectionId.QuickPicks, HomeSectionId.Resonance) to 40f,
            reorderStep(order, HomeSectionId.Charts, -60f, heights)
        )
    }

    @Test
    fun homeStudioCopyCoversEveryLanguage() {
        assertEquals(
            VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet(),
            homeStudioLocalizationCodes()
        )
    }
}
