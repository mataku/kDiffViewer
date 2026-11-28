package io.github.mataku.kdiffviewer.app.ui.mac

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mataku.kdiffviewer.app.ui.LocalDiffColors

@Composable
fun MacPushButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  default: Boolean = false,
) {
  val colors = LocalDiffColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val fill = if (default) colors.accent.copy(alpha = if (pressed) 0.8f else 1f) else colors.buttonFill(pressed)
  Box(
    modifier = modifier
      .alpha(if (enabled) 1f else 0.4f)
      .height(24.dp)
      .then(if (default) Modifier.drawBehind { drawGlow(colors.accentGlow, 6.dp.toPx()) } else Modifier)
      .buttonSurface(colors, fill)
      .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
      .padding(horizontal = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    BasicText(text = text, maxLines = 1, style = TextStyle(color = if (default) colors.onAccent else colors.text, fontSize = 13.sp))
  }
}

@Composable
fun MacPopupButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalDiffColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  Row(
    modifier = modifier
      .width(220.dp)
      .height(24.dp)
      .buttonSurface(colors, colors.buttonFill(pressed))
      .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick)
      .padding(start = 10.dp, end = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    BasicText(
      text = text,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      style = TextStyle(color = colors.text, fontSize = 13.sp),
      modifier = Modifier.weight(1f),
    )
    PopupChevrons(colors.mutedText)
  }
}

@Composable
fun MacPullDownTag(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  textStyle: TextStyle,
  textModifier: Modifier = Modifier,
) {
  val colors = LocalDiffColors.current
  Row(
    modifier = modifier
      .clip(TagShape)
      .background(colors.text.copy(alpha = TAG_FILL_ALPHA))
      .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
      .padding(TagPadding),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Image(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.padding(end = 4.dp).size(12.dp),
        colorFilter = ColorFilter.tint(colors.mutedText),
      )
    }
    BasicText(
      text = text,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      style = textStyle,
      modifier = Modifier.weight(1f, fill = false).then(textModifier),
    )
    PullDownChevron(colors.mutedText)
  }
}

private val ChevronWidth = 7.dp
private val ChevronHeight = 4.dp
private val ChevronStroke = 1.2.dp

@Composable
private fun PullDownChevron(color: Color) {
  Canvas(modifier = Modifier.padding(start = 8.dp).offset(y = 1.dp).testTag("pull-down-chevron").size(width = ChevronWidth, height = ChevronHeight)) {
    chevron(color, top = 0f, bottom = size.height, pointsDown = true)
  }
}

@Composable
private fun PopupChevrons(color: Color) {
  Canvas(modifier = Modifier.padding(start = 6.dp).testTag("popup-chevrons").size(width = ChevronWidth, height = ChevronHeight * 2 + 2.dp)) {
    val height = ChevronHeight.toPx()
    chevron(color, top = 0f, bottom = height, pointsDown = false)
    chevron(color, top = size.height - height, bottom = size.height, pointsDown = true)
  }
}

private fun DrawScope.chevron(color: Color, top: Float, bottom: Float, pointsDown: Boolean) {
  val stroke = ChevronStroke.toPx()
  val inset = 0.5f * stroke
  val edgeY = if (pointsDown) top + inset else bottom - inset
  val tipY = if (pointsDown) bottom - inset else top + inset
  drawLine(color, Offset(inset, edgeY), Offset(size.width / 2, tipY), stroke, StrokeCap.Round)
  drawLine(color, Offset(size.width / 2, tipY), Offset(size.width - inset, edgeY), stroke, StrokeCap.Round)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacToolbarButton(
  icon: ImageVector,
  contentDescription: String,
  tooltip: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconSize: Dp = 14.dp,
) {
  val colors = LocalDiffColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
    tooltip = { PlainTooltip { Text(tooltip) } },
    state = rememberTooltipState(),
  ) {
    Box(
      modifier = modifier
        .height(24.dp)
        .background(colors.trackFill(pressed), ControlShape)
        .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick)
        .padding(1.dp),
    ) {
      Box(
        modifier = Modifier
          .height(22.dp)
          .width(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          imageVector = icon,
          contentDescription = contentDescription,
          modifier = Modifier.size(iconSize),
          colorFilter = ColorFilter.tint(colors.text),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MacSegmented(
  options: List<T>,
  selected: T,
  label: (T) -> String,
  tag: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  segmentWidth: Dp = 44.dp,
  icon: ((T) -> ImageVector)? = null,
  tooltip: ((T) -> String)? = null,
  iconSize: Dp = 14.dp,
) {
  val colors = LocalDiffColors.current
  Row(
    modifier = modifier
      .height(24.dp)
      .background(colors.trackFill(), ControlShape)
      .padding(1.dp),
  ) {
    options.forEach { option ->
      val isSelected = option == selected
      val segmentModifier = if (isSelected) {
        Modifier.raisedSegment(colors)
      } else {
        Modifier
      }
      val segment: @Composable () -> Unit = {
        Box(
          modifier = Modifier
            .testTag(tag(option))
            .height(22.dp)
            .width(segmentWidth)
            .then(segmentModifier)
            .semantics { this.selected = isSelected }
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }, role = Role.RadioButton) { onSelect(option) },
          contentAlignment = Alignment.Center,
        ) {
          if (icon != null) {
            Image(
              imageVector = icon(option),
              contentDescription = label(option),
              modifier = Modifier.size(iconSize),
              colorFilter = ColorFilter.tint(colors.text),
            )
          } else {
            BasicText(
              text = label(option),
              style = TextStyle(color = colors.text, fontSize = 13.sp, textAlign = TextAlign.Center),
            )
          }
        }
      }
      if (tooltip != null) {
        TooltipBox(
          positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
          tooltip = { PlainTooltip { Text(tooltip(option)) } },
          state = rememberTooltipState(),
          content = segment,
        )
      } else {
        segment()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconRotation: Float = 0f,
  tint: Color = LocalDiffColors.current.text,
  tooltip: String? = null,
) {
  val colors = LocalDiffColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val button = @Composable {
    Box(
      modifier = modifier
        .size(20.dp)
        .focusProperties { canFocus = false }
        .background(if (pressed) colors.trackFill(pressed = true) else Color.Transparent, ControlShape)
        .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = Modifier.size(12.dp).rotate(iconRotation),
        colorFilter = ColorFilter.tint(tint),
      )
    }
  }
  if (tooltip == null) {
    button()
  } else {
    TooltipBox(
      positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
      tooltip = { PlainTooltip { Text(tooltip) } },
      state = rememberTooltipState(),
    ) { button() }
  }
}

@Composable
fun MacToggleButton(
  icon: ImageVector,
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  badge: Boolean = false,
) {
  val colors = LocalDiffColors.current
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val tint = if (selected) colors.accent else colors.text
  Row(
    modifier = modifier
      .height(22.dp)
      .focusProperties { canFocus = false }
      .background(if (pressed) colors.trackFill(pressed = true) else Color.Transparent, ControlShape)
      .semantics { this.selected = selected }
      .clickable(interactionSource = interactionSource, indication = null, role = Role.Checkbox, onClick = onClick)
      .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Image(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp), colorFilter = ColorFilter.tint(tint))
    BasicText(text = text, style = TextStyle(color = tint, fontSize = 12.sp), maxLines = 1)
    if (badge) Box(Modifier.testTag("toggle-badge").size(6.dp).clip(CircleShape).background(colors.accent))
  }
}
