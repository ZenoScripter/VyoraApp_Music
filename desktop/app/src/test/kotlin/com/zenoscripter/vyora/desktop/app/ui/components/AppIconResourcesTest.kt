package com.zenoscripter.vyora.desktop.app.ui.components

import com.zenoscripter.vyora.domain.VyoraAppIcon
import com.zenoscripter.vyora.ui.i18n.IconStudioText
import com.zenoscripter.vyora.desktop.app.ui.screens.iconStudioCopy
import java.io.File
import javax.imageio.ImageIO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconResourcesTest {
    @Test
    fun everyAlternativeIconShipsASquareDesktopImage() {
        val folder = listOf(File("src/main/launcher-icons"), File("app/src/main/launcher-icons")).first(File::isDirectory)
        VyoraAppIcon.entries.filterNot { it.isDefault }.forEach { icon ->
            val image = ImageIO.read(File(folder, "vyora_icon_${icon.id}.png"))
            assertEquals(icon.id, image.width, image.height)
            assertTrue(icon.id, image.width >= 128)
        }
    }

    @Test
    fun unknownStoredIconFallsBackToOriginal() {
        assertEquals(VyoraAppIcon.Aurora, VyoraAppIcon.fromId(""))
        assertEquals(VyoraAppIcon.Aurora, VyoraAppIcon.fromId("removed"))
        assertEquals(VyoraAppIcon.Gold, VyoraAppIcon.fromId("gold"))
    }

    @Test
    fun iconStudioCopyResolvesOnDesktop() {
        val copy = iconStudioCopy("en")
        assertEquals("Icon Studio", copy[IconStudioText.Title])
        assertTrue(VyoraAppIcon.entries.map(copy::name).none(String::isBlank))
    }
}
