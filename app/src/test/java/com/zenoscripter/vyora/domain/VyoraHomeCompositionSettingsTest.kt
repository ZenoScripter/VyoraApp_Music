package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraHomeCompositionSettingsTest {
    private val studio = VyoraHomeStudioSettings()
    private val speedDial = HomeBlock.Section(HomeSectionId.SpeedDial)
    private val spotlight = HomeBlock.Section(HomeSectionId.Spotlight)
    private val genreChips = HomeBlock.Section(HomeSectionId.GenreChips)

    @Test
    fun everySkinDefaultsToOriginalWithoutComposedBlocks() {
        val settings = VyoraHomeCompositionSettings()

        VyoraSkin.entries.forEach { skin ->
            assertEquals(HomeCompositionMode.Original, settings.modeFor(skin))
            assertNull(settings.resolvedBlocks(skin, studio))
        }
    }

    @Test
    fun blankOrMalformedStorageDecodesToDefaults() {
        listOf(null, "", "   ", "not json", "[]", "{", """{"skins":5}""", """{"skins":{"Default":3}}""").forEach { raw ->
            assertEquals(VyoraHomeCompositionSettings(), VyoraHomeCompositionSettings.decode(raw))
        }
    }

    @Test
    fun encodeDecodeRoundTripsModesAndBlocks() {
        val settings = VyoraHomeCompositionSettings()
            .withCustomBlocks(VyoraSkin.Default, listOf(spotlight, speedDial))
            .withMode(VyoraSkin.Prism, HomeCompositionMode.Vyora)
            .withCustomBlocks(VyoraSkin.AppleMusicStyle, listOf(HomeBlock.SkinFeed, speedDial))

        assertEquals(settings, VyoraHomeCompositionSettings.decode(settings.encode()))
    }

    @Test
    fun unknownSkinsAndBlockIdsAreIgnored() {
        val decoded = VyoraHomeCompositionSettings.decode(
            """{"skins":{"Gone":{"mode":"custom","blocks":["speed_dial"]},"Default":{"mode":"custom","blocks":["missing","speed_dial"]}}}"""
        )

        assertEquals(setOf(VyoraSkin.Default), decoded.skins.keys)
        assertEquals(listOf<HomeBlock>(speedDial), decoded.forSkin(VyoraSkin.Default).customBlocks)
    }

    @Test
    fun unknownModeFallsBackToOriginal() {
        val decoded = VyoraHomeCompositionSettings.decode("""{"skins":{"Default":{"mode":"future"}}}""")

        assertEquals(HomeCompositionMode.Original, decoded.modeFor(VyoraSkin.Default))
        assertTrue(decoded.skins.isEmpty())
    }

    @Test
    fun duplicateBlocksAreRemovedKeepingFirstPosition() {
        val settings = VyoraHomeCompositionSettings()
            .withCustomBlocks(VyoraSkin.Default, listOf(spotlight, speedDial, spotlight))
        val decoded = VyoraHomeCompositionSettings.decode(
            """{"skins":{"Default":{"mode":"custom","blocks":["spotlight","speed_dial","spotlight"]}}}"""
        )

        assertEquals(listOf<HomeBlock>(spotlight, speedDial), settings.forSkin(VyoraSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(spotlight, speedDial), decoded.forSkin(VyoraSkin.Default).customBlocks)
    }

    @Test
    fun skinsAreIndependent() {
        val settings = VyoraHomeCompositionSettings()
            .withMode(VyoraSkin.Default, HomeCompositionMode.Vyora)
            .withCustomBlocks(VyoraSkin.Prism, listOf(speedDial))

        assertEquals(HomeCompositionMode.Vyora, settings.modeFor(VyoraSkin.Default))
        assertEquals(HomeCompositionMode.Custom, settings.modeFor(VyoraSkin.Prism))
        assertEquals(HomeCompositionMode.Original, settings.modeFor(VyoraSkin.Torque))
    }

    @Test
    fun resetAffectsOnlyTheRequestedSkin() {
        val settings = VyoraHomeCompositionSettings()
            .withCustomBlocks(VyoraSkin.Default, listOf(speedDial))
            .withCustomBlocks(VyoraSkin.Prism, listOf(spotlight))
            .reset(VyoraSkin.Default)

        assertEquals(HomeCompositionMode.Original, settings.modeFor(VyoraSkin.Default))
        assertNull(settings.forSkin(VyoraSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(spotlight), settings.forSkin(VyoraSkin.Prism).customBlocks)
    }

    @Test
    fun existingUsersStayOnOriginalAndCustomStartsFromTheirCurrentLayout() {
        val customizedStudio = VyoraHomeStudioSettings()
            .updateLayout(HomeStyle.Original) { it.withVisibility(HomeSectionId.PersonalOrbit, false) }
        val existingUser = VyoraHomeCompositionSettings.decode(null)

        assertNull(existingUser.resolvedBlocks(VyoraSkin.Default, customizedStudio))
        val firstCustom = existingUser
            .withMode(VyoraSkin.Default, HomeCompositionMode.Custom)
            .resolvedBlocks(VyoraSkin.Default, customizedStudio)
            .orEmpty()
        assertEquals(VyoraHomeCatalog.originalBlocks(VyoraSkin.Default, customizedStudio), firstCustom)
        assertFalse(HomeBlock.Section(HomeSectionId.PersonalOrbit) in firstCustom)
    }

    @Test
    fun vyoraBlocksExcludeGenreChipsOnlyForSpotifyStyle() {
        VyoraSkin.entries.forEach { skin ->
            assertEquals(skin != VyoraSkin.SpotifyStyle, genreChips in VyoraHomeCatalog.vyoraBlocks(skin))
        }
    }

    @Test
    fun customBlocksSurviveSwitchingToOtherModesAndBack() {
        val blocks = listOf<HomeBlock>(spotlight, speedDial)
        val settings = VyoraHomeCompositionSettings()
            .withCustomBlocks(VyoraSkin.Default, blocks)
            .withMode(VyoraSkin.Default, HomeCompositionMode.Vyora)

        assertEquals(VyoraHomeCatalog.vyoraBlocks(VyoraSkin.Default), settings.resolvedBlocks(VyoraSkin.Default, studio))
        val original = settings.withMode(VyoraSkin.Default, HomeCompositionMode.Original)
        assertNull(original.resolvedBlocks(VyoraSkin.Default, studio))
        val restored = VyoraHomeCompositionSettings.decode(original.encode())
            .withMode(VyoraSkin.Default, HomeCompositionMode.Custom)
        assertEquals(blocks, restored.resolvedBlocks(VyoraSkin.Default, studio))
    }

    @Test
    fun skinFeedIsRejectedForSkinsWithoutTheirOwnFeed() {
        VyoraSkin.entries.forEach { skin ->
            val blocks = VyoraHomeCompositionSettings()
                .withCustomBlocks(skin, listOf(HomeBlock.SkinFeed, speedDial))
                .forSkin(skin)
                .customBlocks
                .orEmpty()
            val expected = if (VyoraHomeCatalog.hasOwnFeed(skin)) listOf(HomeBlock.SkinFeed, speedDial) else listOf(speedDial)

            assertEquals(expected, blocks)
        }
    }

    @Test
    fun storedSkinFeedIsDroppedOnDecodeForSkinsWithoutTheirOwnFeed() {
        val decoded = VyoraHomeCompositionSettings.decode(
            """{"skins":{"Default":{"mode":"custom","blocks":["skin_feed","speed_dial"]},"Atelier":{"mode":"custom","blocks":["skin_feed"]}}}"""
        )

        assertEquals(listOf<HomeBlock>(speedDial), decoded.forSkin(VyoraSkin.Default).customBlocks)
        assertEquals(listOf<HomeBlock>(HomeBlock.SkinFeed), decoded.forSkin(VyoraSkin.Atelier).customBlocks)
    }

    @Test
    fun genreChipsCannotBeAddedToSpotifyStyleCustomLayouts() {
        val blocks = VyoraHomeCompositionSettings()
            .withCustomBlocks(VyoraSkin.SpotifyStyle, listOf(genreChips, speedDial))
            .forSkin(VyoraSkin.SpotifyStyle)
            .customBlocks

        assertEquals(listOf<HomeBlock>(speedDial), blocks)
    }

    @Test
    fun originalBlocksOfSkinsWithOwnFeedAreTheFeedAlone() {
        assertEquals(
            listOf<HomeBlock>(HomeBlock.SkinFeed),
            VyoraHomeCatalog.originalBlocks(VyoraSkin.AppleMusicStyle, studio)
        )
    }
}
