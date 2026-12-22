package com.zenoscripter.vyora.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraIoniconsTest {
    @Test
    fun buildsEveryBundledIcon() {
        val icons = listOf(
            VyoraIonicons.Play,
            VyoraIonicons.Pause,
            VyoraIonicons.SkipPrevious,
            VyoraIonicons.SkipNext,
            VyoraIonicons.Shuffle,
            VyoraIonicons.Repeat,
            VyoraIonicons.RepeatOne,
            VyoraIonicons.ChevronDown,
            VyoraIonicons.MoreVertical,
            VyoraIonicons.AddCircle,
            VyoraIonicons.Heart,
            VyoraIonicons.HeartOutline,
            VyoraIonicons.Download,
            VyoraIonicons.Queue,
            VyoraIonicons.Lyrics,
            VyoraIonicons.Timer,
            VyoraIonicons.Equalizer,
            VyoraIonicons.Device,
            VyoraIonicons.Settings,
            VyoraIonicons.Share
        )

        assertEquals(icons.size, icons.map { it.name }.distinct().size)
        icons.forEach { icon ->
            assertEquals(512f, icon.viewportWidth, 0f)
            assertEquals(512f, icon.viewportHeight, 0f)
            assertEquals(24f, icon.defaultWidth.value, 0f)
            assertEquals(24f, icon.defaultHeight.value, 0f)
            assertTrue(icon.name.startsWith("Ionicons."))
        }
    }
}
