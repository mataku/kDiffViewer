package io.github.mataku.kdiffviewer.app.ui.mac

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import io.github.mataku.kdiffviewer.app.ui.DiffColors

internal val ControlShape = RoundedCornerShape(6.dp)
internal val SegmentShape = RoundedCornerShape(5.dp)
internal val LightBorder = Color(0x26000000)
internal val TagShape = RoundedCornerShape(4.dp)
internal const val TAG_FILL_ALPHA = 0.08f
internal val TagPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)

internal val DiffColors.isDark: Boolean get() = background.luminance() < 0.5f

internal fun DiffColors.buttonFill(pressed: Boolean): Color = when {
  isDark -> if (pressed) Color(0x1FFFFFFF) else Color(0x2EFFFFFF)
  else -> if (pressed) Color(0xFFE4E4E4) else Color(0xFFFFFFFF)
}

internal fun DiffColors.trackFill(pressed: Boolean = false): Color = when {
  isDark -> if (pressed) Color(0x33FFFFFF) else Color(0x1FFFFFFF)
  else -> if (pressed) Color(0x24000000) else Color(0x14000000)
}

internal fun DiffColors.alertFill(): Color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFECECEC)

internal fun DiffColors.alertEdge(): Color = if (isDark) Color(0x33FFFFFF) else LightBorder

internal fun DiffColors.raisedFill(): Color = if (isDark) Color(0x4DFFFFFF) else Color(0xFFFFFFFF)

internal fun Modifier.raisedSegment(colors: DiffColors): Modifier = shadow(if (colors.isDark) 0.dp else 1.dp, SegmentShape, clip = false).background(colors.raisedFill(), SegmentShape)

internal fun Modifier.buttonSurface(colors: DiffColors, fill: Color): Modifier = if (colors.isDark) {
  background(fill, ControlShape)
} else {
  shadow(1.dp, ControlShape, clip = false).background(fill, ControlShape).border(0.5.dp, LightBorder, ControlShape)
}

private val GlowFalloff = floatArrayOf(0.6f, 0.35f, 0.18f, 0.08f)

// Concentric strokes stand in for a blur: a few rounded rects per control, no offscreen layer.
internal fun DrawScope.drawGlow(color: Color, cornerRadius: Float, spread: Float = 0f) {
  if (color.alpha == 0f) return
  val step = 1.5.dp.toPx()
  GlowFalloff.forEachIndexed { i, falloff ->
    val grow = spread + step * (i + 0.5f)
    drawRoundRect(
      color = color.copy(alpha = color.alpha * falloff),
      topLeft = Offset(-grow, -grow),
      size = Size(size.width + 2 * grow, size.height + 2 * grow),
      cornerRadius = CornerRadius(cornerRadius + grow),
      style = Stroke(step),
    )
  }
}

internal fun DrawScope.drawGlow(color: Color, center: Offset, radius: Float) {
  if (color.alpha == 0f) return
  val step = 1.5.dp.toPx()
  GlowFalloff.forEachIndexed { i, falloff ->
    drawCircle(color.copy(alpha = color.alpha * falloff), radius + step * (i + 0.5f), center, style = Stroke(step))
  }
}
