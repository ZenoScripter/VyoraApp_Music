package com.zenoscripter.vyora.domain

enum class VyoraAppIconFamily { Signature, Minimal, Tones }

class VyoraAppIconTint(
    val glyphStart: Long,
    val glyphEnd: Long,
    val backgroundStart: Long,
    val backgroundEnd: Long
) {
    fun logoColors(darkSurface: Boolean): Pair<Long, Long> {
        val glyphBrighter = luminance(glyphStart) >= luminance(backgroundStart)
        return if (glyphBrighter == darkSurface) glyphStart to glyphEnd else backgroundStart to backgroundEnd
    }

    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val value = ((argb shr shift) and 0xFF) / 255.0
            return if (value <= 0.03928) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}

enum class VyoraAppIcon(val id: String, val family: VyoraAppIconFamily, val tint: VyoraAppIconTint? = null) {
    Aurora("aurora", VyoraAppIconFamily.Signature),
    Midnight("midnight", VyoraAppIconFamily.Signature),
    Daylight("daylight", VyoraAppIconFamily.Signature),
    Onyx("onyx", VyoraAppIconFamily.Minimal, VyoraAppIconTint(0xFFF4F4F6, 0xFFF4F4F6, 0xFF1E1E22, 0xFF0C0C0E)),
    Porcelain("porcelain", VyoraAppIconFamily.Minimal, VyoraAppIconTint(0xFF17171B, 0xFF17171B, 0xFFFFFFFF, 0xFFECECEE)),
    Graphite("graphite", VyoraAppIconFamily.Minimal, VyoraAppIconTint(0xFFECECF0, 0xFFECECF0, 0xFF4A4B52, 0xFF2C2D32)),
    Ocean("ocean", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFBFE6FF, 0xFF7CC4F5, 0xFF123A5E, 0xFF071A2E)),
    Forest("forest", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFC8F2D6, 0xFF86D6A3, 0xFF17402B, 0xFF0A1F14)),
    Ember("ember", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFFFD9C2, 0xFFFF9F70, 0xFF5A2210, 0xFF260C05)),
    Rose("rose", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFFFD6E4, 0xFFFF94B8, 0xFF5A1832, 0xFF280916)),
    Violet("violet", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFE4DAFF, 0xFFB49CFF, 0xFF3A2378, 0xFF150B33)),
    Gold("gold", VyoraAppIconFamily.Tones, VyoraAppIconTint(0xFFFBE3A6, 0xFFC8913A, 0xFF1C1A17, 0xFF0A0908));

    val isDefault: Boolean get() = this == Default

    companion object {
        val Default: VyoraAppIcon = Aurora

        fun fromId(id: String?): VyoraAppIcon = entries.firstOrNull { it.id == id } ?: Default
    }
}
