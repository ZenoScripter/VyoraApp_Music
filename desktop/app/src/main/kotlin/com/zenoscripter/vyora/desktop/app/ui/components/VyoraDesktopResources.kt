package com.zenoscripter.vyora.desktop.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.zenoscripter.vyora.domain.VyoraAppIcon
import com.zenoscripter.vyora.desktop.app.generated.resources.Res
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_daylight
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_ember
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_forest
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_gold
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_graphite
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_midnight
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_ocean
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_onyx
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_porcelain
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_rose
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_icon_violet
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_logo
import com.zenoscripter.vyora.desktop.app.generated.resources.vyora_mark
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource

val LocalVyoraAppIcon = compositionLocalOf { VyoraAppIcon.Default }

@Composable
fun vyoraIconPainter(): Painter = vyoraAppIconPainter(LocalVyoraAppIcon.current)

@Composable
fun vyoraAppIconPainter(icon: VyoraAppIcon): Painter = painterResource(appIconResource(icon))

internal fun appIconResource(icon: VyoraAppIcon): DrawableResource = when (icon) {
    VyoraAppIcon.Aurora -> Res.drawable.vyora
    VyoraAppIcon.Midnight -> Res.drawable.vyora_icon_midnight
    VyoraAppIcon.Daylight -> Res.drawable.vyora_icon_daylight
    VyoraAppIcon.Onyx -> Res.drawable.vyora_icon_onyx
    VyoraAppIcon.Porcelain -> Res.drawable.vyora_icon_porcelain
    VyoraAppIcon.Graphite -> Res.drawable.vyora_icon_graphite
    VyoraAppIcon.Ocean -> Res.drawable.vyora_icon_ocean
    VyoraAppIcon.Forest -> Res.drawable.vyora_icon_forest
    VyoraAppIcon.Ember -> Res.drawable.vyora_icon_ember
    VyoraAppIcon.Rose -> Res.drawable.vyora_icon_rose
    VyoraAppIcon.Violet -> Res.drawable.vyora_icon_violet
    VyoraAppIcon.Gold -> Res.drawable.vyora_icon_gold
}

@Composable
fun vyoraLogoPainter(darkSurface: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f): Painter =
    tintedLogo(painterResource(Res.drawable.vyora_logo), darkSurface)

@Composable
fun vyoraMarkPainter(darkSurface: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f): Painter {
    val image = imageResource(Res.drawable.vyora_mark)
    return tintedLogo(remember(image) { BitmapPainter(image, filterQuality = FilterQuality.High) }, darkSurface)
}

@Composable
private fun tintedLogo(base: Painter, darkSurface: Boolean): Painter {
    val (start, end) = LocalVyoraAppIcon.current.tint?.logoColors(darkSurface) ?: return base
    return remember(base, start, end) { TintedLogoPainter(base, Color(start), Color(end)) }
}

private class TintedLogoPainter(private val base: Painter, private val start: Color, private val end: Color) : Painter() {
    override val intrinsicSize: Size get() = base.intrinsicSize

    override fun DrawScope.onDraw() {
        val bounds = Rect(Offset.Zero, size)
        drawContext.canvas.saveLayer(bounds, Paint())
        with(base) { draw(size) }
        drawRect(
            Brush.linearGradient(listOf(start, end), start = Offset(size.width * 0.2f, size.height * 0.2f), end = Offset(size.width * 0.8f, size.height * 0.8f)),
            blendMode = BlendMode.SrcIn
        )
        drawContext.canvas.restore()
    }
}
