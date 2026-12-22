package com.zenoscripter.vyora.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal fun nonNegativeCornerRadius(radius: Dp): Dp = radius.coerceAtLeast(0.dp)

enum class VyoraSegment {
    Leading,
    Middle,
    Trailing,
    Single
}

object VyoraPlayerShapes {

    private val Round = CornerSize(percent = 50)

    fun artworkCorner(artworkSize: Dp): Dp =
        (artworkSize * VyoraPlayerDesign.ArtworkCornerRatio)
            .coerceIn(VyoraPlayerDesign.ArtworkCornerMin, VyoraPlayerDesign.ArtworkCornerMax)

    fun segment(position: VyoraSegment, innerCorner: Dp): Shape {
        if (VyoraIsPrism) return RoundedCornerShape(PrismDesign.controlCorner)
        if (VyoraIsNocturne) return RoundedCornerShape(Nocturne78Design.controlCorner)
        val inner = CornerSize(nonNegativeCornerRadius(innerCorner))
        return when (position) {
            VyoraSegment.Leading -> RoundedCornerShape(
                topStart = Round,
                topEnd = inner,
                bottomEnd = inner,
                bottomStart = Round
            )
            VyoraSegment.Middle -> RoundedCornerShape(inner)
            VyoraSegment.Trailing -> RoundedCornerShape(
                topStart = inner,
                topEnd = Round,
                bottomEnd = Round,
                bottomStart = inner
            )
            VyoraSegment.Single -> RoundedCornerShape(Round)
        }
    }
}
