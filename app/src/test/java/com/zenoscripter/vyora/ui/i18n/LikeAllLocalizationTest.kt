package com.zenoscripter.vyora.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LikeAllLocalizationTest {

    @Test
    fun everyLanguageResolvesLikeAllCopy() {
        VyoraStrings.all().forEach { strings ->
            val copy = strings.likeAllCopy()
            listOf(copy.action, copy.alreadyLiked, copy.failed).forEach { text ->
                assertFalse(strings.code, text.isBlank())
            }
            assertTrue(strings.code, copy.liked(7).any { it.digitToIntOrNull() == 7 })
            assertFalse(strings.code, copy.liked(7).contains("{count}"))
            assertTrue(strings.code, copy.liked(1).any { it.digitToIntOrNull() == 1 })
            assertFalse(strings.code, copy.liked(1).contains("{count}"))
        }
    }

    @Test
    fun italianUsesMiPiaceWording() {
        val copy = VyoraStrings.forCode("it").likeAllCopy()

        assertEquals("Metti Mi piace a tutti", copy.action)
        assertEquals("Mi piace aggiunto a 3 brani", copy.liked(3))
        assertEquals("Mi piace aggiunto a 1 brano", copy.liked(1))
        assertEquals("Liked 1 track", VyoraStrings.forCode("en").likeAllCopy().liked(1))
    }
}
